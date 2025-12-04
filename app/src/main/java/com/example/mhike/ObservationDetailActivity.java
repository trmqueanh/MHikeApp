package com.example.mhike;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

public class ObservationDetailActivity extends AppCompatActivity {

    TextView tvObservation, tvObsTime, tvComments, btnEdit, btnDelete;
    DatabaseHelper db;
    int observationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_observation_detail);

        db = new DatabaseHelper(this);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Observation Detail");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Get observation ID
        observationId = getIntent().getIntExtra("observation_id", -1);
        if (observationId == -1) {
            Toast.makeText(this, "Invalid Observation ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Map Views
        tvObservation = findViewById(R.id.tvObservation);
        tvObsTime = findViewById(R.id.tvObsTime);
        tvComments = findViewById(R.id.tvComments);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);

        // Load Observation
        loadObservation();

        // Edit button → go to Edit Page
        btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(ObservationDetailActivity.this, EditObservationActivity.class);
            i.putExtra("observation_id", observationId);
            startActivity(i);
        });

        // Delete button
        btnDelete.setOnClickListener(v -> {
            db.deleteObservation(observationId);
            Toast.makeText(this, "Observation deleted", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    // Khi quay lại activity này, tự động load lại dữ liệu
    @Override
    protected void onResume() {
        super.onResume();
        loadObservation();
    }

    private void loadObservation() {
        Cursor c = db.getObservationById(observationId);
        if (c != null && c.moveToFirst()) {
            tvObservation.setText("👁️ " + c.getString(c.getColumnIndexOrThrow("observation")));
            tvObsTime.setText("🕒 Time: " + c.getString(c.getColumnIndexOrThrow("time")));
            tvComments.setText("💬 Comments: " + c.getString(c.getColumnIndexOrThrow("comment")));
        } else {
            Toast.makeText(this, "Observation not found", Toast.LENGTH_SHORT).show();
            finish();
        }
        if (c != null) c.close();
    }
}
