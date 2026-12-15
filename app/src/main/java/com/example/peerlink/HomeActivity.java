package com.example.peerlink;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private TextView tvNotificationBadge;
    private int unreadCount = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        View btnFindGroups = findViewById(R.id.btnFindGroups);
        View btnCreateGroup = findViewById(R.id.btnCreateGroup);
        View btnMyGroups = findViewById(R.id.btnMyGroups);

        TextView tvNotification = findViewById(R.id.tvNotification);
        tvNotificationBadge = findViewById(R.id.tvNotificationBadge);
        TextView btnExploreGroups = findViewById(R.id.btnExploreGroups);

        TextView navFind = findViewById(R.id.navFind);
        TextView navGroups = findViewById(R.id.navGroups);
        TextView navProfile = findViewById(R.id.navProfile);

        btnFindGroups.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        btnExploreGroups.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        btnCreateGroup.setOnClickListener(v ->
                startActivity(new Intent(this, CreateGroupActivity.class)));

        btnMyGroups.setOnClickListener(v ->
                startActivity(new Intent(this, MyGroupActivity.class)));

        tvNotification.setOnClickListener(v ->
                startActivity(new Intent(this, NotificationsActivity.class)));

        navFind.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        navGroups.setOnClickListener(v ->
                startActivity(new Intent(this, MyGroupActivity.class)));

        navProfile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        updateNotificationBadge();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateNotificationBadge();
    }

    private void updateNotificationBadge() {
        if (unreadCount > 0) {
            tvNotificationBadge.setVisibility(View.VISIBLE);
            tvNotificationBadge.setText(unreadCount > 9 ? "9+" : String.valueOf(unreadCount));
        } else {
            tvNotificationBadge.setVisibility(View.GONE);
        }
    }
}
