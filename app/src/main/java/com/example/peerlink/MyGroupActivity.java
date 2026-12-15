package com.example.peerlink;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MyGroupActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private RecyclerView recyclerMyGroups;
    private EditText etSearchGroups;
    private TextView tvEmptyGroups, tvMyGroupsHeader;
    private TextView btnMyGroupsPrev, tvMyGroupsPageInfo, btnMyGroupsNext;
    private Button btnJoined, btnCreated;

    private MyGroupsAdapter adapter;
    private List<StudyGroup> currentGroups = new ArrayList<>();
    private final List<StudyGroup> filteredGroups = new ArrayList<>();
    private final List<StudyGroup> pagedGroups = new ArrayList<>();

    private boolean showingJoined = true;
    private int currentPage = 1;
    private final int pageSize = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_group);

        databaseHelper = new DatabaseHelper(this);

        recyclerMyGroups = findViewById(R.id.recyclerMyGroups);
        etSearchGroups = findViewById(R.id.etSearchGroups);
        tvEmptyGroups = findViewById(R.id.tvEmptyGroups);
        tvMyGroupsHeader = findViewById(R.id.tvMyGroupsHeader);
        btnJoined = findViewById(R.id.btnJoined);
        btnCreated = findViewById(R.id.btnCreated);

        btnMyGroupsPrev = findViewById(R.id.btnMyGroupsPrev);
        tvMyGroupsPageInfo = findViewById(R.id.tvMyGroupsPageInfo);
        btnMyGroupsNext = findViewById(R.id.btnMyGroupsNext);

        recyclerMyGroups.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MyGroupsAdapter(
                pagedGroups,
                showingJoined,
                (group, action) -> {
                    if (action.equals("leave")) {
                        boolean success = databaseHelper.leaveGroup(group.getId());
                        if (success) {
                            Toast.makeText(this,
                                    "You left the group.",
                                    Toast.LENGTH_SHORT).show();
                            loadGroups(currentPage);
                        }
                    }
                }
        );
        recyclerMyGroups.setAdapter(adapter);

        btnJoined.setOnClickListener(v -> {
            showingJoined = true;
            updateTabs();
            loadGroups(1);
        });

        btnCreated.setOnClickListener(v -> {
            showingJoined = false;
            updateTabs();
            loadGroups(1);
        });

        etSearchGroups.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterGroups(s.toString(), 1);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnMyGroupsPrev.setOnClickListener(v -> {
            if (currentPage > 1) {
                displayPage(currentPage - 1);
            }
        });

        btnMyGroupsNext.setOnClickListener(v -> {
            if (currentPage < getTotalPages()) {
                displayPage(currentPage + 1);
            }
        });

        updateTabs();
        loadGroups(1);
    }

    private void updateTabs() {
        if (showingJoined) {
            tvMyGroupsHeader.setText("JOINED STUDY GROUPS");
            btnJoined.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(Color.rgb(112, 78, 190)));
            btnJoined.setTextColor(Color.WHITE);

            btnCreated.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(Color.WHITE));
            btnCreated.setTextColor(Color.rgb(112, 78, 190));
        } else {
            tvMyGroupsHeader.setText("CREATED STUDY GROUPS");
            btnCreated.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(Color.rgb(112, 78, 190)));
            btnCreated.setTextColor(Color.WHITE);

            btnJoined.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(Color.WHITE));
            btnJoined.setTextColor(Color.rgb(112, 78, 190));
        }
    }

    private void loadGroups(int targetPage) {
        if (showingJoined) {
            currentGroups = databaseHelper.getJoinedGroups();
        } else {
            currentGroups = databaseHelper.getCreatedGroups();
        }

        String keyword = etSearchGroups.getText() != null
                ? etSearchGroups.getText().toString()
                : "";
        filterGroups(keyword, targetPage);
    }

    private void filterGroups(String keyword, int targetPage) {
        filteredGroups.clear();
        String lowerKeyword = keyword.trim().toLowerCase();

        for (StudyGroup group : currentGroups) {
            String title = group.getTitle() != null ? group.getTitle().toLowerCase() : "";
            String category = group.getCategory() != null ? group.getCategory().toLowerCase() : "";

            if (lowerKeyword.isEmpty() || title.contains(lowerKeyword) || category.contains(lowerKeyword)) {
                filteredGroups.add(group);
            }
        }

        if (filteredGroups.isEmpty()) {
            tvEmptyGroups.setVisibility(TextView.VISIBLE);
            recyclerMyGroups.setVisibility(RecyclerView.GONE);

            if (lowerKeyword.isEmpty()) {
                tvEmptyGroups.setText(showingJoined
                        ? "You haven't joined any groups yet."
                        : "You haven't created any groups yet.");
            } else {
                tvEmptyGroups.setText("No matching groups found.");
            }
        } else {
            tvEmptyGroups.setVisibility(TextView.GONE);
            recyclerMyGroups.setVisibility(RecyclerView.VISIBLE);
        }

        displayPage(targetPage);
    }

    private int getTotalPages() {
        if (filteredGroups.isEmpty()) {
            return 1;
        }
        return (int) Math.ceil((double) filteredGroups.size() / pageSize);
    }

    private void displayPage(int page) {
        int totalPages = getTotalPages();
        currentPage = Math.max(1, Math.min(page, totalPages));

        int start = (currentPage - 1) * pageSize;
        int end = Math.min(start + pageSize, filteredGroups.size());

        pagedGroups.clear();
        if (start < end) {
            pagedGroups.addAll(filteredGroups.subList(start, end));
        }

        adapter = new MyGroupsAdapter(
                pagedGroups,
                showingJoined,
                (group, action) -> {
                    if (action.equals("leave")) {
                        boolean success = databaseHelper.leaveGroup(group.getId());
                        if (success) {
                            Toast.makeText(this,
                                    "You left the group.",
                                    Toast.LENGTH_SHORT).show();
                            loadGroups(currentPage);
                        }
                    }
                }
        );
        recyclerMyGroups.setAdapter(adapter);

        tvMyGroupsPageInfo.setText(currentPage + " / " + totalPages);
        boolean hasPrev = currentPage > 1;
        boolean hasNext = currentPage < totalPages;
        btnMyGroupsPrev.setEnabled(hasPrev);
        btnMyGroupsNext.setEnabled(hasNext);
        btnMyGroupsPrev.setTextColor(Color.parseColor(hasPrev ? "#1A73E8" : "#999999"));
        btnMyGroupsNext.setTextColor(Color.parseColor(hasNext ? "#1A73E8" : "#999999"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (databaseHelper != null && recyclerMyGroups != null) {
            loadGroups(currentPage);
        }
    }
}
