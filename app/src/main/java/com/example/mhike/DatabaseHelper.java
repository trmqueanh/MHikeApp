package com.example.mhike;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "hikes.db";
    private static final int DB_VERSION = 3;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE hikes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "location TEXT NOT NULL, " +
                "date TEXT NOT NULL, " +
                "parking TEXT NOT NULL, " +
                "length REAL, " +
                "difficulty TEXT NOT NULL, " +
                "description TEXT, " +
                "weather TEXT, " +
                "terrain TEXT)");

        db.execSQL("CREATE TABLE observations (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "hike_id INTEGER NOT NULL, " +
                "observation TEXT NOT NULL, " +
                "time TEXT NOT NULL, " +
                "comment TEXT, " +
                "FOREIGN KEY(hike_id) REFERENCES hikes(id) ON DELETE CASCADE)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS observations");
        db.execSQL("DROP TABLE IF EXISTS hikes");
        onCreate(db);
    }

    // ----- Hike CRUD -----
    public long addHike(ContentValues values) {
        return getWritableDatabase().insert("hikes", null, values);
    }

    public Cursor getAllHikes() {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, name, location, date, parking, length, difficulty FROM hikes", null);
    }

    public Cursor getHikeById(int id) {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, name, location, date, parking, length, difficulty, description, weather, terrain " +
                        "FROM hikes WHERE id=?",
                new String[]{String.valueOf(id)});
    }

    public int updateHike(int id, ContentValues values) {
        return getWritableDatabase().update("hikes", values, "id=?", new String[]{String.valueOf(id)});
    }

    public int deleteHike(int id) {
        return getWritableDatabase().delete("hikes", "id=?", new String[]{String.valueOf(id)});
    }

    public void resetDatabase() {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("DELETE FROM observations");
        db.execSQL("DELETE FROM hikes");
        db.execSQL("DELETE FROM sqlite_sequence WHERE name='hikes'");
        db.execSQL("DELETE FROM sqlite_sequence WHERE name='observations'");
    }

    public Cursor searchHikes(String keyword) {
        String like = "%" + keyword + "%";
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, name, location, date, parking, length, difficulty " +
                        "FROM hikes " +
                        "WHERE name LIKE ? OR location LIKE ? OR date LIKE ? OR CAST(length AS TEXT) LIKE ?",
                new String[]{like, like, like, like});
    }

    // ----- Observations CRUD -----
    public long addObservation(ContentValues values) {
        return getWritableDatabase().insert("observations", null, values);
    }

    // Trả về ArrayList<Observation> để dùng với ListView/Adapter
    public ArrayList<Observation> getObservationsForHike(int hikeId) {
        ArrayList<Observation> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, hike_id, observation, time, comment FROM observations WHERE hike_id=? ORDER BY time ASC",
                new String[]{String.valueOf(hikeId)});

        if(c != null && c.moveToFirst()) {
            do {
                Observation obs = new Observation(
                        c.getInt(c.getColumnIndexOrThrow("id")),
                        c.getInt(c.getColumnIndexOrThrow("hike_id")),
                        c.getString(c.getColumnIndexOrThrow("observation")),
                        c.getString(c.getColumnIndexOrThrow("time")),
                        c.getString(c.getColumnIndexOrThrow("comment"))
                );
                list.add(obs);
            } while(c.moveToNext());
            c.close();
        }

        return list;
    }

    public Cursor getObservationById(int id){
        return getReadableDatabase().rawQuery(
                "SELECT * FROM observations WHERE id=?",
                new String[]{String.valueOf(id)});
    }

    public int updateObservation(int id, String observation, String time, String comment){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("observation", observation);
        cv.put("time", time);
        cv.put("comment", comment);
        return db.update("observations", cv, "id=?", new String[]{String.valueOf(id)});
    }


    public int deleteObservation(int id) {
        return getWritableDatabase().delete("observations", "id=?", new String[]{String.valueOf(id)});
    }
}
