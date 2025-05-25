package com.example.gallery;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class GalleryRecyclerView extends RecyclerView {

    public static float mScaleFactor = 1f;

    private ScaleGestureDetector mScaleGestureDetector;
    private GalleryLayoutManger galleryLayoutManger;

    public GalleryRecyclerView(@NonNull Context context) {
        super(context);
        init();
    }

    public GalleryRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public GalleryRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }


    private void init() {

        mScaleGestureDetector = new ScaleGestureDetector(getContext(), new ScaleGestureDetector.OnScaleGestureListener() {

            private float initialSpan;

            @Override
            public boolean onScale(@NonNull ScaleGestureDetector detector) {

                if (galleryLayoutManger.isValueAnimating()) {
                    return true;
                }

//                float spanX = detector.getCurrentSpanX();
//                float spanY = detector.getCurrentSpanY();
//                float customScale = (spanX + spanY) / initialSpan;  // 自定义缩放因子

                float scale = detector.getScaleFactor();
                if (scale > 1f) {
                    if (mScaleFactor < 0.05f) {
                        mScaleFactor = 0.05f;
                    }
                } else {
                    if (mScaleFactor < 0.05f) {
                        scale = 0f;
                    }
                }

                mScaleFactor = mScaleFactor * scale;
                mScaleFactor = Math.max(0f, Math.min(mScaleFactor, 2f));
                galleryLayoutManger.setScaleFactor(mScaleFactor);
                Log.i("ScaleGestureDetector", "ScaleGestureDetector = " + mScaleFactor);
                return true;
            }

            @Override
            public boolean onScaleBegin(@NonNull ScaleGestureDetector detector) {
//                float spanX = detector.getCurrentSpanX();
//                float spanY = detector.getCurrentSpanY();
//                initialSpan = spanX + spanY;
                galleryLayoutManger.onScaleBegin(mScaleFactor);
                return true;
            }

            @Override
            public void onScaleEnd(@NonNull ScaleGestureDetector detector) {
                galleryLayoutManger.onScaleEnd(mScaleFactor);
            }
        });

        setHasFixedSize(true);
        galleryLayoutManger = new GalleryLayoutManger(getContext(), 4);
        setLayoutManager(galleryLayoutManger);
        galleryLayoutManger.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return getAdapter().getItemViewType(position) == 1 ? galleryLayoutManger.getSpanCount() : 1;
            }
        });
    }

    private boolean useLayout = false;

    @Override
    public boolean onInterceptTouchEvent(MotionEvent e) {
        if (e.getPointerCount() > 1) {
            mScaleGestureDetector.onTouchEvent(e);
            if (!useLayout) {
                getParent().requestDisallowInterceptTouchEvent(true);
                galleryLayoutManger.setUseLayout(useLayout);
                useLayout = true;
            }
            return true;
        } else {
            if (useLayout) {
                getParent().requestDisallowInterceptTouchEvent(false);
                postDelayed(() -> galleryLayoutManger.setUseLayout(useLayout), 600);
                useLayout = false;
            }
            return super.onInterceptTouchEvent(e);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getPointerCount() > 1) {
            mScaleGestureDetector.onTouchEvent(e);
            if (!useLayout) {
                getParent().requestDisallowInterceptTouchEvent(true);
                galleryLayoutManger.setUseLayout(useLayout);
                useLayout = true;
            }
            return true;
        } else {
            if (useLayout) {
                getParent().requestDisallowInterceptTouchEvent(false);
                postDelayed(() -> galleryLayoutManger.setUseLayout(useLayout), 600);
                useLayout = false;
            }
            return super.onTouchEvent(e);
        }

    }
}
