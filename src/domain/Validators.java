package domain;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;

public final class Validators {

    private static final Pattern FULL_NAME = Pattern.compile("^\\p{L}+(?:\\s+\\p{L}+)+$");
    private static final Pattern SERIES    = Pattern.compile("^\\d{4}$");
    private static final Pattern NUMBER    = Pattern.compile("^\\d{6}$");
    private static final Pattern CODE      = Pattern.compile("^\\d{3}-\\d{3}$");
    private static final Pattern DATE      = Pattern.compile("^\\d{2}\\.\\d{2}\\.\\d{4}$");

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Validators() { }

    public static boolean isValidFullName(String s) {
        return s != null && FULL_NAME.matcher(s).matches();
    }

    public static boolean isValidPassportSeries(String s) {
        return s != null && SERIES.matcher(s).matches();
    }

    public static boolean isValidPassportNumber(String s) {
        return s != null && NUMBER.matcher(s).matches();
    }

    public static boolean isValidDepartmentCode(String s) {
        return s != null && CODE.matcher(s).matches();
    }

    // ОБНОВЛЕНО: Телефон может начинаться с 8 или +7, может содержать пробелы, скобки и дефисы
    public static boolean isValidPhone(String s) {
        if (s == null) return false;
        String clean = s.trim().replaceAll("[\\s\\-()]", ""); // Убираем всё, кроме цифр и плюса
        return clean.matches("^(\\+7|8)\\d{10}$");
    }

    public static boolean isValidDate(String s) {
        if (s == null || !DATE.matcher(s).matches()) return false;
        try {
            LocalDate.parse(s, DATE_FORMAT);
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    public static LocalDate parseDate(String s) {
        return LocalDate.parse(s, DATE_FORMAT);
    }

    public static String formatDate(LocalDate d) {
        return d.format(DATE_FORMAT);
    }

    // ДОБАВЛЕНО: Приведение номера к единому стандарту +7XXXXXXXXXX
    public static String normalizePhone(String s) {
        String clean = s.trim().replaceAll("[\\s\\-()]", "");
        if (clean.startsWith("8")) {
            return "+7" + clean.substring(1);
        }
        return clean;
    }
}