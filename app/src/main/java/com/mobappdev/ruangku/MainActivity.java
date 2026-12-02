package com.mobappdev.ruangku;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;import androidx.appcompat.app.AppCompatDelegate;

public class MainActivity extends AppCompatActivity {

    private TextView tvWelcome, tvRoleBadge;
    private Button btnBrowseRooms, btnMyBookings, btnManageBookings, btnManageRooms, btnLogout, btnSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(
                PreferencesHelper.isDarkMode(this)
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
        super.onCreate(savedInstanceState);
        // ... rest of your existing onCreate code ...
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvWelcome = findViewById(R.id.tvWelcome);
        tvRoleBadge = findViewById(R.id.tvRoleBadge);
        btnBrowseRooms = findViewById(R.id.btnBrowseRooms);
        btnMyBookings = findViewById(R.id.btnMyBookings);
        btnManageBookings = findViewById(R.id.btnManageBookings);
        btnManageRooms = findViewById(R.id.btnManageRooms);
        btnLogout = findViewById(R.id.btnLogout);
        btnSettings = findViewById(R.id.btnSettings);

        String userName = getIntent().getStringExtra("userName");
        String userRole = getIntent().getStringExtra("userRole");

        if (userName == null) userName = PreferencesHelper.getUserName(this);
        if (userRole == null) userRole = PreferencesHelper.getUserRole(this);

        tvWelcome.setText("Welcome, " + userName);
        tvRoleBadge.setText("Role: " + userRole);

        if ("Librarian".equalsIgnoreCase(userRole)) {
            btnManageBookings.setVisibility(View.VISIBLE);
            btnManageRooms.setVisibility(View.VISIBLE);
        } else {
            btnBrowseRooms.setVisibility(View.VISIBLE);
            btnMyBookings.setVisibility(View.VISIBLE);
        }

        btnBrowseRooms.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, RoomListActivity.class)));

        btnMyBookings.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MyBookingsActivity.class)));

        btnManageBookings.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ManageBookingsActivity.class)));

        btnManageRooms.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ManageRoomsActivity.class)));

        btnSettings.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SettingsActivity.class)));

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            PreferencesHelper.clearSession(this);
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });
    }
}