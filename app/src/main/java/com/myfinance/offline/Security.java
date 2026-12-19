package com.myfinance.offline;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.util.Base64;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * App lock logic. The PIN and the recovery code are never stored in plain text: only a salted PBKDF2 hash is kept.
 * They live in SharedPreferences, NOT in the finance database, so they are never copied into backup files.
 * This lock keeps other people out of the app on an unlocked phone. It does not encrypt the database file.
 */
public class Security {
    static final String P = "security";
    static final int ITER = 20000;
    static final String ALPHA = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";   // no look-alike characters

    static SharedPreferences sp(Context c) { return c.getSharedPreferences(P, Context.MODE_PRIVATE); }

    // ---------- hashing ----------
    static String hash(String secret, byte[] salt) {
        try {
            SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            return Base64.encodeToString(f.generateSecret(new PBEKeySpec(secret.toCharArray(), salt, ITER, 256)).getEncoded(), Base64.NO_WRAP);
        } catch (Exception e) { throw new IllegalStateException("Hashing unavailable: " + e.getMessage()); }
    }
    static byte[] salt() { byte[] s = new byte[16]; new SecureRandom().nextBytes(s); return s; }
    static boolean same(String a, String b) { return MessageDigest.isEqual(a.getBytes(), b.getBytes()); }

    // ---------- PIN ----------
    public static boolean hasPin(Context c) { return sp(c).getString("pin_hash", null) != null; }
    public static void setPin(Context c, String pin) {
        byte[] s = salt();
        sp(c).edit().putString("pin_salt", Base64.encodeToString(s, Base64.NO_WRAP)).putString("pin_hash", hash(pin, s)).putInt("fails", 0).putLong("until", 0).apply();
    }
    public static boolean checkSecret(Context c, String secret, String hashKey, String saltKey) {
        SharedPreferences p = sp(c); String h = p.getString(hashKey, null), s = p.getString(saltKey, null);
        if (h == null || s == null || secret == null) return false;
        return same(h, hash(secret, Base64.decode(s, Base64.NO_WRAP)));
    }
    /** Milliseconds the user must still wait after too many wrong attempts (0 = may try now). */
    public static long waitMs(Context c) { return Math.max(0, sp(c).getLong("until", 0) - System.currentTimeMillis()); }
    /** Returns true when the PIN is right. Wrong tries are counted; after 5 the waiting time doubles each time (30 s up to 15 min). */
    public static boolean tryPin(Context c, String pin) {
        if (waitMs(c) > 0) return false;
        if (checkSecret(c, pin, "pin_hash", "pin_salt")) { sp(c).edit().putInt("fails", 0).putLong("until", 0).apply(); return true; }
        int f = sp(c).getInt("fails", 0) + 1; long until = 0;
        if (f >= 5) until = System.currentTimeMillis() + Math.min(15 * 60000L, 30000L << Math.min(5, f - 5));
        sp(c).edit().putInt("fails", f).putLong("until", until).apply(); return false;
    }
    public static boolean tryRecovery(Context c, String code) {
        if (waitMs(c) > 0) return false;
        String norm = code == null ? "" : code.trim().toUpperCase().replace("-", "").replace(" ", "");
        if (checkSecret(c, norm, "rec_hash", "rec_salt")) { sp(c).edit().putInt("fails", 0).putLong("until", 0).apply(); return true; }
        int f = sp(c).getInt("fails", 0) + 1; long until = f >= 5 ? System.currentTimeMillis() + Math.min(15 * 60000L, 30000L << Math.min(5, f - 5)) : 0;
        sp(c).edit().putInt("fails", f).putLong("until", until).apply(); return false;
    }
    /** Creates a new recovery code (shown once to the user, stored only as a hash). Format XXXXX-XXXXX. */
    public static String newRecoveryCode(Context c) {
        SecureRandom r = new SecureRandom(); StringBuilder b = new StringBuilder();
        for (int i = 0; i < 10; i++) b.append(ALPHA.charAt(r.nextInt(ALPHA.length())));
        byte[] s = salt();
        sp(c).edit().putString("rec_salt", Base64.encodeToString(s, Base64.NO_WRAP)).putString("rec_hash", hash(b.toString(), s)).apply();
        return b.substring(0, 5) + "-" + b.substring(5);
    }
    public static void removePin(Context c) { sp(c).edit().remove("pin_hash").remove("pin_salt").remove("rec_hash").remove("rec_salt").putBoolean("bio", false).putInt("fails", 0).putLong("until", 0).apply(); }

    // ---------- secrets at rest (Android Keystore, AES-256-GCM) ----------
    // Used for the optional Private Server / NAS password so it is not stored in plain text in SharedPreferences.
    // The key never leaves the Android Keystore and cannot be read out of the app.
    static final String SECRET_ALIAS = "mf_secure_prefs_v1";

