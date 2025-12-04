package com.example.mhike;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.os.Bundle;
import android.widget.*;
import java.util.Calendar;

public class AddHikeActivity extends AppCompatActivity {

    EditText etName, etLocation, etDate, etLength, etDescription, etWeather, etTerrain;
    Switch switchParking;
    Spinner spinnerDifficulty;
    Button btnSave, btnCancel;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_hike);

        db = new DatabaseHelper(this);

        // Required fields
        etName = findViewById(R.id.etName);
        etLocation = findViewById(R.id.etLocation);
        etDate = findViewById(R.id.etDate);
        etLength = findViewById(R.id.etLength);
        switchParking = findViewById(R.id.switchParking);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);

        // Optional fields
        etDescription = findViewById(R.id.etDescription);
        etWeather = findViewById(R.id.etWeather);
        etTerrain = findViewById(R.id.etTerrain);

        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // Spinner setup
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.difficulty_levels, android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(adapter);

        // Date picker
        etDate.setOnClickListener(v -> showDatePicker());

        btnSave.setOnClickListener(v -> saveHike());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        new DatePickerDialog(this, (view, y, m, d) -> {
            etDate.setText(String.format("%02d/%02d/%04d", d, m + 1, y));
        }, year, month, day).show();
    }

    private void saveHike() {
        String name = etName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String lengthStr = etLength.getText().toString().trim();
        String difficulty = spinnerDifficulty.getSelectedItem().toString();

        // Validate required fields
        if (name.isEmpty() || location.isEmpty() || date.isEmpty() || lengthStr.isEmpty()) {
            Toast.makeText(this, "Please fill in all required fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Double.parseDouble(lengthStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Length must be a number!", Toast.LENGTH_SHORT).show();
            return;
        }

        String summary = "Name: " + name +
                "\nLocation: " + location +
                "\nDate: " + date +
                "\nParking: " + (switchParking.isChecked() ? "Yes" : "No") +
                "\nLength: " + lengthStr +
                "\nDifficulty: " + difficulty +
                "\nDescription: " + etDescription.getText().toString() +
                "\nWeather: " + etWeather.getText().toString() +
                "\nTerrain: " + etTerrain.getText().toString();

        // Confirm before saving
        new AlertDialog.Builder(this)
                .setTitle("Confirm Hike Details")
                .setMessage(summary)
                .setPositiveButton("Save", (dialog, which) -> {
                    ContentValues values = new ContentValues();
                    values.put("name", name);
                    values.put("location", location);
                    values.put("date", date);
                    values.put("length", lengthStr);
                    values.put("difficulty", difficulty);
                    values.put("parking", switchParking.isChecked() ? "Yes" : "No");
                    values.put("description", etDescription.getText().toString());
                    values.put("weather", etWeather.getText().toString());
                    values.put("terrain", etTerrain.getText().toString());

                    db.addHike(values);
                    Toast.makeText(this, "Hike added successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
