package com.mobappdev.ruangku;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ManageRoomsActivity extends AppCompatActivity {

    private TextView tvFormTitle;
    private EditText etRoomName, etFloor, etCapacity;
    private CheckBox cbProjector, cbWhiteboard, cbActive;
    private Button btnSaveRoom, btnCancelEdit;
    private RecyclerView rvManageRooms;

    private FirebaseFirestore db;
    private List<RoomModel> roomList;
    private RoomAdapter adapter;
    private String editingRoomId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_manage_rooms);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        tvFormTitle = findViewById(R.id.tvFormTitle);
        etRoomName = findViewById(R.id.etRoomName);
        etFloor = findViewById(R.id.etFloor);
        etCapacity = findViewById(R.id.etCapacity);
        cbProjector = findViewById(R.id.cbProjector);
        cbWhiteboard = findViewById(R.id.cbWhiteboard);
        cbActive = findViewById(R.id.cbActive);
        btnSaveRoom = findViewById(R.id.btnSaveRoom);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);
        rvManageRooms = findViewById(R.id.rvManageRooms);

        roomList = new ArrayList<>();
        adapter = new RoomAdapter(roomList, true, new RoomAdapter.OnRoomActionListener() {
            @Override
            public void onBookClick(RoomModel room) {}

            @Override
            public void onEditClick(RoomModel room) {
                startEditing(room);
            }

            @Override
            public void onDeleteClick(RoomModel room) {
                deleteRoom(room);
            }
        });

        rvManageRooms.setLayoutManager(new LinearLayoutManager(this));
        rvManageRooms.setAdapter(adapter);

        btnSaveRoom.setOnClickListener(v -> saveRoom());
        btnCancelEdit.setOnClickListener(v -> resetForm());

        loadRooms();
    }

    private void loadRooms() {
        db.collection("Rooms").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                roomList.clear();
                for (QueryDocumentSnapshot doc : task.getResult()) {
                    RoomModel room = doc.toObject(RoomModel.class);
                    roomList.add(room);
                }
                adapter.notifyDataSetChanged();
            } else {
                Toast.makeText(this, "Failed to load rooms", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveRoom() {
        String name = etRoomName.getText().toString().trim();
        String floor = etFloor.getText().toString().trim();
        String capStr = etCapacity.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etRoomName.setError("Room name required");
            return;
        }
        if (TextUtils.isEmpty(floor)) {
            etFloor.setError("Floor required");
            return;
        }
        if (TextUtils.isEmpty(capStr)) {
            etCapacity.setError("Capacity required");
            return;
        }

        int capacity = Integer.parseInt(capStr);
        if (capacity <= 0) {
            etCapacity.setError("Capacity must be at least 1");
            return;
        }

        boolean projector = cbProjector.isChecked();
        boolean whiteboard = cbWhiteboard.isChecked();
        boolean active = cbActive.isChecked();

        DocumentReference docRef = (editingRoomId == null)
                ? db.collection("Rooms").document()
                : db.collection("Rooms").document(editingRoomId);

        String roomId = docRef.getId();
        RoomModel room = new RoomModel(roomId, name, floor, capacity, projector, whiteboard, active);

        docRef.set(room)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this,
                            editingRoomId == null ? "Room added!" : "Room updated!",
                            Toast.LENGTH_SHORT).show();
                    resetForm();
                    loadRooms();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void startEditing(RoomModel room) {
        editingRoomId = room.getRoomId();
        tvFormTitle.setText("Edit Study Room");
        btnSaveRoom.setText("Update Room");
        btnCancelEdit.setVisibility(View.VISIBLE);

        etRoomName.setText(room.getRoomName());
        etFloor.setText(room.getFloor());
        etCapacity.setText(String.valueOf(room.getCapacity()));
        cbProjector.setChecked(room.isHasProjector());
        cbWhiteboard.setChecked(room.isHasWhiteboard());
        cbActive.setChecked(room.isActive());
    }

    private void resetForm() {
        editingRoomId = null;
        tvFormTitle.setText("Add Study Room");
        btnSaveRoom.setText("Add Room");
        btnCancelEdit.setVisibility(View.GONE);

        etRoomName.setText("");
        etFloor.setText("");
        etCapacity.setText("");
        cbProjector.setChecked(false);
        cbWhiteboard.setChecked(false);
        cbActive.setChecked(true);
    }

    private void deleteRoom(RoomModel room) {
        db.collection("Rooms").document(room.getRoomId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Room deleted", Toast.LENGTH_SHORT).show();
                    loadRooms();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}