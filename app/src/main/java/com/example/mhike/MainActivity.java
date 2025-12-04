package com.example.mhike;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.mhike.R;
public class MainActivity extends AppCompatActivity {

    DatabaseHelper db;
    ListView listView;
    EditText etSearch;
    Button btnResetHikes;
    FloatingActionButton fabAddHike;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        listView = findViewById(R.id.listHikes);
        etSearch = findViewById(R.id.etSearch);
        btnResetHikes = findViewById(R.id.btnResetHikes);
        fabAddHike = findViewById(R.id.fabAddHike);

        fabAddHike.setOnClickListener(v ->
                startActivity(new Intent(this, AddHikeActivity.class))
        );

        btnResetHikes.setOnClickListener(v -> {
            db.resetDatabase();
            Toast.makeText(this, "Database reset successfully!", Toast.LENGTH_SHORT).show();
            loadHikes("");
        });

        loadHikes("");

        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(android.text.Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String keyword = s.toString().trim();
                loadHikes(keyword); // nếu xóa hết thì keyword = "" → load tất cả
            }
        });
    }

    private void loadHikes(String keyword) {
        Cursor cursor = keyword.isEmpty() ? db.getAllHikes() : db.searchHikes(keyword);

        HikeAdapter adapter = new HikeAdapter(this, cursor, 0, new HikeAdapter.HikeActionListener() {
            @Override
            public void onEdit(int hikeId) {
                Intent i = new Intent(MainActivity.this, EditHikeActivity.class);
                i.putExtra("id", hikeId);
                startActivity(i);
            }

            @Override
            public void onDelete(int hikeId) {
                new android.app.AlertDialog.Builder(MainActivity.this)
                        .setTitle("Confirm Delete")
                        .setMessage("Are you sure you want to delete this hike?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            db.deleteHike(hikeId);
                            Toast.makeText(MainActivity.this, "Deleted successfully!", Toast.LENGTH_SHORT).show();
                            loadHikes("");
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });

        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Cursor itemCursor = adapter.getCursor();
            if(itemCursor != null && !itemCursor.isClosed() && itemCursor.moveToPosition(position)) {
                int hikeId = itemCursor.getInt(itemCursor.getColumnIndexOrThrow("_id"));
                Intent intent = new Intent(MainActivity.this, HikeDetailActivity.class);
                intent.putExtra("id", hikeId);  // key phải là "id"
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikes("");
    }
}
