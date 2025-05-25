package com.example.gallery;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class GalleryLayoutManger extends GridLayoutManager {

    boolean useLayout = false;
    int currentSpan;
    int max = 0;
    int min = 0;
    private int width;

    private ValueAnimator valueAnimator;
    boolean animating = false;
    private RecyclerView recyclerView;
    private boolean scaleIng;

    /**
     * 列数缩放范围支持【1~9+】出现在屏幕的列数越多绘制越慢
     */
    int[] steps = new int[]{1, 2, 4, 6, 8};

    public GalleryLayoutManger(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        currentSpan = getSpanCount();
    }

    public GalleryLayoutManger(Context context, int spanCount) {
        super(context, spanCount);
        currentSpan = getSpanCount();
    }

    public GalleryLayoutManger(Context context, int spanCount, int orientation, boolean reverseLayout) {
        super(context, spanCount, orientation, reverseLayout);
        currentSpan = getSpanCount();
    }

    public void setRecyclerView(RecyclerView recyclerView) {
        this.recyclerView = recyclerView;
    }

    public void onScaleBegin(float mScaleFactor) {
        this.scaleIng = true;
    }

    public boolean isValueAnimating() {
        return animating || (valueAnimator != null && (valueAnimator.isRunning() || valueAnimator.isStarted()));
    }

    public void onScaleEnd(float mScale) {
        if (animating) {
            return;
        }
        if (mScale > 1.95f) {
            setFinalSpan(2f);
            return;
        }
        if (mScale < 0.05) {
            setFinalSpan(0f);
            return;
        }
        animating = true;
        float toScale = mScale > 1.2f ? 2f : mScale < 0.8f ? 0f : 1f;
        valueAnimator = ValueAnimator.ofFloat(mScale, toScale);
        valueAnimator.setDuration(350);
        valueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(@NonNull ValueAnimator animation) {
                float value = (Float) animation.getAnimatedValue();
                Log.i("onScaleEnd", "mScale = " + mScale + "; toScale = " + toScale + "; value = " + value);
                setScaleFactor(value);
            }
        });
        valueAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                setFinalSpan(toScale);
                animating = false;
            }
        });
        valueAnimator.start();


    }

    private void setFinalSpan(float mScale) {
        // 缩小手势，缩小 列数变多 取 大一步的值作为目标
        if (mScale <= 0) {
            GalleryRecyclerView.mScaleFactor = 1f;
            for (int i = 0; i < steps.length; i++) {
                if (steps[i] == currentSpan) {
                    if (i == steps.length - 1) {
                        currentSpan = steps[i];
                        setSpanCount(currentSpan);
                        break;
                    }
                    currentSpan = steps[i + 1];
                    setSpanCount(currentSpan);
                    break;
                }
            }
            Log.i("GalleryLayoutManger", "setSpanCount = " + currentSpan);
            scaleIng = false;
        }
        // 放大手势，放大 列数变少 取小一步的值作为目标
        if (mScale >= 2) {
            GalleryRecyclerView.mScaleFactor = 1f;
            for (int i = 0; i < steps.length; i++) {
                if (steps[i] == currentSpan) {
                    if (i == 0) {
                        currentSpan = steps[i];
                        setSpanCount(currentSpan);
                        break;
                    }
                    currentSpan = steps[i - 1];
                    setSpanCount(currentSpan);
                    break;
                }
            }
            scaleIng = false;
            Log.i("GalleryLayoutManger", "setSpanCount = " + currentSpan);
        }
    }

    public void setScaleFactor(float mScaleFactor) {
        GalleryRecyclerView.mScaleFactor = mScaleFactor;
        if (width <= 0) {
            width = getWidth() - getPaddingLeft() - getPaddingRight();
        }
        requestLayout();
    }


    public void setUseLayout(boolean useLayout) {
        this.useLayout = useLayout;
    }

    @Override
    public boolean canScrollVertically() {
        return !useLayout && super.canScrollVertically();
    }

    @Override
    public void onScrollStateChanged(int state) {
        super.onScrollStateChanged(state);

    }

    @Override
    public void onLayoutChildren(RecyclerView.Recycler recycler, RecyclerView.State state) {
        int spanWidth = width / currentSpan;
        int newSpanWidth = 0;
        int goSpan = 0;
        if (GalleryRecyclerView.mScaleFactor < 1) {
            for (int i = 0; i < steps.length; i++) {
                if (steps[i] == currentSpan) {
                    if (i == steps.length - 1) {
                        goSpan = steps[i];
                        max = steps[i];
                        break;
                    }
                    goSpan = steps[i + 1];
                    max = steps[i + 1];
                    break;
                }
            }
            float newSpan = currentSpan + (1 - GalleryRecyclerView.mScaleFactor) * (max - currentSpan);
            Log.i("GalleryLayoutManger", "goSpan = " + goSpan + ";newSpan = " + newSpan);
            newSpanWidth = (int) (width / newSpan);
        } else {
            for (int i = 0; i < steps.length; i++) {
                if (steps[i] == currentSpan) {
                    if (i == 0) {
                        goSpan = steps[i];
                        min = steps[i];
                        break;
                    }
                    goSpan = steps[i - 1];
                    min = steps[i - 1];
                    break;
                }
            }
            float newSpan = currentSpan - (GalleryRecyclerView.mScaleFactor - 1) * (currentSpan - min);
            Log.i("GalleryLayoutManger", "goSpan = " + goSpan + ";newSpan = " + newSpan);
            newSpanWidth = (int) (width / newSpan);
        }
        int spanIndex = 0;
        int sumRow = 0;
        int topMargin = 0;
        int lefMargin = 0;

        View child = null;
        GridLayoutManager.LayoutParams lp;
        int newColumn;
        int originColumn;
        int moveColumn;

        int newRow;
        int originRow;
        int moveRow;
        for (int i = 0; i < getChildCount(); i++) {
            child = getChildAt(i);
            if (child != null) {
                lp = (LayoutParams) child.getLayoutParams();
                // 此处只统计跨一列的。 适配 多列头布局
                if (lp.getSpanSize() == 1) {
                    if (spanIndex == 0 && lp.getSpanIndex() != 0) {
                        spanIndex = lp.getSpanIndex();
                    }
                    // 是否换行 取决于 当前view 是否是目标min/max 的 所在行 spanIndex
                    newRow = spanIndex / goSpan;
                    originRow = spanIndex / currentSpan;
                    // 移动的行数
//                    moveRow = newRow - originRow;
                    if (originRow + sumRow > newRow) {
                        moveRow = -1;
                    } else if (originRow + sumRow == newRow) {
                        moveRow = 0;
                    } else {
                        moveRow = 1;
                    }
                    if (GalleryRecyclerView.mScaleFactor < 1) {
                        // 换行在列末尾（ 下一个行首 代表是列末尾(spanIndex + 1) % originSpan == 0）
                        // 缩进后 会传递到下一步
                        if (moveRow == -1 && (spanIndex + 1) % currentSpan == 0) {
                            sumRow = sumRow + moveRow;
                        }
                    } else {
                        // 换行在列末尾（ 下一个行首 代表是列末尾(spanIndex + 1) % originSpan == 0）
                        if (moveRow == 1 && (spanIndex + 1) % currentSpan == 0) {
                            sumRow = sumRow + moveRow;
                        }
                    }

                    topMargin = (int) (moveRow * newSpanWidth * (Math.abs(1 - GalleryRecyclerView.mScaleFactor)));

                    newColumn = spanIndex % goSpan;
                    originColumn = spanIndex % currentSpan;
                    // 移动的列数
                    moveColumn = newColumn - originColumn;
                    if (moveColumn == 0) {
                        lefMargin = (newSpanWidth - spanWidth) * lp.getSpanIndex();
                    } else {
                        lefMargin = (int) (moveColumn * newSpanWidth * (Math.abs(1 - GalleryRecyclerView.mScaleFactor))) + (newSpanWidth - spanWidth) * lp.getSpanIndex();
                    }
                    lp.width = newSpanWidth;
                    lp.leftMargin = lefMargin;
                    lp.topMargin = topMargin;
                    spanIndex++;
                    child.setLayoutParams(lp);
                } else {
                    spanIndex = 0;
                    sumRow = 0;
                }
            }

        }
        super.onLayoutChildren(recycler, state);
    }
}
