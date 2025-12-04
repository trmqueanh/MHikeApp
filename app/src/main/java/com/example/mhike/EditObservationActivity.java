package com.example.mhike;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class EditObservationActivity extends AppCompatActivity {

    private EditText etObservation, etObsTime, etComments;
    private Button btnSave, btnCancel, btnDelete;
    private DatabaseHelper db;
    private int observationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_observation);

        db = new DatabaseHelper(this);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if(getSupportActionBar() != null){
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Edit Observation");
        }
        toolbar.setNavigationOnClickListener(v -> finish());


        observationId = getIntent().getIntExtra("observation_id", -1);
        if(observationId == -1){
            Toast.makeText(this, "Invalid Observation ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Find views
        etObservation = findViewById(R.id.etObservation);
        etObsTime = findViewById(R.id.etObsTime);
        etComments = findViewById(R.id.etComments);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);


        loadObservation();

        // Save button
        btnSave.setOnClickListener(v -> saveObservation());

        // Cancel button
        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadObservation() {
        var cursor = db.getObservationById(observationId);
        if(cursor != null && cursor.moveToFirst()){
            etObservation.setText(cursor.getString(cursor.getColumnIndexOrThrow("observation")));
            etObsTime.setText(cursor.getString(cursor.getColumnIndexOrThrow("time")));
            etComments.setText(cursor.getString(cursor.getColumnIndexOrThrow("comment")));
            cursor.close();
        } else {
            Toast.makeText(this, "Observation not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void saveObservation() {
        String obs = etObservation.getText().toString().trim();
        String time = etObsTime.getText().toString().trim();
        String comment = etComments.getText().toString().trim();

        if(obs.isEmpty() || time.isEmpty()){
            Toast.makeText(this, "Observation and Time are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        int updated = db.updateObservation(observationId, obs, time, comment);
        if(updated > 0){
            Toast.makeText(this, "Observation updated!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update observation", Toast.LENGTH_SHORT).show();
        }
    }

    // Nếu muốn xóa trong EditActivity
    private void deleteObservation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Observation")
                .setMessage("Are you sure you want to delete this observation?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    int deleted = db.deleteObservation(observationId);
                    if(deleted > 0){
                        Toast.makeText(this, "Observation deleted", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
                    }
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
