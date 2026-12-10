package com.example.artdiscovery.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.artdiscovery.R;
import com.example.artdiscovery.model.Artwork;

import java.util.List;

public class ArtAdapter extends BaseAdapter {

    public interface OnRemoveClickListener {
        void onRemoveClick(Artwork artwork, int position);
    }

    private final Context context;
    private final List<Artwork> artworks;
    private final boolean showDeleteButton;
    private final OnRemoveClickListener removeListener;

    public ArtAdapter(Context context, List<Artwork> artworks, boolean showDeleteButton, OnRemoveClickListener removeListener) {
        this.context = context;
        this.artworks = artworks;
        this.showDeleteButton = showDeleteButton;
        this.removeListener = removeListener;
    }

    @Override
    public int getCount() {
        return artworks != null ? artworks.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        return artworks.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_artwork, parent, false);
            holder = new ViewHolder();
            holder.ivArtwork = convertView.findViewById(R.id.ivItemArtwork);
            holder.tvTitle = convertView.findViewById(R.id.tvItemTitle);
            holder.tvArtist = convertView.findViewById(R.id.tvItemArtist);
            holder.tvDate = convertView.findViewById(R.id.tvItemDate);
            holder.btnRemove = convertView.findViewById(R.id.btnRemoveItem);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Artwork item = artworks.get(position);
        holder.tvTitle.setText(item.getTitle() != null ? item.getTitle() : "");
        holder.tvArtist.setText(item.getArtist() != null ? item.getArtist() : "");
        holder.tvDate.setText(item.getDateDisplay() != null ? item.getDateDisplay() : "");
        holder.ivArtwork.setImageResource(android.R.drawable.ic_menu_gallery);

        // Day 7 串接圖片載入庫（例如 Glide）後，可在此依據 item.getImageUrl() 載入縮圖

        if (showDeleteButton) {
            holder.btnRemove.setVisibility(View.VISIBLE);
            holder.btnRemove.setOnClickListener(v -> {
                if (removeListener != null) {
                    removeListener.onRemoveClick(item, position);
                }
            });
        } else {
            holder.btnRemove.setVisibility(View.GONE);
            holder.btnRemove.setOnClickListener(null);
        }

        return convertView;
    }

    private static class ViewHolder {
        ImageView ivArtwork;
        TextView tvTitle;
        TextView tvArtist;
        TextView tvDate;
        ImageButton btnRemove;
    }
}