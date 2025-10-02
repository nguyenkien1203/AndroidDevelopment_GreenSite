package Utils;

import java.text.SimpleDateFormat;
import java.util.Date;

public class DateFormatter {
    public static String toDateString(Date date) {
        SimpleDateFormat formatter = new SimpleDateFormat("dd_MM_yyyy_HH_mm_ss");
        return formatter.format(date);
    }
}
