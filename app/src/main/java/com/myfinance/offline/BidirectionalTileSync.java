package com.myfinance.offline;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * Bidirectional, single-timeline tile elevation, shadow, and collapse/expand synchronizer
 * tailored to the MyFinance Neumorphism theme.
 *
 * Progress convention:
 *   0.0f = Expanded resting state (all tiles visible, full floating depth)
 *   1.0f = Collapsed resting state (extra rows collapsed, settled depth)
 */
public class BidirectionalTileSync extends LinearLayout {

    private static final long FULL_DURATION_MS = 879L;

    private final List<View> trackedTiles = new ArrayList<>();
    private final List<View> extraTiles = new ArrayList<>();
    private final List<Charts.BudgetRing> trackedRings = new ArrayList<>();
    private boolean[] replayed = new boolean[0];
    private View extraContainer;

    private ValueAnimator animator;
    private float progress = 0f;          // 0 = expanded, 1 = collapsed
    private float targetProgress = 0f;

    private float originX = 0f;
    private float originY = 0f;
    private float[] normDistances = new float[0];
    private float[] dirX = new float[0];
    private float[] dirY = new float[0];
    private int expandedExtraHeight = -1;
    private float baseRestElevationPx = 0f;

    private Runnable onStateChanged;

    public BidirectionalTileSync(Context context) {
        super(context);
        setOrientation(VERTICAL);
        setClipChildren(false);
        setClipToPadding(false);
        if (Build.VERSION.SDK_INT >= 21) {
            setClipToOutline(false);
        }
        baseRestElevationPx = dp(5f);
    }

    public void configure(
            boolean lightTheme,
            boolean initiallyExpanded,
            List<View> allTiles,
            List<View> collapsibleTiles,
            List<Charts.BudgetRing> rings,
            View extraBox,
            Runnable stateCallback) {
        this.trackedTiles.clear();
        if (allTiles != null) this.trackedTiles.addAll(allTiles);
        this.extraTiles.clear();
        if (collapsibleTiles != null) this.extraTiles.addAll(collapsibleTiles);
        this.trackedRings.clear();
        if (rings != null) this.trackedRings.addAll(rings);
        this.extraContainer = extraBox;
        this.onStateChanged = stateCallback;

        this.progress = initiallyExpanded ? 0f : 1f;
        this.targetProgress = this.progress;
        this.expandedExtraHeight = -1;

        applyInitialState(initiallyExpanded);
    }

    private void applyInitialState(boolean expanded) {
        if (extraContainer != null) {
            if (extraContainer instanceof ViewGroup) {
                ((ViewGroup) extraContainer).setClipChildren(!expanded);
                ((ViewGroup) extraContainer).setClipToPadding(!expanded);
            }
            ViewGroup.LayoutParams lp = extraContainer.getLayoutParams();
            if (lp != null) {
                lp.height = expanded ? ViewGroup.LayoutParams.WRAP_CONTENT : 0;
                extraContainer.setLayoutParams(lp);
            }
            extraContainer.setVisibility(expanded ? VISIBLE : GONE);
            extraContainer.setAlpha(expanded ? 1f : 0f);
        }
        for (int i = 0; i < trackedTiles.size(); i++) {
            View tile = trackedTiles.get(i);
            resetTileRestState(tile, !expanded && extraTiles.contains(tile));
        }
    }

    public boolean isExpanded() {
        return targetProgress < 0.5f;
    }

    public void toggleFromTile(View originTile, float touchX, float touchY, int accent) {
        boolean willCollapse = isExpanded();
        animateTo(willCollapse ? 1f : 0f, originTile, touchX, touchY, accent);
    }

