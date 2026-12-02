package com.mobappdev.ruangku;

public class BookingModel {
    private String bookingId;
    private String userId;
    private String userName;
    private String roomId;
    private String roomName;
    private String date;        // yyyy-MM-dd
    private String timeSlot;
    private String purpose;
    private String sessionType; // "Group Study" or "Individual"
    private int peopleCount;
    private boolean needProjector;
    private boolean needWhiteboard;
    private boolean needPower;
    private String status;      // "Pending", "Approved", "Rejected", "Cancelled"
    private long createdAt;

    // Required empty constructor for Firestore
    public BookingModel() {}

    public BookingModel(String bookingId, String userId, String userName, String roomId,
                        String roomName, String date, String timeSlot, String purpose,
                        String sessionType, int peopleCount, boolean needProjector,
                        boolean needWhiteboard, boolean needPower, String status, long createdAt) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.userName = userName;
        this.roomId = roomId;
        this.roomName = roomName;
        this.date = date;
        this.timeSlot = timeSlot;
        this.purpose = purpose;
        this.sessionType = sessionType;
        this.peopleCount = peopleCount;
        this.needProjector = needProjector;
        this.needWhiteboard = needWhiteboard;
        this.needPower = needPower;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public String getSessionType() { return sessionType; }
    public void setSessionType(String sessionType) { this.sessionType = sessionType; }

    public int getPeopleCount() { return peopleCount; }
    public void setPeopleCount(int peopleCount) { this.peopleCount = peopleCount; }

    public boolean isNeedProjector() { return needProjector; }
    public void setNeedProjector(boolean needProjector) { this.needProjector = needProjector; }

    public boolean isNeedWhiteboard() { return needWhiteboard; }
    public void setNeedWhiteboard(boolean needWhiteboard) { this.needWhiteboard = needWhiteboard; }

    public boolean isNeedPower() { return needPower; }
    public void setNeedPower(boolean needPower) { this.needPower = needPower; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}