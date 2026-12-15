package com.example.peerlink;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class AuthActivity extends AppCompatActivity {

    private static final int MODE_LOGIN = 0;
    private static final int MODE_SIGN_UP = 1;
    private static final int MODE_FORGOT = 2;

    private int currentMode = MODE_LOGIN;

    private LinearLayout layoutLogin, layoutSignUp, layoutForgot;
    private TextView tvTitle, tvToSignUp, tvToForgot, tvBackFromSignUp, tvBackFromForgot;

    private EditText etLoginEmail, etLoginPassword;
    private Button btnLogin;

    private EditText etRegName, etRegEmail, etRegPassword, etRegConfirmPassword;
    private Button btnSignUp;

    private EditText etForgotEmail, etNewPassword;
    private Button btnResetPassword;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        databaseHelper = new DatabaseHelper(this);

        initViews();
        setupSwitchers();
        setupActions();
        setupBackPress();
        switchMode(MODE_LOGIN);
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tvAuthTitle);

        layoutLogin = findViewById(R.id.layoutLogin);
        layoutSignUp = findViewById(R.id.layoutSignUp);
        layoutForgot = findViewById(R.id.layoutForgot);

        etLoginEmail = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);

        etRegName = findViewById(R.id.etRegName);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        etRegConfirmPassword = findViewById(R.id.etRegConfirmPassword);
        btnSignUp = findViewById(R.id.btnSignUp);

        etForgotEmail = findViewById(R.id.etForgotEmail);
        etNewPassword = findViewById(R.id.etNewPassword);
        btnResetPassword = findViewById(R.id.btnResetPassword);

        tvToSignUp = findViewById(R.id.tvToSignUp);
        tvToForgot = findViewById(R.id.tvToForgot);
        tvBackFromSignUp = findViewById(R.id.tvBackFromSignUp);
        tvBackFromForgot = findViewById(R.id.tvBackFromForgot);
    }

    private void setupSwitchers() {
        tvToSignUp.setOnClickListener(v -> switchMode(MODE_SIGN_UP));
        tvToForgot.setOnClickListener(v -> switchMode(MODE_FORGOT));
        tvBackFromSignUp.setOnClickListener(v -> switchMode(MODE_LOGIN));
        tvBackFromForgot.setOnClickListener(v -> switchMode(MODE_LOGIN));
    }

    private void switchMode(int mode) {
        currentMode = mode;
        layoutLogin.setVisibility(mode == MODE_LOGIN ? View.VISIBLE : View.GONE);
        layoutSignUp.setVisibility(mode == MODE_SIGN_UP ? View.VISIBLE : View.GONE);
        layoutForgot.setVisibility(mode == MODE_FORGOT ? View.VISIBLE : View.GONE);

        if (mode == MODE_LOGIN) {
            tvTitle.setText("Sign In");
        } else if (mode == MODE_SIGN_UP) {
            tvTitle.setText("Sign Up");
        } else {
            tvTitle.setText("Forgot Password");
        }
    }

    private void setupActions() {
        btnLogin.setOnClickListener(v -> {
            String email = etLoginEmail.getText().toString().trim();
            String password = etLoginPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(this, "Please fill in email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            // Replace with databaseHelper.checkUser(email, password) once the users table is ready
            Intent intent = new Intent(AuthActivity.this, HomeActivity.class);
            intent.putExtra("USER_EMAIL", email);
            startActivity(intent);
            finish();
        });

        btnSignUp.setOnClickListener(v -> {
            String name = etRegName.getText().toString().trim();
            String email = etRegEmail.getText().toString().trim();
            String password = etRegPassword.getText().toString().trim();
            String confirm = etRegConfirmPassword.getText().toString().trim();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(this, "Please complete all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirm)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            // Replace with databaseHelper.registerUser(name, email, password)
            etLoginEmail.setText(email);
            Toast.makeText(this, "Registered! Please sign in.", Toast.LENGTH_SHORT).show();
            switchMode(MODE_LOGIN);
        });

        btnResetPassword.setOnClickListener(v -> {
            String email = etForgotEmail.getText().toString().trim();
            String newPassword = etNewPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(newPassword)) {
                Toast.makeText(this, "Enter email and new password", Toast.LENGTH_SHORT).show();
                return;
            }

            // Replace with databaseHelper.updatePassword(email, newPassword)
            Toast.makeText(this, "Password updated! Please sign in.", Toast.LENGTH_SHORT).show();
            switchMode(MODE_LOGIN);
        });
    }

    private void setupBackPress() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (currentMode != MODE_LOGIN) {
                    switchMode(MODE_LOGIN);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }
}