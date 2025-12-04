package com.example.mhike;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddObservationActivity extends AppCompatActivity {

    EditText etObservation, etObsTime, etComments;
    Button btnSave, btnCancel;
    DatabaseHelper db;
    int hikeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_observation);

        db = new DatabaseHelper(this);
        hikeId = getIntent().getIntExtra("hike_id", -1);

        if (hikeId == -1) {
            Toast.makeText(this, "Invalid Hike ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etObservation = findViewById(R.id.etObservation);
        etObsTime = findViewById(R.id.etObsTime);
        etComments = findViewById(R.id.etComments);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // Set default time to current datetime
        String currentDateTime = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        etObsTime.setText(currentDateTime);
        etObsTime.setFocusable(false);
        etObsTime.setClickable(true);

        // DateTime picker
        etObsTime.setOnClickListener(v -> pickDateTime());

        btnSave.setOnClickListener(v -> saveObservation());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void pickDateTime() {
        final Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            c.set(Calendar.YEAR, year);
            c.set(Calendar.MONTH, month);
            c.set(Calendar.DAY_OF_MONTH, dayOfMonth);

            new TimePickerDialog(this, (view1, hourOfDay, minute) -> {
                c.set(Calendar.HOUR_OF_DAY, hourOfDay);
                c.set(Calendar.MINUTE, minute);
                String formatted = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(c.getTime());
                etObsTime.setText(formatted);
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();

        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveObservation() {
        String obs = etObservation.getText().toString().trim();
        String time = etObsTime.getText().toString().trim();
        String comments = etComments.getText().toString().trim();

        if (obs.isEmpty() || time.isEmpty()) {
            Toast.makeText(this, "Observation and Time are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        String summary = "Observation: " + obs +
                "\nTime: " + time +
                "\nComments: " + comments;

        new AlertDialog.Builder(this)
                .setTitle("Confirm Observation")
                .setMessage(summary)
                .setPositiveButton("Save", (dialog, which) -> {
                    ContentValues values = new ContentValues();
                    values.put("hike_id", hikeId);
                    values.put("observation", obs);
                    values.put("time", time);
                    values.put("comment", comments);

                    db.addObservation(values);
                    Toast.makeText(this, "Observation saved!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
