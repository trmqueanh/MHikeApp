package com.example.mhike;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.cursoradapter.widget.CursorAdapter;

public class HikeAdapter extends CursorAdapter {

    public interface HikeActionListener {
        void onEdit(int hikeId);
        void onDelete(int hikeId);
    }

    private HikeActionListener listener;

    public HikeAdapter(Context context, Cursor c, int flags, HikeActionListener listener) {
        super(context, c, flags);
        this.listener = listener;
    }

    @Override
    public View newView(Context context, Cursor cursor, ViewGroup parent) {
        return LayoutInflater.from(context).inflate(R.layout.item_hike, parent, false);
    }

    @Override
    public void bindView(View view, Context context, Cursor cursor) {
        final int hikeId = cursor.getInt(cursor.getColumnIndexOrThrow("_id"));
        TextView txtName = view.findViewById(R.id.txtHikeName);
        TextView txtLocation = view.findViewById(R.id.txtHikeLocation);
        TextView txtDate = view.findViewById(R.id.txtHikeDate);
        TextView txtLength = view.findViewById(R.id.txtHikeLength);
        Button btnAddObs = view.findViewById(R.id.btnAddObservation);

        txtName.setText("🏞️ " + cursor.getString(cursor.getColumnIndexOrThrow("name")));
        txtLocation.setText("📍 " + cursor.getString(cursor.getColumnIndexOrThrow("location")));
        txtDate.setText("📅 " + cursor.getString(cursor.getColumnIndexOrThrow("date")));
        txtLength.setText("📏 " + cursor.getString(cursor.getColumnIndexOrThrow("length")) +
                " | ⛰️ " + cursor.getString(cursor.getColumnIndexOrThrow("difficulty")) +
                " | 🅿️ " + cursor.getString(cursor.getColumnIndexOrThrow("parking")));

        btnAddObs.setOnClickListener(v -> {
            Intent i = new Intent(context, AddObservationActivity.class);
            i.putExtra("hike_id", hikeId);
            context.startActivity(i);
        });
    }
}
