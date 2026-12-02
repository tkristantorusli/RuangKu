package com.mobappdev.ruangku;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.ViewHolder> {

    public interface OnBookingActionListener {
        void onCancelClick(BookingModel booking);
        void onApproveClick(BookingModel booking);
        void onRejectClick(BookingModel booking);
    }

    private final List<BookingModel> bookings;
    private final boolean isLibrarian;
    private final OnBookingActionListener listener;

    public BookingAdapter(List<BookingModel> bookings, boolean isLibrarian, OnBookingActionListener listener) {
        this.bookings = bookings;
        this.isLibrarian = isLibrarian;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BookingModel booking = bookings.get(position);
        String status = booking.getStatus() != null ? booking.getStatus() : "Pending";

        holder.tvBookingRoomName.setText(booking.getRoomName());
        holder.tvBookingStatus.setText(status);
        holder.tvBookingUser.setText("Booked by: " + booking.getUserName());
        holder.tvBookingDateTime.setText(booking.getDate() + " • " + booking.getTimeSlot());
        holder.tvBookingDetails.setText(booking.getSessionType() + " (" + booking.getPeopleCount()
                + " people) • " + booking.getPurpose());

        List<String> reqs = new ArrayList<>();
        if (booking.isNeedProjector()) reqs.add("Projector");
        if (booking.isNeedWhiteboard()) reqs.add("Whiteboard");
        if (booking.isNeedPower()) reqs.add("Power Outlet");
        holder.tvBookingFacilities.setText("Facilities: " +
                (reqs.isEmpty() ? "None requested" : String.join(", ", reqs)));

        // Color-coded status
        if ("Approved".equalsIgnoreCase(status)) {
            holder.tvBookingStatus.setTextColor(Color.parseColor("#16A34A"));
        } else if ("Rejected".equalsIgnoreCase(status)) {
            holder.tvBookingStatus.setTextColor(Color.parseColor("#DC2626"));
        } else if ("Cancelled".equalsIgnoreCase(status)) {
            holder.tvBookingStatus.setTextColor(Color.parseColor("#6B7280"));
        } else {
            holder.tvBookingStatus.setTextColor(Color.parseColor("#F59E0B"));
        }

        // Only allow actions while status is Pending
        boolean isPending = "Pending".equalsIgnoreCase(status);
        if (isLibrarian) {
            holder.tvBookingUser.setVisibility(View.VISIBLE);
            holder.btnCancelBooking.setVisibility(View.GONE);
            holder.layoutBookingAdminActions.setVisibility(isPending ? View.VISIBLE : View.GONE);

            holder.btnApproveBooking.setOnClickListener(v -> listener.onApproveClick(booking));
            holder.btnRejectBooking.setOnClickListener(v -> listener.onRejectClick(booking));
        } else {
            holder.tvBookingUser.setVisibility(View.GONE);
            holder.layoutBookingAdminActions.setVisibility(View.GONE);
            holder.btnCancelBooking.setVisibility(isPending ? View.VISIBLE : View.GONE);

            holder.btnCancelBooking.setOnClickListener(v -> listener.onCancelClick(booking));
        }
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookingRoomName, tvBookingStatus, tvBookingUser,
                tvBookingDateTime, tvBookingDetails, tvBookingFacilities;
        Button btnCancelBooking, btnApproveBooking, btnRejectBooking;
        LinearLayout layoutBookingAdminActions;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookingRoomName = itemView.findViewById(R.id.tvBookingRoomName);
            tvBookingStatus = itemView.findViewById(R.id.tvBookingStatus);
            tvBookingUser = itemView.findViewById(R.id.tvBookingUser);
            tvBookingDateTime = itemView.findViewById(R.id.tvBookingDateTime);
            tvBookingDetails = itemView.findViewById(R.id.tvBookingDetails);
            tvBookingFacilities = itemView.findViewById(R.id.tvBookingFacilities);
            btnCancelBooking = itemView.findViewById(R.id.btnCancelBooking);
            layoutBookingAdminActions = itemView.findViewById(R.id.layoutBookingAdminActions);
            btnApproveBooking = itemView.findViewById(R.id.btnApproveBooking);
            btnRejectBooking = itemView.findViewById(R.id.btnRejectBooking);
        }
    }
}