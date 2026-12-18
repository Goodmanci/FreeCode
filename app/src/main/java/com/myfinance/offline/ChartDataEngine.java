package com.myfinance.offline;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Shared Financial Data Layer for both 3D Bar Chart and 3D Pie Chart.
 * Consumes live aggregated StatAgg entries from Db/queryStats without duplicating records.
 */
public final class ChartDataEngine {

    public interface ValueFormatter {
        String format(long amountMinorUnits);
    }

    public static final class CategorySlice {
        public final String name;
        public final long amount;
        public final String formattedAmount;
        public final double percentage;
        public final int color;
        public final int txCount;

        public CategorySlice(String name, long amount, String formattedAmount,
                             double percentage, int color, int txCount) {
            this.name = name;
            this.amount = amount;
            this.formattedAmount = formattedAmount;
            this.percentage = percentage;
            this.color = color;
            this.txCount = txCount;
        }
    }

    public static final class Dataset {
        public final List<CategorySlice> slices;
        public final String[] labels;
        public final long[] values;
        public final int[] colors;
        public final long totalAmount;
        public final String formattedTotal;
        public final int totalTx;
        public final String currency;

        public Dataset(List<CategorySlice> slices, String[] labels, long[] values, int[] colors,
                       long totalAmount, String formattedTotal, int totalTx, String currency) {
            this.slices = slices;
            this.labels = labels;
            this.values = values;
            this.colors = colors;
            this.totalAmount = totalAmount;
            this.formattedTotal = formattedTotal;
            this.totalTx = totalTx;
            this.currency = currency;
        }

        public boolean isEmpty() {
            return slices.isEmpty() || totalAmount <= 0;
        }

        public JSONObject toJson(boolean isLight, int bgCol, int cardCol, int txtCol, int dimCol, int accentCol) {
            JSONObject root = new JSONObject();
            try {
                root.put("totalAmount", totalAmount);
                root.put("formattedTotal", formattedTotal);
                root.put("totalTx", totalTx);
                root.put("currency", currency);
                root.put("isLight", isLight);
                root.put("bgColor", toHex(bgCol));
                root.put("cardColor", toHex(cardCol));
                root.put("textColor", toHex(txtCol));
                root.put("dimColor", toHex(dimCol));
                root.put("accentColor", toHex(accentCol));

                JSONArray arr = new JSONArray();
                for (CategorySlice s : slices) {
                    JSONObject item = new JSONObject();
                    item.put("name", s.name);
                    item.put("amount", s.amount);
                    item.put("formattedAmount", s.formattedAmount);
                    item.put("percentage", Math.round(s.percentage * 10.0) / 10.0);
                    item.put("color", toHex(s.color));
                    item.put("txCount", s.txCount);
                    arr.put(item);
                }
                root.put("categories", arr);
            } catch (Exception ignored) {
            }
            return root;
        }
    }

    private static String toHex(int argb) {
        return String.format(Locale.US, "#%06X", (0xFFFFFF & argb));
    }

    public static Dataset fromStats(List<Map.Entry<String, MainActivity.StatAgg>> entries,
                                    int[] palette, String currency, ValueFormatter fmt) {
        ArrayList<Map.Entry<String, MainActivity.StatAgg>> nonZero = new ArrayList<>();
        long total = 0;
        int totalTx = 0;
        if (entries != null) {
            for (Map.Entry<String, MainActivity.StatAgg> e : entries) {
                if (e == null || e.getValue() == null || e.getValue().sum <= 0) continue;
                nonZero.add(e);
                total += e.getValue().sum;
                totalTx += e.getValue().count;
            }
        }

        if (nonZero.isEmpty() || total <= 0) {
            return new Dataset(new ArrayList<>(), new String[0], new long[0], new int[0],
                    0L, fmt != null ? fmt.format(0L) : "0", 0, currency);
        }

        int n = Math.min(nonZero.size(), 8);
        int sz = nonZero.size() > 8 ? 9 : n;
        String[] labels = new String[sz];
        long[] values = new long[sz];
        int[] colors = new int[sz];
        int[] counts = new int[sz];

        long restSum = 0;
        int restTx = 0;
        for (int i = 0; i < nonZero.size(); i++) {
            Map.Entry<String, MainActivity.StatAgg> e = nonZero.get(i);
            if (i < 8) {
                labels[i] = e.getKey() != null ? e.getKey() : "Other";
                values[i] = e.getValue().sum;
                colors[i] = palette[i % palette.length];
                counts[i] = e.getValue().count;
            } else {
                restSum += e.getValue().sum;
                restTx += e.getValue().count;
            }
        }
        if (nonZero.size() > 8) {
            labels[8] = "Other";
            values[8] = restSum;
            colors[8] = 0xFF8E9AAF;
            counts[8] = restTx;
        }

        ArrayList<CategorySlice> slices = new ArrayList<>(sz);
        for (int i = 0; i < sz; i++) {
            double pct = (100.0 * values[i]) / total;
            String formatted = fmt != null ? fmt.format(values[i]) : String.valueOf(values[i]);
            slices.add(new CategorySlice(labels[i], values[i], formatted, pct, colors[i], counts[i]));
        }

        String formattedTotal = fmt != null ? fmt.format(total) : String.valueOf(total);
        return new Dataset(slices, labels, values, colors, total, formattedTotal, totalTx, currency);
    }

    private ChartDataEngine() {
    }
}
