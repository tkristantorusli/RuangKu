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

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.ViewHolder> {

    public interface OnRoomActionListener {
        void onBookClick(RoomModel room);
        void onEditClick(RoomModel room);
        void onDeleteClick(RoomModel room);
    }

    private final List<RoomModel> rooms;
    private final boolean isLibrarian;
    private final OnRoomActionListener listener;

    public RoomAdapter(List<RoomModel> rooms, boolean isLibrarian, OnRoomActionListener listener) {
        this.rooms = rooms;
        this.isLibrarian = isLibrarian;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_room, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RoomModel room = rooms.get(position);

        holder.tvRoomName.setText(room.getRoomName());
        holder.tvRoomDetails.setText(room.getFloor() + " • Capacity: " + room.getCapacity() + " people");

        List<String> facilities = new ArrayList<>();
        if (room.isHasProjector()) facilities.add("Projector");
        if (room.isHasWhiteboard()) facilities.add("Whiteboard");
        holder.tvRoomFacilities.setText("Facilities: " +
                (facilities.isEmpty() ? "Standard Desk & Power" : String.join(", ", facilities)));

        if (room.isActive()) {
            holder.tvRoomStatus.setText("Active");
            holder.tvRoomStatus.setTextColor(Color.parseColor("#16A34A"));
        } else {
            holder.tvRoomStatus.setText("Inactive");
            holder.tvRoomStatus.setTextColor(Color.parseColor("#DC2626"));
        }

        if (isLibrarian) {
            holder.btnBookRoom.setVisibility(View.GONE);
            holder.layoutAdminActions.setVisibility(View.VISIBLE);
            holder.btnEditRoom.setOnClickListener(v -> listener.onEditClick(room));
            holder.btnDeleteRoom.setOnClickListener(v -> listener.onDeleteClick(room));
        } else {
            holder.layoutAdminActions.setVisibility(View.GONE);
            holder.btnBookRoom.setVisibility(View.VISIBLE);
            holder.btnBookRoom.setOnClickListener(v -> listener.onBookClick(room));
        }
    }

    @Override
    public int getItemCount() {
        return rooms.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoomName, tvRoomStatus, tvRoomDetails, tvRoomFacilities;
        Button btnBookRoom, btnEditRoom, btnDeleteRoom;
        LinearLayout layoutAdminActions;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomName = itemView.findViewById(R.id.tvRoomName);
            tvRoomStatus = itemView.findViewById(R.id.tvRoomStatus);
            tvRoomDetails = itemView.findViewById(R.id.tvRoomDetails);
            tvRoomFacilities = itemView.findViewById(R.id.tvRoomFacilities);
            btnBookRoom = itemView.findViewById(R.id.btnBookRoom);
            btnEditRoom = itemView.findViewById(R.id.btnEditRoom);
            btnDeleteRoom = itemView.findViewById(R.id.btnDeleteRoom);
            layoutAdminActions = itemView.findViewById(R.id.layoutAdminActions);
        }
    }
}