package com.example.gallery;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Random;

public class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.GallerHolder> {


    private Random random;

    @NonNull
    @Override
    public GallerHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        random = new Random();
        if (viewType == 1) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.apdater_imp_head, parent, false);
            return new GallerHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.apdater_imp, parent, false);
            return new GallerHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull GallerHolder holder, int position) {

        if (holder.mIv != null) {
            holder.mTvOrder.setText(String.valueOf(position));
            holder.mIv.setBackgroundColor(Color.rgb(random.nextInt(255), random.nextInt(255), random.nextInt(255)));
        } else {
            holder.mTvOrder.setText("head头 = " + String.valueOf(position));
        }
    }


    @Override
    public int getItemViewType(int position) {
        return position % 15 == 0 ? 1 : 0;
    }

    @Override
    public int getItemCount() {
        return 10000;
    }

    public static class GallerHolder extends RecyclerView.ViewHolder {

        private final TextView mTvOrder;
        private final ImageView mIv;

        public GallerHolder(@NonNull View itemView) {
            super(itemView);
            mIv = itemView.findViewById(R.id.iv_avatar);
            mTvOrder = itemView.findViewById(R.id.tv_order);
        }
    }


}
