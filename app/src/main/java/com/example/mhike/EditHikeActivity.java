package com.example.mhike;

import androidx.appcompat.app.AppCompatActivity;
import android.content.ContentValues;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;

public class EditHikeActivity extends AppCompatActivity {

    EditText etName, etLocation, etDate, etLength, etDescription, etWeather, etTerrain;
    Spinner spinnerDifficulty;
    Switch switchParking;
    Button btnUpdate, btnDelete;
    DatabaseHelper db;
    int hikeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_hike);

        db = new DatabaseHelper(this);

        // Lấy ID hike từ intent
        hikeId = getIntent().getIntExtra("id", -1);

        if(hikeId == -1){
            Toast.makeText(this, "Invalid Hike ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Khai báo các view
        etName = findViewById(R.id.etName);
        etLocation = findViewById(R.id.etLocation);
        etDate = findViewById(R.id.etDate);
        etLength = findViewById(R.id.etLength);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        etDescription = findViewById(R.id.etDescription);
        etWeather = findViewById(R.id.etWeather);
        etTerrain = findViewById(R.id.etTerrain);
        switchParking = findViewById(R.id.switchParking);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        // Chuẩn bị dữ liệu cho spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.difficulty_levels, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(adapter);

        // Load thông tin hike từ database
        loadHikeDetails();

        // Xử lý nút Update
        btnUpdate.setOnClickListener(v -> updateHike());

        // Xử lý nút Delete
        btnDelete.setOnClickListener(v -> {
            db.deleteHike(hikeId);
            Toast.makeText(this, "Hike deleted!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void loadHikeDetails() {
        Cursor c = db.getHikeById(hikeId);
        if (c.moveToFirst()) {
            etName.setText(c.getString(c.getColumnIndexOrThrow("name")));
            etLocation.setText(c.getString(c.getColumnIndexOrThrow("location")));
            etDate.setText(c.getString(c.getColumnIndexOrThrow("date")));
            etLength.setText(c.getString(c.getColumnIndexOrThrow("length")));
            etDescription.setText(c.getString(c.getColumnIndexOrThrow("description")));
            etWeather.setText(c.getString(c.getColumnIndexOrThrow("weather")));
            etTerrain.setText(c.getString(c.getColumnIndexOrThrow("terrain")));
            switchParking.setChecked("Yes".equalsIgnoreCase(c.getString(c.getColumnIndexOrThrow("parking"))));

            // Gán giá trị cho spinner difficulty
            String difficulty = c.getString(c.getColumnIndexOrThrow("difficulty"));
            if (difficulty != null) {
                ArrayAdapter adapter = (ArrayAdapter) spinnerDifficulty.getAdapter();
                int position = adapter.getPosition(difficulty);
                if (position >= 0) spinnerDifficulty.setSelection(position);
            }
        }
        c.close();
    }

    private void updateHike() {
        String name = etName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String date = etDate.getText().toString().trim();

        if (name.isEmpty() || location.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Name, Location & Date are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("location", location);
        values.put("date", date);
        values.put("length", etLength.getText().toString().trim());

        // Lấy giá trị từ spinner difficulty
        values.put("difficulty", spinnerDifficulty.getSelectedItem().toString());

        values.put("description", etDescription.getText().toString().trim());
        values.put("weather", etWeather.getText().toString().trim());
        values.put("terrain", etTerrain.getText().toString().trim());
        values.put("parking", switchParking.isChecked() ? "Yes" : "No");

        db.updateHike(hikeId, values);
        Toast.makeText(this, "Hike updated successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