    static javax.crypto.SecretKey secretKey(boolean create) throws Exception {
        java.security.KeyStore ks = java.security.KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (ks.containsAlias(SECRET_ALIAS)) return (javax.crypto.SecretKey) ks.getKey(SECRET_ALIAS, null);
        if (!create) return null;
        javax.crypto.KeyGenerator kg = javax.crypto.KeyGenerator.getInstance("AES", "AndroidKeyStore");
        kg.init(new android.security.keystore.KeyGenParameterSpec.Builder(SECRET_ALIAS,
                android.security.keystore.KeyProperties.PURPOSE_ENCRYPT | android.security.keystore.KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build());
        return kg.generateKey();
    }

    /** Encrypts a secret for SharedPreferences: returns "enc:" + base64(iv || ciphertext).
     *  If the Keystore is unavailable the value is kept as "plain:" + value so nothing is ever lost. */
    public static String encryptSecret(String value) {
        if (value == null || value.isEmpty()) return "";
        try {
            javax.crypto.Cipher ci = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
            ci.init(javax.crypto.Cipher.ENCRYPT_MODE, secretKey(true));
            byte[] iv = ci.getIV(), ct = ci.doFinal(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            byte[] all = new byte[iv.length + ct.length];
            System.arraycopy(iv, 0, all, 0, iv.length);
            System.arraycopy(ct, 0, all, iv.length, ct.length);
            return "enc:" + Base64.encodeToString(all, Base64.NO_WRAP);
        } catch (Exception e) {
            return "plain:" + value;
        }
    }

    /** Reverses encryptSecret. Legacy plain values (saved before encryption existed) are returned unchanged. */
    public static String decryptSecret(String stored) {
        if (stored == null || stored.isEmpty()) return "";
        if (stored.startsWith("plain:")) return stored.substring(6);
        if (!stored.startsWith("enc:")) return stored;
        try {
            byte[] all = Base64.decode(stored.substring(4), Base64.NO_WRAP);
            byte[] iv = java.util.Arrays.copyOfRange(all, 0, 12), ct = java.util.Arrays.copyOfRange(all, 12, all.length);
            javax.crypto.Cipher ci = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
            ci.init(javax.crypto.Cipher.DECRYPT_MODE, secretKey(false), new javax.crypto.spec.GCMParameterSpec(128, iv));
            return new String(ci.doFinal(ct), java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            return ""; // key gone or value corrupt: the user is asked to re-enter the password
        }
    }

    // ---------- options ----------
    public static final String[] TIMEOUT_LABELS = {"Every time the app is reopened", "After 1 minute", "After 5 minutes", "After 15 minutes"};
    static final long[] TIMEOUT_MS = {0, 60000, 300000, 900000};
    public static int timeoutIndex(Context c) { return Math.max(0, Math.min(3, sp(c).getInt("timeout", 0))); }
    public static void setTimeout(Context c, int i) { sp(c).edit().putInt("timeout", i).apply(); }
    public static long timeoutMs(Context c) { return TIMEOUT_MS[timeoutIndex(c)]; }
    public static boolean bioOn(Context c) { return hasPin(c) && sp(c).getBoolean("bio", false); }
    public static void setBio(Context c, boolean on) { sp(c).edit().putBoolean("bio", on).apply(); }
    public static boolean secureScreen(Context c) { return sp(c).getBoolean("secure_screen", false); }
    public static void setSecureScreen(Context c, boolean on) { sp(c).edit().putBoolean("secure_screen", on).apply(); }

    // ---------- biometric (Android 9+ framework API, no extra library) ----------
    public static boolean bioAvailable(Context c) {
        if (Build.VERSION.SDK_INT < 28) return false;
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                BiometricManager m = c.getSystemService(BiometricManager.class);
                return m != null && m.canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS;
            }
            PackageManager pm = c.getPackageManager();
            return pm.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT);
        } catch (Exception e) { return false; }
    }
    public interface Result { void ok(); }
    /** Shows the system biometric prompt. The PIN always remains available as a fallback. */
    public static void biometric(final Activity a, final Result onOk) {
        if (Build.VERSION.SDK_INT < 28) return;
        try {
            BiometricPrompt p = new BiometricPrompt.Builder(a).setTitle("Unlock My Finance").setNegativeButton("Use PIN", a.getMainExecutor(), (d, w) -> { }).build();
            p.authenticate(new CancellationSignal(), a.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult r) { onOk.ok(); }
            });
        } catch (Exception ignored) { /* PIN entry stays available */ }
    }
}
