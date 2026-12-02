package com.mobappdev.ruangku;

import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

public class MyBookingsActivity extends AppCompatActivity {

    private Button btnTabUpcoming, btnTabHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_bookings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnTabUpcoming = findViewById(R.id.btnTabUpcoming);
        btnTabHistory = findViewById(R.id.btnTabHistory);

        setActiveTab(true);

        btnTabUpcoming.setOnClickListener(v -> {
            switchFragment(UpcomingBookingsFragment.class);
            setActiveTab(true);
        });

        btnTabHistory.setOnClickListener(v -> {
            switchFragment(HistoryBookingsFragment.class);
            setActiveTab(false);
        });
    }

    private void switchFragment(Class<? extends Fragment> fragmentClass) {
        FragmentManager fm = getSupportFragmentManager();
        fm.beginTransaction()
                .replace(R.id.fragmentContainerBookings, fragmentClass, null)
                .setReorderingAllowed(true)
                .commit();
    }

    private void setActiveTab(boolean isUpcomingActive) {
        btnTabUpcoming.setAlpha(isUpcomingActive ? 1.0f : 0.55f);
        btnTabHistory.setAlpha(isUpcomingActive ? 0.55f : 1.0f);
    }
}