
package com.example.peerlink;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StudyGroupAdapter extends RecyclerView.Adapter<StudyGroupAdapter.ViewHolder> {

    private final List<StudyGroup> originalList;
    private final List<StudyGroup> filteredList;

    public StudyGroupAdapter(List<StudyGroup> groupList) {
        originalList = new ArrayList<>(groupList);
        filteredList = new ArrayList<>(groupList);
    }

    public void filterGroups(String searchText, String category) {

        filteredList.clear();

        String query = searchText.toLowerCase(Locale.ROOT).trim();
        String selectedCategory = category.toLowerCase(Locale.ROOT);

        for (StudyGroup group : originalList) {

            boolean matchesSearch =
                    group.getTitle().toLowerCase(Locale.ROOT).contains(query)
                            || group.getCategory().toLowerCase(Locale.ROOT).contains(query);

            boolean matchesCategory =
                    selectedCategory.equals("all")
                            || group.getCategory().toLowerCase(Locale.ROOT)
                            .contains(selectedCategory);

            if (matchesSearch && matchesCategory) {
                filteredList.add(group);
            }
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_study_group, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        StudyGroup group = filteredList.get(position);

        holder.tvTitle.setText(group.getTitle());
        holder.tvCategory.setText(group.getCategory());
        holder.tvMembers.setText(group.getMembers());
        holder.tvSchedule.setText(group.getSchedule());

        holder.btnJoin.setOnClickListener(v -> {

            Intent intent = new Intent(
                    v.getContext(),
                    GroupDetailsActivity.class
            );

            intent.putExtra("title", group.getTitle());
            intent.putExtra("category", group.getCategory());
            intent.putExtra("members", group.getMembers());
            intent.putExtra("schedule", group.getSchedule());

            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle, tvCategory, tvMembers, tvSchedule;
        Button btnJoin;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTitle = itemView.findViewById(R.id.tvGroupTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvMembers = itemView.findViewById(R.id.tvMembers);
            tvSchedule = itemView.findViewById(R.id.tvSchedule);
            btnJoin = itemView.findViewById(R.id.btnJoin);
        }
    }
}
