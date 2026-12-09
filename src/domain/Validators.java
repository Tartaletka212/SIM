package domain;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;

public final class Validators {

    private static final Pattern FULL_NAME =
            Pattern.compile("^\\p{L}+(?:-\\p{L}+)*(?:\\s+\\p{L}+(?:-\\p{L}+)*)+$");
    private static final Pattern SERIES = Pattern.compile("^\\d{4}$");
    private static final Pattern NUMBER = Pattern.compile("^\\d{6}$");
    private static final Pattern CODE   = Pattern.compile("^\\d{3}-\\d{3}$");
    private static final Pattern PHONE  = Pattern.compile("^(\\+7|8)\\d{10}$");
    private static final Pattern DATE   = Pattern.compile("^\\d{2}\\.\\d{2}\\.\\d{4}$");

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Validators() { }

    private static String norm(String s) { return s == null ? "" : s.trim(); }

    public static boolean isValidFullName(String s)         { return FULL_NAME.matcher(norm(s)).matches(); }
    public static boolean isValidPassportSeries(String s)   { return SERIES.matcher(norm(s)).matches(); }
    public static boolean isValidPassportNumber(String s)   { return NUMBER.matcher(norm(s)).matches(); }
    public static boolean isValidDepartmentCode(String s)   { return CODE.matcher(norm(s)).matches(); }
    public static boolean isValidPhone(String s)            { return PHONE.matcher(norm(s)).matches(); }

    public static boolean isValidDate(String s) {
        String v = norm(s);
        if (!DATE.matcher(v).matches()) return false;
        try {
            LocalDate.parse(v, DATE_FORMAT);
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    public static LocalDate parseDate(String s)   { return LocalDate.parse(norm(s), DATE_FORMAT); }
    public static String formatDate(LocalDate d)  { return d.format(DATE_FORMAT); }
}
