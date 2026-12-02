package com.mobappdev.ruangku;

public class RoomModel {
    private String roomId;
    private String roomName;
    private String floor;
    private int capacity;
    private boolean hasProjector;
    private boolean hasWhiteboard;
    private boolean active;

    // Required empty constructor for Firestore
    public RoomModel() {}

    public RoomModel(String roomId, String roomName, String floor, int capacity,
                     boolean hasProjector, boolean hasWhiteboard, boolean active) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.floor = floor;
        this.capacity = capacity;
        this.hasProjector = hasProjector;
        this.hasWhiteboard = hasWhiteboard;
        this.active = active;
    }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getFloor() { return floor; }
    public void setFloor(String floor) { this.floor = floor; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public boolean isHasProjector() { return hasProjector; }
    public void setHasProjector(boolean hasProjector) { this.hasProjector = hasProjector; }

    public boolean isHasWhiteboard() { return hasWhiteboard; }
    public void setHasWhiteboard(boolean hasWhiteboard) { this.hasWhiteboard = hasWhiteboard; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}