package com.mobappdev.ruangku;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SettingsActivity extends AppCompatActivity {

    private TextView tvSettingsName, tvSettingsRole, tvSettingsEmail;
    private Switch switchDarkMode;
    private CheckBox cbRememberEmail;
    private Button btnSaveSettings, btnResetSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvSettingsName = findViewById(R.id.tvSettingsName);
        tvSettingsRole = findViewById(R.id.tvSettingsRole);
        tvSettingsEmail = findViewById(R.id.tvSettingsEmail);
        switchDarkMode = findViewById(R.id.switchDarkMode);
        cbRememberEmail = findViewById(R.id.cbRememberEmail);
        btnSaveSettings = findViewById(R.id.btnSaveSettings);
        btnResetSettings = findViewById(R.id.btnResetSettings);

        loadCurrentSettings();

        btnSaveSettings.setOnClickListener(v -> {
            boolean dark = switchDarkMode.isChecked();
            boolean remember = cbRememberEmail.isChecked();

            PreferencesHelper.setDarkMode(this, dark);
            PreferencesHelper.setRememberEmail(this, remember);

            AppCompatDelegate.setDefaultNightMode(
                    dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );

            Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnResetSettings.setOnClickListener(v -> {
            String currentName = PreferencesHelper.getUserName(this);
            String currentRole = PreferencesHelper.getUserRole(this);
            String currentEmail = PreferencesHelper.getUserEmail(this);

            PreferencesHelper.resetAllPreferences(this);
            PreferencesHelper.saveUserSession(this, currentName, currentRole, currentEmail);

            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            Toast.makeText(this, "Preferences reset to default", Toast.LENGTH_SHORT).show();
            recreate();
        });
    }

    private void loadCurrentSettings() {
        tvSettingsName.setText("Name: " + PreferencesHelper.getUserName(this));
        tvSettingsRole.setText("Role: " + PreferencesHelper.getUserRole(this));
        String email = PreferencesHelper.getUserEmail(this);
        tvSettingsEmail.setText("Email: " + (email.isEmpty() ? "-" : email));

        switchDarkMode.setChecked(PreferencesHelper.isDarkMode(this));
        cbRememberEmail.setChecked(PreferencesHelper.isRememberEmail(this));
    }
}