package md.club.sportiv;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Funcții ajutătoare: imagini pentru sporturi și calcule cu date.
 */
public class SportUtils {

    public static final String DATE_FORMAT = "dd.MM.yyyy";

    public static int iconFor(String sport) {
        if (sport == null) return R.drawable.ic_fitness;
        switch (sport) {
            case "Box": return R.drawable.ic_box;
            case "Înot": return R.drawable.ic_swim;
            case "Tenis": return R.drawable.ic_tennis;
            case "Yoga": return R.drawable.ic_yoga;
            default: return R.drawable.ic_fitness;
        }
    }

    public static Date parseDate(String text) {
        try {
            SimpleDateFormat f = new SimpleDateFormat(DATE_FORMAT, Locale.US);
            f.setLenient(false);
            return f.parse(text);
        } catch (ParseException | NullPointerException e) {
            return null;
        }
    }

    public static String formatDate(Date date) {
        return new SimpleDateFormat(DATE_FORMAT, Locale.US).format(date);
    }

    /** Data expirării = data începerii + numărul de luni. */
    public static Date expiryDate(Member m) {
        Date start = parseDate(m.getStartDate());
        if (start == null) return null;
        Calendar c = Calendar.getInstance();
        c.setTime(start);
        c.add(Calendar.MONTH, m.getMonths());
        return c.getTime();
    }

    /** Câte zile au rămas până la expirarea abonamentului (poate fi negativ). */
    public static long daysLeft(Member m) {
        Date exp = expiryDate(m);
        if (exp == null) return 0;
        long diff = exp.getTime() - System.currentTimeMillis();
        return (long) Math.ceil(diff / (1000.0 * 60 * 60 * 24));
    }

    /** Procentul consumat din abonament (0..100). */
    public static int usedPercent(Member m) {
        Date start = parseDate(m.getStartDate());
        Date exp = expiryDate(m);
        if (start == null || exp == null) return 0;
        long total = exp.getTime() - start.getTime();
        long used = System.currentTimeMillis() - start.getTime();
        if (used <= 0) return 0;
        if (used >= total) return 100;
        return (int) (used * 100 / total);
    }
}
