package com.mobappdev.ruangku;

import android.os.Bundle;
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
import java.util.List;
import android.content.Intent;

public class RoomListActivity extends AppCompatActivity {

    private RecyclerView rvStudentRooms;
    private FirebaseFirestore db;
    private List<RoomModel> activeRooms;
    private RoomAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_room_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        rvStudentRooms = findViewById(R.id.rvStudentRooms);

        activeRooms = new ArrayList<>();
        adapter = new RoomAdapter(activeRooms, false, new RoomAdapter.OnRoomActionListener() {
            @Override
            public void onBookClick(RoomModel room) {
                Intent intent = new Intent(RoomListActivity.this, BookingActivity.class);
                intent.putExtra("roomId", room.getRoomId());
                intent.putExtra("roomName", room.getRoomName());
                intent.putExtra("roomCapacity", room.getCapacity());
                startActivity(intent);
            }

            @Override
            public void onEditClick(RoomModel room) {}

            @Override
            public void onDeleteClick(RoomModel room) {}
        });

        rvStudentRooms.setLayoutManager(new LinearLayoutManager(this));
        rvStudentRooms.setAdapter(adapter);

        loadActiveRooms();
    }

    private void loadActiveRooms() {
        db.collection("Rooms").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                activeRooms.clear();
                for (QueryDocumentSnapshot doc : task.getResult()) {
                    RoomModel room = doc.toObject(RoomModel.class);
                    if (room.isActive()) {
                        activeRooms.add(room);
                    }
                }
                adapter.notifyDataSetChanged();
                if (activeRooms.isEmpty()) {
                    Toast.makeText(this, "No active rooms available yet", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Failed to load rooms", Toast.LENGTH_SHORT).show();
            }
        });
    }
}