
package com.example.peerlink;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MyGroupsAdapter extends RecyclerView.Adapter<MyGroupsAdapter.GroupViewHolder> {

    public interface OnGroupActionListener {
        void onAction(StudyGroup group, String action);
    }

    private final List<StudyGroup> groupList;
    private final boolean showingJoined;
    private final OnGroupActionListener listener;

    public MyGroupsAdapter(List<StudyGroup> groupList,
                           boolean showingJoined,
                           OnGroupActionListener listener) {
        this.groupList = groupList;
        this.showingJoined = showingJoined;
        this.listener = listener;
    }

    @NonNull
    @Override
    public GroupViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_group, parent, false);

        return new GroupViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull GroupViewHolder holder, int position) {

        StudyGroup group = groupList.get(position);

        holder.tvTitle.setText(group.getTitle());
        holder.tvCategory.setText(group.getCategory());
        holder.tvMembers.setText(group.getMembers());
        holder.tvSchedule.setText(group.getSchedule());

        holder.btnAction.setVisibility(
                showingJoined ? View.VISIBLE : View.GONE
        );

        if (showingJoined) {
            holder.btnAction.setText("Leave Group");
            holder.btnAction.setOnClickListener(v ->
                    listener.onAction(group, "leave")
            );
        }

        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();

            Intent intent = new Intent(
                    context, GroupDetailsActivity.class
            );

            intent.putExtra("groupId", group.getId());
            intent.putExtra("title", group.getTitle());
            intent.putExtra("category", group.getCategory());
            intent.putExtra("members", group.getMembers());
            intent.putExtra("schedule", group.getSchedule());

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return groupList.size();
    }

    static class GroupViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle, tvCategory, tvMembers, tvSchedule;
        Button btnAction;

        public GroupViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTitle = itemView.findViewById(R.id.tvMyGroupTitle);
            tvCategory = itemView.findViewById(R.id.tvMyGroupCategory);
            tvMembers = itemView.findViewById(R.id.tvMyGroupMembers);
            tvSchedule = itemView.findViewById(R.id.tvMyGroupSchedule);
            btnAction = itemView.findViewById(R.id.btnMyGroupAction);
        }
    }
}