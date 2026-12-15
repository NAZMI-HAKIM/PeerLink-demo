package com.example.peerlink;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    public interface OnNotificationClickListener {
        void onNotificationClick(int position, NotificationItem item);
    }

    private final List<NotificationItem> items;
    private final OnNotificationClickListener listener;

    public NotificationAdapter(List<NotificationItem> items,
                               OnNotificationClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notification, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        NotificationItem item = items.get(position);

        holder.tvMessage.setText(item.getMessage());
        holder.tvTime.setText(item.getTimestamp());

        if (item.getIconResId() != 0) {
            holder.ivIcon.setImageResource(item.getIconResId());
        } else {
            holder.ivIcon.setImageResource(android.R.drawable.ic_popup_reminder);
        }

        if (item.isRead()) {

            holder.cardView.setCardBackgroundColor(Color.WHITE);
            holder.tvMessage.setTextColor(Color.parseColor("#777386"));
            holder.tvMessage.setTypeface(null, android.graphics.Typeface.NORMAL);
            holder.tvTime.setTextColor(Color.parseColor("#AAA5B5"));
            holder.ivIcon.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.parseColor("#F0EDFF")));

            holder.tvUnreadDot.setVisibility(View.INVISIBLE);

        } else {

            holder.cardView.setCardBackgroundColor(
                    Color.parseColor("#F0EDFF"));

            holder.tvMessage.setTextColor(Color.parseColor("#35206F"));
            holder.tvMessage.setTypeface(null, android.graphics.Typeface.BOLD);
            holder.tvTime.setTextColor(Color.parseColor("#8276A5"));

            holder.ivIcon.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.parseColor("#E0D7FF")));

            holder.tvUnreadDot.setVisibility(View.VISIBLE);
        }

        holder.itemView.setOnClickListener(v -> {

            int currentPosition = holder.getBindingAdapterPosition();

            if (listener != null &&
                    currentPosition != RecyclerView.NO_POSITION) {

                listener.onNotificationClick(currentPosition, item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        CardView cardView;
        ImageView ivIcon;
        TextView tvMessage, tvTime, tvUnreadDot;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            cardView = itemView.findViewById(R.id.cardNotification);
            ivIcon = itemView.findViewById(R.id.ivNotifIcon);
            tvMessage = itemView.findViewById(R.id.tvNotifMessage);
            tvTime = itemView.findViewById(R.id.tvNotifTime);
            tvUnreadDot = itemView.findViewById(R.id.tvUnreadDot);
        }
    }
}