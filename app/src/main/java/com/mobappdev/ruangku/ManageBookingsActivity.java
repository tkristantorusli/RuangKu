package com.mobappdev.ruangku;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ManageBookingsActivity extends AppCompatActivity {

    private RecyclerView rvManageBookings;
    private TextView tvManageBookingsEmpty;

    private FirebaseFirestore db;
    private List<BookingModel> allBookings;
    private BookingAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_manage_bookings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        rvManageBookings = findViewById(R.id.rvManageBookings);
        tvManageBookingsEmpty = findViewById(R.id.tvManageBookingsEmpty);

        allBookings = new ArrayList<>();
        adapter = new BookingAdapter(allBookings, true, new BookingAdapter.OnBookingActionListener() {
            @Override
            public void onCancelClick(BookingModel booking) {}

            @Override
            public void onApproveClick(BookingModel booking) {
                updateBookingStatus(booking, "Approved");
            }

            @Override
            public void onRejectClick(BookingModel booking) {
                updateBookingStatus(booking, "Rejected");
            }
        });

        rvManageBookings.setLayoutManager(new LinearLayoutManager(this));
        rvManageBookings.setAdapter(adapter);

        listenToAllBookings();
    }

    private void listenToAllBookings() {
        db.collection("Bookings")
                .addSnapshotListener(this, (snapshots, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error loading requests: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (snapshots != null) {
                        allBookings.clear();
                        for (QueryDocumentSnapshot doc : snapshots) {
                            allBookings.add(doc.toObject(BookingModel.class));
                        }
                        // Sort Pending requests first, then newest first
                        Collections.sort(allBookings, (a, b) -> {
                            boolean aPending = "Pending".equalsIgnoreCase(a.getStatus());
                            boolean bPending = "Pending".equalsIgnoreCase(b.getStatus());
                            if (aPending != bPending) return aPending ? -1 : 1;
                            return Long.compare(b.getCreatedAt(), a.getCreatedAt());
                        });
                        adapter.notifyDataSetChanged();
                        tvManageBookingsEmpty.setVisibility(allBookings.isEmpty() ? View.VISIBLE : View.GONE);
                    }
                });
    }

    private void updateBookingStatus(BookingModel booking, String newStatus) {
        db.collection("Bookings").document(booking.getBookingId())
                .update("status", newStatus)
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(this, "Booking " + newStatus, Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}