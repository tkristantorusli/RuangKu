package com.mobappdev.ruangku;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.Calendar;
import java.util.Locale;

public class BookingActivity extends AppCompatActivity {

    private TextView tvSelectedRoom, tvSelectedDate;
    private Button btnPickDate, btnSubmitBooking;
    private Spinner spinnerTimeSlot;
    private RadioGroup rgSessionType;
    private RadioButton rbGroupStudy, rbIndividual;
    private EditText etPeopleCount, etPurpose;
    private CheckBox cbNeedProjector, cbNeedWhiteboard, cbNeedPower;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private String roomId;
    private String roomName;
    private int roomCapacity;
    private String selectedDate;
    private String currentUserName = "Student";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_booking);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Receive room details from Intent extras
        roomId = getIntent().getStringExtra("roomId");
        roomName = getIntent().getStringExtra("roomName");
        roomCapacity = getIntent().getIntExtra("roomCapacity", 10);

        tvSelectedRoom = findViewById(R.id.tvSelectedRoom);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnSubmitBooking = findViewById(R.id.btnSubmitBooking);
        spinnerTimeSlot = findViewById(R.id.spinnerTimeSlot);
        rgSessionType = findViewById(R.id.rgSessionType);
        rbGroupStudy = findViewById(R.id.rbGroupStudy);
        rbIndividual = findViewById(R.id.rbIndividual);
        etPeopleCount = findViewById(R.id.etPeopleCount);
        etPurpose = findViewById(R.id.etPurpose);
        cbNeedProjector = findViewById(R.id.cbNeedProjector);
        cbNeedWhiteboard = findViewById(R.id.cbNeedWhiteboard);
        cbNeedPower = findViewById(R.id.cbNeedPower);

        tvSelectedRoom.setText("Room: " + roomName + " (Max Capacity: " + roomCapacity + ")");

        // Default date to today (yyyy-MM-dd)
        Calendar today = Calendar.getInstance();
        selectedDate = formatDate(
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH)
        );
        tvSelectedDate.setText(selectedDate);

        // Setup Time Slot Spinner
        String[] timeSlots = {
                "08:00 - 10:00",
                "10:00 - 12:00",
                "13:00 - 15:00",
                "15:00 - 17:00"
        };
        ArrayAdapter<String> slotAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, timeSlots);
        slotAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTimeSlot.setAdapter(slotAdapter);

        // Load current user's display name from Firestore
        if (auth.getCurrentUser() != null) {
            db.collection("Users").document(auth.getCurrentUser().getUid()).get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists() && doc.getString("name") != null) {
                            currentUserName = doc.getString("name");
                        }
                    });
        }

        btnPickDate.setOnClickListener(v -> openDatePicker());
        btnSubmitBooking.setOnClickListener(v -> validateAndCheckAvailability());
    }

    private void openDatePicker() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate = formatDate(year, month, dayOfMonth);
                    tvSelectedDate.setText(selectedDate);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        // Prevent selecting past dates
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private String formatDate(int year, int monthZeroBased, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, day);
    }

    private void validateAndCheckAvailability() {
        String peopleStr = etPeopleCount.getText().toString().trim();
        String purpose = etPurpose.getText().toString().trim();
        String timeSlot = spinnerTimeSlot.getSelectedItem().toString();
        String sessionType = rbIndividual.isChecked() ? "Individual" : "Group Study";

        if (TextUtils.isEmpty(peopleStr)) {
            etPeopleCount.setError("Enter number of people");
            return;
        }

        int peopleCount;
        try {
            peopleCount = Integer.parseInt(peopleStr);
        } catch (NumberFormatException e) {
            etPeopleCount.setError("Enter a valid number");
            return;
        }

        if (peopleCount < 1 || peopleCount > roomCapacity) {
            etPeopleCount.setError("Must be between 1 and " + roomCapacity);
            return;
        }

        if ("Individual".equals(sessionType) && peopleCount > 1) {
            etPeopleCount.setError("Individual session is limited to 1 person");
            return;
        }

        if (TextUtils.isEmpty(purpose)) {
            etPurpose.setError("Study purpose is required");
            return;
        }

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSubmitBooking.setEnabled(false);

        // Double-booking check: block if same room, date, and timeSlot has Pending or Approved status
        db.collection("Bookings")
                .whereEqualTo("roomId", roomId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        boolean slotTaken = false;
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            BookingModel existing = doc.toObject(BookingModel.class);
                            boolean sameDate = selectedDate.equals(existing.getDate());
                            boolean sameSlot = timeSlot.equals(existing.getTimeSlot());
                            boolean isBlocking = "Pending".equalsIgnoreCase(existing.getStatus())
                                    || "Approved".equalsIgnoreCase(existing.getStatus());

                            if (sameDate && sameSlot && isBlocking) {
                                slotTaken = true;
                                break;
                            }
                        }

                        if (slotTaken) {
                            btnSubmitBooking.setEnabled(true);
                            Toast.makeText(this,
                                    roomName + " is already booked for " + timeSlot + " on " + selectedDate,
                                    Toast.LENGTH_LONG).show();
                        } else {
                            saveBooking(timeSlot, purpose, sessionType, peopleCount);
                        }
                    } else {
                        btnSubmitBooking.setEnabled(true);
                        String err = task.getException() != null ? task.getException().getMessage() : "Check failed";
                        Toast.makeText(this, "Error: " + err, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveBooking(String timeSlot, String purpose, String sessionType, int peopleCount) {
        String uid = auth.getCurrentUser().getUid();
        DocumentReference docRef = db.collection("Bookings").document();
        String bookingId = docRef.getId();

        BookingModel booking = new BookingModel(
                bookingId,
                uid,
                currentUserName,
                roomId,
                roomName,
                selectedDate,
                timeSlot,
                purpose,
                sessionType,
                peopleCount,
                cbNeedProjector.isChecked(),
                cbNeedWhiteboard.isChecked(),
                cbNeedPower.isChecked(),
                "Pending",
                System.currentTimeMillis()
        );

        docRef.set(booking)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Booking submitted! Status: Pending", Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSubmitBooking.setEnabled(true);
                    Toast.makeText(this, "Booking failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}