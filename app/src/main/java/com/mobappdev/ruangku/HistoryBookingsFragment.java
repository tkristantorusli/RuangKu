package com.mobappdev.ruangku;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HistoryBookingsFragment extends Fragment {

    private RecyclerView rvBookings;
    private TextView tvEmpty;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private List<BookingModel> historyList;
    private BookingAdapter adapter;
    private ListenerRegistration listenerRegistration;

    public HistoryBookingsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_booking_list, container, false);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        rvBookings = view.findViewById(R.id.rvFragmentBookings);
        tvEmpty = view.findViewById(R.id.tvFragmentEmpty);
        tvEmpty.setText("No cancelled or rejected bookings in history.");

        historyList = new ArrayList<>();
        adapter = new BookingAdapter(historyList, false, new BookingAdapter.OnBookingActionListener() {
            @Override
            public void onCancelClick(BookingModel booking) {}

            @Override
            public void onApproveClick(BookingModel booking) {}

            @Override
            public void onRejectClick(BookingModel booking) {}
        });

        rvBookings.setLayoutManager(new LinearLayoutManager(getContext()));
        rvBookings.setAdapter(adapter);

        listenToHistoryBookings();
        return view;
    }

    private void listenToHistoryBookings() {
        if (auth.getCurrentUser() == null) return;
        String uid = auth.getCurrentUser().getUid();

        listenerRegistration = db.collection("Bookings")
                .whereEqualTo("userId", uid)
                .addSnapshotListener((snapshots, error) -> {
                    if (!isAdded() || error != null || snapshots == null) return;

                    historyList.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        BookingModel b = doc.toObject(BookingModel.class);
                        String status = b.getStatus() != null ? b.getStatus() : "Pending";
                        if ("Rejected".equalsIgnoreCase(status) || "Cancelled".equalsIgnoreCase(status)) {
                            historyList.add(b);
                        }
                    }
                    Collections.sort(historyList, (a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
                    adapter.notifyDataSetChanged();
                    tvEmpty.setVisibility(historyList.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (listenerRegistration != null) {
            listenerRegistration.remove();
        }
    }
}