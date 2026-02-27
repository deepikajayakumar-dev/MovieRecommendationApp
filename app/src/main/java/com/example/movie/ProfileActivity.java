package com.example.movie;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {

    ImageView imgProfile;
    TextView tvName, tvEmail;
    Switch switchTheme;
    Button btnSignOut;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        imgProfile = findViewById(R.id.imgProfile);
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        switchTheme = findViewById(R.id.switchTheme);
        btnSignOut = findViewById(R.id.btnSignOut);

        auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        if (user != null) {
            tvName.setText(user.getDisplayName() != null ? user.getDisplayName() : "User");
            tvEmail.setText(user.getEmail() != null ? user.getEmail() : "No Email");
            if (user.getPhotoUrl() != null)
                Glide.with(this).load(user.getPhotoUrl()).into(imgProfile);
            else
                imgProfile.setImageResource(R.drawable.ic_placeholder);
        }

        // Load theme preference
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean dark = prefs.getBoolean("dark_mode", false);
        switchTheme.setChecked(dark);


        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("dark_mode", isChecked).apply();
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );

            recreate();
        });


        btnSignOut.setOnClickListener(v -> {
            auth.signOut();
            Toast.makeText(this, "Signed out", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
