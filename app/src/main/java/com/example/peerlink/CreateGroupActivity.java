package com.example.peerlink;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.UUID;

public class CreateGroupActivity extends AppCompatActivity {

    private EditText etGroupName, etGroupDescription, etMaxMembers, etStudySchedule, etStudyLocation;
    private Spinner spGroupCategory;
    private ImageView ivGroupPhoto;
    private Button btnSubmitGroup, btnTakeGroupPhoto, btnPickLocation;
    private TextView btnBackCreate;

    private DatabaseHelper databaseHelper;
    private String groupPhotoPath = "";
    private double selectedLat = 0.0;
    private double selectedLng = 0.0;

    private final ActivityResultLauncher<String> requestCameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    launchCamera();
                } else {
                    Toast.makeText(this,
                            "Camera permission is required to take a group photo.",
                            Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Intent> takeGroupPhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null && extras.get("data") instanceof Bitmap) {
                        Bitmap bitmap = (Bitmap) extras.get("data");
                        String savedPath = saveGroupBitmap(bitmap);
                        if (savedPath != null) {
                            groupPhotoPath = savedPath;
                            ivGroupPhoto.setImageBitmap(bitmap);
                            Toast.makeText(this,
                                    "Group photo captured!",
                                    Toast.LENGTH_SHORT).show();
                        }
                    } else if (result.getData().getData() != null) {
                        Uri photoUri = result.getData().getData();
                        ivGroupPhoto.setImageURI(photoUri);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_group);

        databaseHelper = new DatabaseHelper(this);

        etGroupName = findViewById(R.id.etGroupName);
        etGroupDescription = findViewById(R.id.etGroupDescription);
        etMaxMembers = findViewById(R.id.etMaxMembers);
        etStudySchedule = findViewById(R.id.etStudySchedule);
        etStudyLocation = findViewById(R.id.etStudyLocation);
        spGroupCategory = findViewById(R.id.spGroupCategory);
        ivGroupPhoto = findViewById(R.id.ivGroupPhoto);
        btnTakeGroupPhoto = findViewById(R.id.btnTakeGroupPhoto);
        btnPickLocation = findViewById(R.id.btnPickLocation);
        btnSubmitGroup = findViewById(R.id.btnSubmitGroup);
        btnBackCreate = findViewById(R.id.btnBackCreate);

        String[] categories = {
                "Select a Subject",
                "Programming",
                "Database",
                "Mathematics",
                "Web Development",
                "Networking",
                "Software Engineering",
                "Other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spGroupCategory.setAdapter(adapter);

        btnTakeGroupPhoto.setOnClickListener(v -> checkCameraPermissionAndOpen());
        btnPickLocation.setOnClickListener(v -> openMapInExternalApp());
        btnBackCreate.setOnClickListener(v -> finish());
        btnSubmitGroup.setOnClickListener(v -> createGroup());
    }

    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void launchCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(getPackageManager()) != null) {
            takeGroupPhotoLauncher.launch(cameraIntent);
        } else {
            Toast.makeText(this,
                    "No camera app available on this device.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private String saveGroupBitmap(Bitmap bitmap) {
        String fileName = "group_" + UUID.randomUUID().toString() + ".jpg";
        File photoFile = new File(getFilesDir(), fileName);
        try (FileOutputStream fos = new FileOutputStream(photoFile)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.flush();
            return photoFile.getAbsolutePath();
        } catch (IOException e) {
            Toast.makeText(this,
                    "Failed to save group photo.",
                    Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void openMapInExternalApp() {
        String locationQuery = etStudyLocation.getText().toString().trim();
        String uriString = locationQuery.isEmpty()
                ? "geo:0,0?q=Library"
                : "geo:0,0?q=" + Uri.encode(locationQuery);

        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriString));
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Toast.makeText(this,
                    "No map application found.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void createGroup() {
        String name = etGroupName.getText().toString().trim();
        String description = etGroupDescription.getText().toString().trim();
        String membersText = etMaxMembers.getText().toString().trim();
        String schedule = etStudySchedule.getText().toString().trim();
        String location = etStudyLocation.getText().toString().trim();
        String category = spGroupCategory.getSelectedItem().toString();

        if (name.isEmpty()) {
            etGroupName.setError("Please enter a group name");
            etGroupName.requestFocus();
            return;
        }

        if (category.equals("Select a Subject")) {
            Toast.makeText(this, "Please select a subject",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (description.isEmpty()) {
            etGroupDescription.setError("Please enter a description");
            etGroupDescription.requestFocus();
            return;
        }

        if (membersText.isEmpty()) {
            etMaxMembers.setError("Please enter maximum members");
            etMaxMembers.requestFocus();
            return;
        }

        int maxMembers;

        try {
            maxMembers = Integer.parseInt(membersText);
        } catch (NumberFormatException e) {
            etMaxMembers.setError("Please enter a valid number");
            return;
        }

        if (maxMembers < 2 || maxMembers > 100) {
            etMaxMembers.setError("Enter a number between 2 and 100");
            etMaxMembers.requestFocus();
            return;
        }

        if (schedule.isEmpty()) {
            etStudySchedule.setError("Please enter a study schedule");
            etStudySchedule.requestFocus();
            return;
        }

        if (location.isEmpty()) {
            etStudyLocation.setError("Please enter a study location");
            etStudyLocation.requestFocus();
            return;
        }

        // Sesuaikan parameter insertGroup() dengan method dalam DatabaseHelper anda
        boolean inserted = databaseHelper.insertGroup(
                name, category, description, maxMembers, schedule
        );

        if (inserted) {
            Toast.makeText(this, "Study group created successfully!",
                    Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(
                    CreateGroupActivity.this, MainActivity.class
            );

            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Failed to create group. Please try again.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
