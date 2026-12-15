package com.example.peerlink;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class ProfileActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "PeerLinkProfile";
    private static final String KEY_NAME = "name";
    private static final String KEY_COURSE = "course";
    private static final String KEY_SEMESTER = "semester";
    private static final String KEY_BIO = "bio";
    private static final String KEY_INTERESTS = "interests";
    private static final String KEY_PHOTO_PATH = "photo_path";

    private EditText etName, etCourse, etSemester, etBio, etInterests;
    private ImageView ivProfilePhoto;
    private SharedPreferences preferences;
    private String currentPhotoPath = "";

    private final ActivityResultLauncher<String> requestCameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    launchCamera();
                } else {
                    Toast.makeText(this,
                            "Camera permission is required to take a profile photo.",
                            Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Intent> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null && extras.get("data") instanceof Bitmap) {
                        Bitmap photoBitmap = (Bitmap) extras.get("data");
                        String savedPath = saveBitmapToInternalStorage(photoBitmap);
                        if (savedPath != null) {
                            currentPhotoPath = savedPath;
                            ivProfilePhoto.setImageBitmap(photoBitmap);
                            preferences.edit().putString(KEY_PHOTO_PATH, currentPhotoPath).apply();
                            Toast.makeText(this,
                                    "Profile photo updated!",
                                    Toast.LENGTH_SHORT).show();
                        }
                    } else if (result.getData().getData() != null) {
                        Uri photoUri = result.getData().getData();
                        ivProfilePhoto.setImageURI(photoUri);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        ivProfilePhoto = findViewById(R.id.ivProfilePhoto);
        etName = findViewById(R.id.etProfileName);
        etCourse = findViewById(R.id.etProfileCourse);
        etSemester = findViewById(R.id.etProfileSemester);
        etBio = findViewById(R.id.etProfileBio);
        etInterests = findViewById(R.id.etProfileInterests);

        Button btnTakePhoto = findViewById(R.id.btnTakePhoto);
        Button btnSave = findViewById(R.id.btnSaveProfile);
        Button btnBack = findViewById(R.id.btnBackProfile);

        loadProfile();

        btnTakePhoto.setOnClickListener(v -> checkCameraPermissionAndOpen());
        btnSave.setOnClickListener(v -> saveProfile());
        btnBack.setOnClickListener(v -> finish());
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
            takePictureLauncher.launch(cameraIntent);
        } else {
            Toast.makeText(this,
                    "No camera app available on this device.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private String saveBitmapToInternalStorage(Bitmap bitmap) {
        File photoFile = new File(getFilesDir(), "profile_photo.jpg");
        try (FileOutputStream fos = new FileOutputStream(photoFile)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.flush();
            return photoFile.getAbsolutePath();
        } catch (IOException e) {
            Toast.makeText(this,
                    "Failed to save profile photo.",
                    Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void loadProfile() {
        etName.setText(preferences.getString(KEY_NAME, ""));
        etCourse.setText(preferences.getString(KEY_COURSE, ""));
        etSemester.setText(preferences.getString(KEY_SEMESTER, ""));
        etBio.setText(preferences.getString(KEY_BIO, ""));
        etInterests.setText(preferences.getString(KEY_INTERESTS, ""));

        currentPhotoPath = preferences.getString(KEY_PHOTO_PATH, "");
        if (!currentPhotoPath.isEmpty()) {
            File file = new File(currentPhotoPath);
            if (file.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                ivProfilePhoto.setImageBitmap(bitmap);
            }
        }
    }

    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String course = etCourse.getText().toString().trim();
        String semester = etSemester.getText().toString().trim();
        String bio = etBio.getText().toString().trim();
        String interests = etInterests.getText().toString().trim();

        if (name.isEmpty() || course.isEmpty() || semester.isEmpty()) {
            Toast.makeText(this,
                    "Please fill in your name, course and semester.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        preferences.edit()
                .putString(KEY_NAME, name)
                .putString(KEY_COURSE, course)
                .putString(KEY_SEMESTER, semester)
                .putString(KEY_BIO, bio)
                .putString(KEY_INTERESTS, interests)
                .putString(KEY_PHOTO_PATH, currentPhotoPath)
                .apply();

        Toast.makeText(this,
                "Profile saved successfully!",
                Toast.LENGTH_SHORT).show();
    }
}