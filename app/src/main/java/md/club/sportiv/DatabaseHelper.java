package md.club.sportiv;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Lucrul cu baza de date SQLite: tabela MEMBERS.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "club_sportiv.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE = "members";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_AGE = "age";
    public static final String COLUMN_SPORT = "sport";
    public static final String COLUMN_SUBSCRIPTION = "subscription";
    public static final String COLUMN_START_DATE = "start_date";
    public static final String COLUMN_SAUNA = "sauna";
    public static final String COLUMN_TRAINER = "personal_trainer";
    public static final String COLUMN_TRAININGS = "trainings_per_week";
    public static final String COLUMN_ACTIVE = "active";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NAME + " TEXT NOT NULL, "
                + COLUMN_PHONE + " TEXT, "
                + COLUMN_AGE + " INTEGER, "
                + COLUMN_SPORT + " TEXT, "
                + COLUMN_SUBSCRIPTION + " TEXT, "
                + COLUMN_START_DATE + " TEXT, "
                + COLUMN_SAUNA + " INTEGER, "
                + COLUMN_TRAINER + " INTEGER, "
                + COLUMN_TRAININGS + " INTEGER, "
                + COLUMN_ACTIVE + " INTEGER);");

        // câteva date fictive inițiale
        insertSample(db, "Ion Popescu", "069123456", 25, "Fitness", "Lunar", "01.11.2026", true, false, 3, true);
        insertSample(db, "Maria Rusu", "078456789", 31, "Yoga", "Trimestrial", "15.10.2026", false, false, 2, true);
        insertSample(db, "Andrei Ciobanu", "060111222", 19, "Box", "Anual", "10.01.2026", true, true, 5, true);
        insertSample(db, "Elena Munteanu", "079333444", 42, "Înot", "Lunar", "01.09.2026", false, false, 2, false);
    }

    private void insertSample(SQLiteDatabase db, String name, String phone, int age, String sport,
                              String subscription, String date, boolean sauna, boolean trainer,
                              int trainings, boolean active) {
        Member m = new Member(0, name, phone, age, sport, subscription, date, sauna, trainer, trainings, active);
        db.insert(TABLE, null, toValues(m));
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private static ContentValues toValues(Member m) {
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_NAME, m.getName());
        cv.put(COLUMN_PHONE, m.getPhone());
        cv.put(COLUMN_AGE, m.getAge());
        cv.put(COLUMN_SPORT, m.getSport());
        cv.put(COLUMN_SUBSCRIPTION, m.getSubscription());
        cv.put(COLUMN_START_DATE, m.getStartDate());
        cv.put(COLUMN_SAUNA, m.isSauna() ? 1 : 0);
        cv.put(COLUMN_TRAINER, m.isPersonalTrainer() ? 1 : 0);
        cv.put(COLUMN_TRAININGS, m.getTrainingsPerWeek());
        cv.put(COLUMN_ACTIVE, m.isActive() ? 1 : 0);
        return cv;
    }

    private static Member fromCursor(Cursor c) {
        return new Member(
                c.getLong(c.getColumnIndexOrThrow(COLUMN_ID)),
                c.getString(c.getColumnIndexOrThrow(COLUMN_NAME)),
                c.getString(c.getColumnIndexOrThrow(COLUMN_PHONE)),
                c.getInt(c.getColumnIndexOrThrow(COLUMN_AGE)),
                c.getString(c.getColumnIndexOrThrow(COLUMN_SPORT)),
                c.getString(c.getColumnIndexOrThrow(COLUMN_SUBSCRIPTION)),
                c.getString(c.getColumnIndexOrThrow(COLUMN_START_DATE)),
                c.getInt(c.getColumnIndexOrThrow(COLUMN_SAUNA)) == 1,
                c.getInt(c.getColumnIndexOrThrow(COLUMN_TRAINER)) == 1,
                c.getInt(c.getColumnIndexOrThrow(COLUMN_TRAININGS)),
                c.getInt(c.getColumnIndexOrThrow(COLUMN_ACTIVE)) == 1);
    }

    /** Adăugare. Returnează id-ul nou. */
    public long insert(Member m) {
        SQLiteDatabase db = getWritableDatabase();
        long id = db.insert(TABLE, null, toValues(m));
        db.close();
        return id;
    }

    /** Modificare. */
    public int update(Member m) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.update(TABLE, toValues(m), COLUMN_ID + "=?",
                new String[]{String.valueOf(m.getId())});
        db.close();
        return rows;
    }

    /** Ștergere. */
    public int delete(long id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    /** Citirea unui singur membru. */
    public Member getMember(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE, null, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Member m = null;
        if (c.moveToFirst()) {
            m = fromCursor(c);
        }
        c.close();
        db.close();
        return m;
    }

    /** Citirea tuturor membrilor. */
    public List<Member> getAllMembers() {
        List<Member> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE, null, null, null, null, null, COLUMN_NAME + " ASC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        db.close();
        return list;
    }
}
