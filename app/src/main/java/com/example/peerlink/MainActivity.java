package com.example.peerlink;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private StudyGroupAdapter adapter;

    private final List<StudyGroup> allGroups = new ArrayList<>();
    private final List<StudyGroup> filteredGroups = new ArrayList<>();
    private final List<StudyGroup> pagedGroups = new ArrayList<>();

    private DatabaseHelper databaseHelper;
    private EditText etSearch;
    private Button btnAll, btnScience, btnMathematics, btnEngineering, btnProgramming, btnScanQr;
    private TextView btnPrevPage, btnNextPage, tvPageInfo;

    private String selectedCategory = "All";
    private int currentPage = 1;
    private final int pageSize = 4;

    private final ActivityResultLauncher<String> requestCameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    launchScanIntent();
                } else {
                    Toast.makeText(this,
                            "Camera permission is required to scan a QR code.",
                            Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Intent> scanResultLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String scannedValue = result.getData().getStringExtra("SCAN_RESULT");
                    if (scannedValue != null && !scannedValue.trim().isEmpty()) {
                        handleScannedGroup(scannedValue.trim());
                    } else {
                        Toast.makeText(this,
                                "No QR code data detected.",
                                Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        LinearLayout btnBackHome = findViewById(R.id.btnBackHome);
        if (btnBackHome != null) {
            btnBackHome.setOnClickListener(v -> finish());
        }

        etSearch = findViewById(R.id.etSearch);
        btnAll = findViewById(R.id.btnAll);
        btnScience = findViewById(R.id.btnScience);
        btnMathematics = findViewById(R.id.btnMathematics);
        btnEngineering = findViewById(R.id.btnEngineering);
        btnProgramming = findViewById(R.id.btnProgramming);
        btnScanQr = findViewById(R.id.btnScanQr);

        btnPrevPage = findViewById(R.id.btnPrevPage);
        tvPageInfo = findViewById(R.id.tvPageInfo);
        btnNextPage = findViewById(R.id.btnNextPage);

        recyclerView = findViewById(R.id.recyclerViewRecents);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new StudyGroupAdapter(pagedGroups);
        recyclerView.setAdapter(adapter);

        setupCategoryButtons();
        setupSearchInput();
        setupPaginationButtons();

        if (btnScanQr != null) {
            btnScanQr.setOnClickListener(v -> checkCameraPermissionAndScan());
        }

        loadGroups();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGroups();
    }

    private void loadGroups() {
        allGroups.clear();

        // Existing sample groups
        allGroups.add(new StudyGroup(
                "CS101 Study Group",
                "Programming",
                "8/10 members",
                "Tue, 2:00 PM"
        ));

        allGroups.add(new StudyGroup(
                "ICT603 Study Group",
                "Engineering",
                "8/10 members",
                "Wed, 2:00 PM"
        ));

        // Groups created by users in SQLite
        allGroups.addAll(databaseHelper.getAllGroups());

        applyFilterAndPagination(1);
    }

    private void setupCategoryButtons() {
        btnAll.setOnClickListener(v -> selectCategory("All", btnAll));
        btnScience.setOnClickListener(v -> selectCategory("Science", btnScience));
        btnMathematics.setOnClickListener(v -> selectCategory("Mathematics", btnMathematics));
        btnEngineering.setOnClickListener(v -> selectCategory("Engineering", btnEngineering));
        btnProgramming.setOnClickListener(v -> selectCategory("Programming", btnProgramming));
    }

    private void selectCategory(String category, Button activeButton) {
        selectedCategory = category;

        Button[] allButtons = {btnAll, btnScience, btnMathematics, btnEngineering, btnProgramming};
        for (Button button : allButtons) {
            button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#E9E2FF")));
            button.setTextColor(Color.parseColor("#5325E8"));
        }

        activeButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#5325E8")));
        activeButton.setTextColor(Color.WHITE);

        applyFilterAndPagination(1);
    }

    private void setupSearchInput() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilterAndPagination(1);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupPaginationButtons() {
        btnPrevPage.setOnClickListener(v -> {
            if (currentPage > 1) {
                displayPage(currentPage - 1);
            }
        });

        btnNextPage.setOnClickListener(v -> {
            if (currentPage < getTotalPages()) {
                displayPage(currentPage + 1);
            }
        });
    }

    private void applyFilterAndPagination(int targetPage) {
        String query = etSearch.getText() != null
                ? etSearch.getText().toString().trim().toLowerCase()
                : "";

        filteredGroups.clear();

        for (StudyGroup group : allGroups) {
            String title = group.getTitle() != null ? group.getTitle().toLowerCase() : "";
            String category = group.getCategory() != null ? group.getCategory() : "";

            boolean matchesCategory = selectedCategory.equals("All")
                    || category.equalsIgnoreCase(selectedCategory);

            boolean matchesQuery = query.isEmpty()
                    || title.contains(query)
                    || category.toLowerCase().contains(query);

            if (matchesCategory && matchesQuery) {
                filteredGroups.add(group);
            }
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

        int startIndex = (currentPage - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, filteredGroups.size());

        pagedGroups.clear();
        if (startIndex < endIndex) {
            pagedGroups.addAll(filteredGroups.subList(startIndex, endIndex));
        }

        adapter.notifyDataSetChanged();

        tvPageInfo.setText(currentPage + " / " + totalPages);
        btnPrevPage.setEnabled(currentPage > 1);
        btnNextPage.setEnabled(currentPage < totalPages);
        btnPrevPage.setTextColor(Color.parseColor(currentPage > 1 ? "#1A73E8" : "#999999"));
        btnNextPage.setTextColor(Color.parseColor(currentPage < totalPages ? "#1A73E8" : "#999999"));
    }

    private void checkCameraPermissionAndScan() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            launchScanIntent();
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void launchScanIntent() {
        Intent scanIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (scanIntent.resolveActivity(getPackageManager()) != null) {
            scanResultLauncher.launch(scanIntent);
        } else {
            Toast.makeText(this,
                    "Camera is not available on this device.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void handleScannedGroup(String scannedValue) {
        for (StudyGroup group : allGroups) {
            if (group.getTitle() != null && group.getTitle().equalsIgnoreCase(scannedValue)) {
                Intent intent = new Intent(MainActivity.this, GroupDetailsActivity.class);
                intent.putExtra("title", group.getTitle());
                intent.putExtra("category", group.getCategory());
                intent.putExtra("members", group.getMembers());
                intent.putExtra("schedule", group.getSchedule());
                startActivity(intent);
                return;
            }
        }

        Toast.makeText(this,
                "Scanned: " + scannedValue + " (No matching group found)",
                Toast.LENGTH_SHORT).show();
    }
}
