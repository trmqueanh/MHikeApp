package com.example.mhike;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class HikeDetailActivity extends AppCompatActivity {

    private TextView tvName, tvLocation, tvDate, tvLength, tvDescription, tvWeather, tvTerrain;
    private ImageButton btnEdit, btnDelete;
    private ListView lvObservations;
    private Button btnAddObservation; // thêm nút

    private DatabaseHelper db;
    private int hikeId;
    private static final int REQUEST_ADD_OBSERVATION = 100; // request code

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_detail);

        db = new DatabaseHelper(this);

        // --- Toolbar setup ---
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("M-Hike");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // --- Get hike ID ---
        hikeId = getIntent().getIntExtra("id", -1);
        if (hikeId == -1) {
            Toast.makeText(this, "Invalid Hike ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // --- Mapping views ---
        tvName = findViewById(R.id.tvName);
        tvLocation = findViewById(R.id.tvLocation);
        tvDate = findViewById(R.id.tvDate);
        tvLength = findViewById(R.id.tvLength);
        tvDescription = findViewById(R.id.tvDescription);
        tvWeather = findViewById(R.id.tvWeather);
        tvTerrain = findViewById(R.id.tvTerrain);

        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);

        lvObservations = findViewById(R.id.lvObservations);
        btnAddObservation = findViewById(R.id.btnAddObservation); // ánh xạ nút

        // --- Load data ---
        loadHike();
        loadObservations();

        // --- Edit Hike ---
        btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(HikeDetailActivity.this, EditHikeActivity.class);
            i.putExtra("id", hikeId);
            startActivity(i);
        });

        // --- Delete Hike ---
        btnDelete.setOnClickListener(v -> {
            int deleted = db.deleteHike(hikeId);
            if (deleted > 0) {
                Toast.makeText(this, "Hike deleted", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to delete hike", Toast.LENGTH_SHORT).show();
            }
        });

        // --- Add Observation ---
        btnAddObservation.setOnClickListener(v -> {
            Intent intent = new Intent(HikeDetailActivity.this, AddObservationActivity.class);
            intent.putExtra("hike_id", hikeId);
            startActivityForResult(intent, REQUEST_ADD_OBSERVATION); // mở activity để lấy kết quả
        });

        // --- Click Item Observation → Open Detail Screen ---
        lvObservations.setOnItemClickListener((parent, view, position, id) -> {
            Observation obs = (Observation) parent.getItemAtPosition(position);
            Intent intent = new Intent(HikeDetailActivity.this, ObservationDetailActivity.class);
            intent.putExtra("observation_id", obs.getId());
            startActivity(intent);
        });
    }

    // --- Load hike info ---
    private void loadHike() {
        Cursor c = db.getHikeById(hikeId);

        if (c != null && c.moveToFirst()) {
            tvName.setText("🏞️ " + c.getString(c.getColumnIndexOrThrow("name")));
            tvLocation.setText("📍 " + c.getString(c.getColumnIndexOrThrow("location")));
            tvDate.setText("📅 " + c.getString(c.getColumnIndexOrThrow("date")));
            tvLength.setText("📏 " + c.getString(c.getColumnIndexOrThrow("length")) +
                    " km | ⛰️ " + c.getString(c.getColumnIndexOrThrow("difficulty")) +
                    " | 🅿 Parking: " + c.getString(c.getColumnIndexOrThrow("parking")));
            tvDescription.setText("📝 Description: " + c.getString(c.getColumnIndexOrThrow("description")));
            tvWeather.setText("☀ Weather: " + c.getString(c.getColumnIndexOrThrow("weather")));
            tvTerrain.setText("🗻 Terrain: " + c.getString(c.getColumnIndexOrThrow("terrain")));
        } else {
            Toast.makeText(this, "Hike not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        if (c != null) c.close();
    }

    // --- Load Observation list ---
    private void loadObservations() {
        ArrayList<Observation> observationList = db.getObservationsForHike(hikeId);
        ObservationAdapter adapter = new ObservationAdapter(this, observationList);
        lvObservations.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHike();         // reload hike info
        loadObservations(); // reload observations
    }

    // --- Lấy kết quả từ AddObservationActivity ---
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_ADD_OBSERVATION && resultCode == RESULT_OK) {
            loadObservations(); // reload danh sách khi vừa thêm
        }
    }
}