    public void animateTo(final float newTarget, View originTile, float touchX, float touchY, int accent) {
        this.targetProgress = Math.max(0f, Math.min(1f, newTarget));

        if (originTile != null) {
            float lx = (touchX >= 0f && touchX <= originTile.getWidth())
                    ? touchX : originTile.getWidth() * 0.5f;
            float ly = (touchY >= 0f && touchY <= originTile.getHeight())
                    ? touchY : originTile.getHeight() * 0.5f;
            float[] pt = pointInSelf(originTile, lx, ly);
            originX = pt[0];
            originY = pt[1];
        } else {
            originX = getWidth() * 0.5f;
            originY = getHeight() * 0.5f;
        }

        prepareMeasurements();

        if (animator != null) {
            animator.cancel();
        }

        float delta = Math.abs(targetProgress - progress);
        if (delta < 0.001f) {
            progress = targetProgress;
            applyFrame(progress, 0f);
            finalizeState();
            return;
        }

        if (extraContainer != null && extraContainer.getVisibility() != VISIBLE) {
            extraContainer.setVisibility(VISIBLE);
        }

        replayed = new boolean[trackedTiles.size()];
        for (int i = 0; i < trackedTiles.size(); i++) {
            View tv = trackedTiles.get(i);
            tv.animate().cancel();
            tv.setLayerType(LAYER_TYPE_HARDWARE, null);
        }

        long duration = Math.max(180L, Math.round(FULL_DURATION_MS * delta));
        animator = ValueAnimator.ofFloat(progress, targetProgress);
        animator.setDuration(duration);
        if (Build.VERSION.SDK_INT >= 21) {
            animator.setInterpolator(new PathInterpolator(0.38f, 0.0f, 0.22f, 1.0f));
        }
        animator.addUpdateListener(a -> {
            progress = (Float) a.getAnimatedValue();
            float direction = (targetProgress > 0.5f) ? 1f : -1f; // +1 collapsing, -1 expanding
            applyFrame(progress, direction);
        });
        animator.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled = false;

            @Override
            public void onAnimationCancel(Animator animation) {
                cancelled = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (!cancelled) {
                    progress = targetProgress;
                    finalizeState();
                }
            }
        });
        animator.start();
    }

    private void prepareMeasurements() {
        if (extraContainer != null && expandedExtraHeight <= 0) {
            ViewGroup.LayoutParams lp = extraContainer.getLayoutParams();
            int prevH = lp != null ? lp.height : ViewGroup.LayoutParams.WRAP_CONTENT;
            if (lp != null) {
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                extraContainer.setLayoutParams(lp);
            }
            int widthSpec = MeasureSpec.makeMeasureSpec(
                    Math.max(getWidth() - getPaddingLeft() - getPaddingRight(), 1),
                    MeasureSpec.AT_MOST);
            int heightSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
            extraContainer.measure(widthSpec, heightSpec);
            expandedExtraHeight = Math.max(1, extraContainer.getMeasuredHeight());
            if (lp != null) {
                lp.height = prevH;
                extraContainer.setLayoutParams(lp);
            }
        }

        int n = trackedTiles.size();
        normDistances = new float[n];
        dirX = new float[n];
        dirY = new float[n];

        float maxD = dp(80f);
        float[] rawD = new float[n];
        for (int i = 0; i < n; i++) {
            View tv = trackedTiles.get(i);
            if (tv.getWidth() == 0 && tv.getHeight() == 0) {
                rawD[i] = -1f;
                dirX[i] = 0f;
                dirY[i] = 1f;
                continue;
            }
            float[] center = pointInSelf(tv, tv.getWidth() * 0.5f, tv.getHeight() * 0.5f);
            float dx = center[0] - originX;
            float dy = center[1] - originY;
            float d = (float) Math.hypot(dx, dy);
            rawD[i] = d;
            dirX[i] = d > 1f ? (dx / d) : 0f;
            dirY[i] = d > 1f ? (dy / d) : 0f;
            if (d > maxD) maxD = d;
        }
        for (int i = 0; i < n; i++) {
            normDistances[i] = rawD[i] < 0f ? 0.85f : Math.min(1f, rawD[i] / maxD);
        }
    }

    private void applyFrame(float p, float direction) {
        if (extraContainer != null && expandedExtraHeight > 0) {
            if (extraContainer instanceof ViewGroup) {
                boolean clipExtra = p > 0.001f;
                ((ViewGroup) extraContainer).setClipChildren(clipExtra);
                ((ViewGroup) extraContainer).setClipToPadding(clipExtra);
            }
            float expandFactor = 1f - p;
            ViewGroup.LayoutParams lp = extraContainer.getLayoutParams();
            if (lp != null) {
                lp.height = Math.max(0, Math.round(expandedExtraHeight * expandFactor));
                extraContainer.setLayoutParams(lp);
            }
            extraContainer.setAlpha(smoothStep(0.05f, 0.95f, expandFactor));
        }

        float front = p * 1.24f - 0.12f;
        float sigma = 0.24f;
        float twoSigSq = 2f * sigma * sigma;
        float globalEnv = (float) Math.sin(Math.PI * Math.max(0f, Math.min(1f, p)));

        replayed = new boolean[trackedTiles.size()];
        for (int i = 0; i < trackedTiles.size(); i++) {
            View tv = trackedTiles.get(i);
            float dist = i < normDistances.length ? normDistances[i] : 0f;
            float d = front - dist;
            float wave = (float) Math.exp(-(d * d) / twoSigSq) * globalEnv;

            boolean isExtra = extraTiles.contains(tv);
            if (isExtra) {
                float localP = clamp01((p - dist * 0.35f) / 0.65f);
                float ease = localP * localP * (3f - 2f * localP);
                float expandAmt = 1f - ease;

                tv.setAlpha(expandAmt);
                tv.setScaleX(0.92f + 0.08f * expandAmt + 0.025f * wave);
                tv.setScaleY(0.92f + 0.08f * expandAmt + 0.025f * wave);
                tv.setTranslationY(-dp(10f) * ease - dp(5.5f) * wave);
                if (Build.VERSION.SDK_INT >= 21) {
                    float restZ = baseRestElevationPx * expandAmt;
                    float waveLift = dp(9f) * wave;
                    tv.setElevation(Math.max(0f, restZ));
                    tv.setTranslationZ(waveLift);
                }
            } else {
                float settleDip = -dp(1.2f) * p;
                tv.setAlpha(1f);
                tv.setScaleX(1f + 0.028f * wave);
                tv.setScaleY(1f + 0.028f * wave);
                tv.setTranslationY(-dp(5.5f) * wave);
                if (Build.VERSION.SDK_INT >= 21) {
                    tv.setElevation(Math.max(dp(1.5f), baseRestElevationPx + settleDip));
                    tv.setTranslationZ(dp(10f) * wave);
                }
                float tilt = direction * (-(d / sigma) * wave * 2.2f);
                tv.setRotationX(-dirY[i] * tilt);
                tv.setRotationY(dirX[i] * tilt);
            }


        }
    }

    private void finalizeState() {
        boolean collapsed = targetProgress >= 0.5f;
        if (extraContainer != null) {
            if (extraContainer instanceof ViewGroup) {
                ((ViewGroup) extraContainer).setClipChildren(collapsed);
                ((ViewGroup) extraContainer).setClipToPadding(collapsed);
            }
            ViewGroup.LayoutParams lp = extraContainer.getLayoutParams();
            if (lp != null) {
                lp.height = collapsed ? 0 : ViewGroup.LayoutParams.WRAP_CONTENT;
                extraContainer.setLayoutParams(lp);
            }
            extraContainer.setVisibility(collapsed ? GONE : VISIBLE);
            extraContainer.setAlpha(collapsed ? 0f : 1f);
        }
        replayed = new boolean[trackedTiles.size()];
        for (int i = 0; i < trackedTiles.size(); i++) {
            View tv = trackedTiles.get(i);
            tv.setLayerType(LAYER_TYPE_NONE, null);
            boolean hiddenExtra = collapsed && extraTiles.contains(tv);
            resetTileRestState(tv, hiddenExtra);

        }
        if (onStateChanged != null) {
            onStateChanged.run();
        }
    }

    private void resetTileRestState(View tv, boolean hiddenExtra) {
        tv.setScaleX(hiddenExtra ? 0.92f : 1f);
        tv.setScaleY(hiddenExtra ? 0.92f : 1f);
        tv.setTranslationY(0f);
        tv.setRotationX(0f);
        tv.setRotationY(0f);
        tv.setAlpha(hiddenExtra ? 0f : 1f);
        if (Build.VERSION.SDK_INT >= 21) {
            tv.setElevation(hiddenExtra ? 0f : baseRestElevationPx);
            tv.setTranslationZ(0f);
        }
    }

    private float[] pointInSelf(View v, float vx, float vy) {
        float px = vx;
        float py = vy;
        View cur = v;
        while (cur != null && cur != this) {
            px += cur.getX();
            py += cur.getY();
            Object p = cur.getParent();
            cur = (p instanceof View) ? (View) p : null;
        }
        return new float[]{px, py};
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }

    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    private static float smoothStep(float edge0, float edge1, float x) {
        float t = clamp01((x - edge0) / (edge1 - edge0));
        return t * t * (3f - 2f * t);
    }
}
