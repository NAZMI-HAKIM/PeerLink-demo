
package com.example.peerlink;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class NotificationsActivity extends AppCompatActivity {

    private final List<NotificationItem> allUnreadList = new ArrayList<>();
    private final List<NotificationItem> allReadList = new ArrayList<>();

    private final List<NotificationItem> pagedUnreadList = new ArrayList<>();
    private final List<NotificationItem> pagedReadList = new ArrayList<>();

    private NotificationAdapter unreadAdapter;
    private NotificationAdapter readAdapter;

    private TextView tvUnreadEmpty;
    private TextView tvReadEmpty;

    private TextView btnUnreadPrev, tvUnreadPageInfo, btnUnreadNext;
    private TextView btnReadPrev, tvReadPageInfo, btnReadNext;

    private int unreadPage = 1;
    private int readPage = 1;
    private final int pageSize = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        ImageView btnBack = findViewById(R.id.btnBackNotif);
        TextView tvReadAll = findViewById(R.id.tvReadAll);
        TextView tvClearAll = findViewById(R.id.tvClearAll);

        RecyclerView rvUnread = findViewById(R.id.rvUnreadNotifications);
        RecyclerView rvRead = findViewById(R.id.rvReadNotifications);

        tvUnreadEmpty = findViewById(R.id.tvUnreadEmpty);
        tvReadEmpty = findViewById(R.id.tvReadEmpty);

        btnUnreadPrev = findViewById(R.id.btnUnreadPrev);
        tvUnreadPageInfo = findViewById(R.id.tvUnreadPageInfo);
        btnUnreadNext = findViewById(R.id.btnUnreadNext);

        btnReadPrev = findViewById(R.id.btnReadPrev);
        tvReadPageInfo = findViewById(R.id.tvReadPageInfo);
        btnReadNext = findViewById(R.id.btnReadNext);

        rvUnread.setLayoutManager(new LinearLayoutManager(this));
        rvRead.setLayoutManager(new LinearLayoutManager(this));

        // Sample notifications
        allUnreadList.add(new NotificationItem(
                "Your request to join CS101 has been accepted!",
                "2 mins ago",
                android.R.drawable.ic_popup_reminder,
                false
        ));

        allUnreadList.add(new NotificationItem(
                "Math Study Buddies session is tomorrow!",
                "An hour ago",
                android.R.drawable.ic_menu_agenda,
                false
        ));

        allUnreadList.add(new NotificationItem(
                "You have a new study group invitation!",
                "3 hours ago",
                android.R.drawable.ic_dialog_email,
                false
        ));

        allReadList.add(new NotificationItem(
                "Biology session is tomorrow!",
                "A week ago",
                android.R.drawable.ic_menu_my_calendar,
                true
        ));

        unreadAdapter = new NotificationAdapter(pagedUnreadList, (position, item) -> {
            if (position != RecyclerView.NO_POSITION && position < pagedUnreadList.size()) {
                NotificationItem selectedItem = pagedUnreadList.get(position);
                allUnreadList.remove(selectedItem);

                selectedItem.setRead(true);
                allReadList.add(0, selectedItem);

                refreshLists(unreadPage, 1);
            }
        });

        readAdapter = new NotificationAdapter(pagedReadList, (position, item) -> {
            // Already read
        });

        rvUnread.setAdapter(unreadAdapter);
        rvRead.setAdapter(readAdapter);

        btnBack.setOnClickListener(v -> finish());

        tvReadAll.setOnClickListener(v -> {
            if (!allUnreadList.isEmpty()) {
                for (NotificationItem item : allUnreadList) {
                    item.setRead(true);
                }
                allReadList.addAll(0, allUnreadList);
                allUnreadList.clear();

                refreshLists(1, 1);
            }
        });

        tvClearAll.setOnClickListener(v -> {
            allReadList.clear();
            refreshLists(unreadPage, 1);
        });

        btnUnreadPrev.setOnClickListener(v -> {
            if (unreadPage > 1) {
                displayUnreadPage(unreadPage - 1);
            }
        });

        btnUnreadNext.setOnClickListener(v -> {
            if (unreadPage < getTotalPages(allUnreadList)) {
                displayUnreadPage(unreadPage + 1);
            }
        });

        btnReadPrev.setOnClickListener(v -> {
            if (readPage > 1) {
                displayReadPage(readPage - 1);
            }
        });

        btnReadNext.setOnClickListener(v -> {
            if (readPage < getTotalPages(allReadList)) {
                displayReadPage(readPage + 1);
            }
        });

        refreshLists(1, 1);
    }

    private void refreshLists(int targetUnreadPage, int targetReadPage) {
        displayUnreadPage(targetUnreadPage);
        displayReadPage(targetReadPage);
        updateEmptyMessages();
    }

    private int getTotalPages(List<NotificationItem> list) {
        if (list.isEmpty()) {
            return 1;
        }
        return (int) Math.ceil((double) list.size() / pageSize);
    }

    private void displayUnreadPage(int page) {
        int totalPages = getTotalPages(allUnreadList);
        unreadPage = Math.max(1, Math.min(page, totalPages));

        int start = (unreadPage - 1) * pageSize;
        int end = Math.min(start + pageSize, allUnreadList.size());

        pagedUnreadList.clear();
        if (start < end) {
            pagedUnreadList.addAll(allUnreadList.subList(start, end));
        }

        unreadAdapter.notifyDataSetChanged();
        tvUnreadPageInfo.setText(unreadPage + " / " + totalPages);
        updatePaginationButtonState(btnUnreadPrev, btnUnreadNext, unreadPage, totalPages);
        updateEmptyMessages();
    }

    private void displayReadPage(int page) {
        int totalPages = getTotalPages(allReadList);
        readPage = Math.max(1, Math.min(page, totalPages));

        int start = (readPage - 1) * pageSize;
        int end = Math.min(start + pageSize, allReadList.size());

        pagedReadList.clear();
        if (start < end) {
            pagedReadList.addAll(allReadList.subList(start, end));
        }

        readAdapter.notifyDataSetChanged();
        tvReadPageInfo.setText(readPage + " / " + totalPages);
        updatePaginationButtonState(btnReadPrev, btnReadNext, readPage, totalPages);
        updateEmptyMessages();
    }

    private void updatePaginationButtonState(TextView prevBtn, TextView nextBtn, int currentPage, int totalPages) {
        boolean hasPrev = currentPage > 1;
        boolean hasNext = currentPage < totalPages;

        prevBtn.setEnabled(hasPrev);
        nextBtn.setEnabled(hasNext);

        prevBtn.setTextColor(Color.parseColor(hasPrev ? "#1A73E8" : "#999999"));
        nextBtn.setTextColor(Color.parseColor(hasNext ? "#1A73E8" : "#999999"));
    }

    private void updateEmptyMessages() {
        if (allUnreadList.isEmpty()) {
            tvUnreadEmpty.setText("You're all caught up! 🎉");
            tvUnreadEmpty.setVisibility(View.VISIBLE);
        } else {
            tvUnreadEmpty.setVisibility(View.GONE);
        }

        if (allReadList.isEmpty()) {
            tvReadEmpty.setText("No earlier notifications.");
            tvReadEmpty.setVisibility(View.VISIBLE);
        } else {
            tvReadEmpty.setVisibility(View.GONE);
        }
    }
}