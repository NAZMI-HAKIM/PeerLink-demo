package com.example.peerlink;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class GroupDetailsActivity extends AppCompatActivity {

    private boolean isJoined = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_details);

        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvCategory = findViewById(R.id.tvDetailCategory);
        TextView tvMembers = findViewById(R.id.tvDetailMembers);
        TextView tvSchedule = findViewById(R.id.tvDetailSchedule);
        TextView tvLocation = findViewById(R.id.tvDetailLocation);

        Button btnJoin = findViewById(R.id.btnJoinDetail);
        Button btnViewMap = findViewById(R.id.btnViewMapDetail);
        Button btnBack = findViewById(R.id.btnBackDetail);

        String title = getIntent().getStringExtra("title");
        String category = getIntent().getStringExtra("category");
        String members = getIntent().getStringExtra("members");
        String schedule = getIntent().getStringExtra("schedule");
        String location = getIntent().getStringExtra("location");

        String safeTitle = (title != null && !title.isEmpty()) ? title : "Study Group";
        String safeLocation = (location != null && !location.isEmpty())
                ? location
                : "Campus Library";

        tvTitle.setText(safeTitle);
        tvCategory.setText(category != null ? category : "");
        tvMembers.setText(members != null ? members : "");
        tvSchedule.setText(schedule != null ? schedule : "");
        tvLocation.setText(safeLocation);

        btnBack.setOnClickListener(v -> finish());

        btnViewMap.setOnClickListener(v -> openLocationOnMap(safeLocation));

        btnJoin.setOnClickListener(v -> {
            if (!isJoined) {
                isJoined = true;
                btnJoin.setText("Join Request Sent ✓");
                btnJoin.setEnabled(false);

                // If you have a method in DatabaseHelper to save notifications,
                // you can call it here:
                // DatabaseHelper db = new DatabaseHelper(this);
                // db.insertNotification("Join Request", "You requested to join " + safeTitle);

                Toast.makeText(this,
                        "Join request submitted!",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openLocationOnMap(String locationQuery) {
        String uriString = "geo:0,0?q=" + Uri.encode(locationQuery);
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriString));
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Toast.makeText(this,
                    "No map application available on this device.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
