package application;

import domain.SimSale;
import domain.SimSaleRepository;
import domain.Validators;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.*;

public class SimShopModel {

    public static final LocalDate STUDY_DATE = LocalDate.of(2026, 12, 3);

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static final Map<String, Integer> PRICES;

    static {
        Map<String, Integer> m = new LinkedHashMap<>();
        m.put("Старт",   300);
        m.put("Оптимум", 500);
        m.put("Безлим",  900);
        m.put("Премиум", 1500);
        PRICES = Collections.unmodifiableMap(m);
    }

    private final SimSaleRepository repository;
    private final List<SimShopObserver> observers = new ArrayList<>();

    public SimShopModel(SimSaleRepository repository) {
        this.repository = repository;
        loadStartData();
    }

    private void loadStartData() {
        String[] rows = {
        };

        for (String row : rows) {
            String[] p = row.split(";");
            if (p.length != 7) continue;

            String dateText = p[0].trim();
            String fullName = p[1].trim();
            String series   = p[2].trim();
            String number   = p[3].trim();
            String code     = p[4].trim();
            String phone    = p[5].trim();
            String tariff   = p[6].trim();

            Integer price = PRICES.get(tariff);
            if (price == null) continue;

            repository.save(new SimSale(
                    LocalDate.parse(dateText, DATE_FORMAT),
                    fullName, series, number, code, phone, tariff, price
            ));
        }
    }

    // ---------- Контракт ----------

    public List<SimSale> filtered(String tariff, String nameQuery) {
        String t = tariff == null ? "" : tariff.trim();
        String q = nameQuery == null ? "" : nameQuery.trim().toLowerCase(Locale.ROOT);

        List<SimSale> result = new ArrayList<>();
        for (SimSale s : repository.findAll()) {
            if (!t.isEmpty() && !"Все".equals(t) && !s.tariff().equals(t)) continue;
            if (!q.isEmpty() && !s.fullName().toLowerCase(Locale.ROOT).contains(q)) continue;
            result.add(s);
        }
        return result;
    }

    public String tryAdd(String fullName, String series, String number, String code,
                         String phone, String dateText, String tariff) {
        String f = trim(fullName);
        String s = trim(series);
        String n = trim(number);
        String c = trim(code);
        String p = trim(phone);
        String d = trim(dateText);
        String t = trim(tariff);

        if (!Validators.isValidFullName(f))       return "ФИО: минимум два слова, только буквы и дефис";
        if (!Validators.isValidPassportSeries(s)) return "Серия паспорта: ровно четыре цифры";
        if (!Validators.isValidPassportNumber(n)) return "Номер паспорта: ровно шесть цифр";
        if (!Validators.isValidDepartmentCode(c)) return "Код подразделения: формат 123-456";
        if (!Validators.isValidPhone(p))          return "Телефон: начинается с +7, далее ровно 10 цифр";
        if (!Validators.isValidDate(d))           return "Дата: формат ДД.ММ.ГГГГ и существующая дата";

        Integer price = PRICES.get(t);
        if (price == null) return "Тариф: выберите тариф из списка";

        if (repository.existsByPhone(p)) return "Телефон: номер уже есть в журнале";

        repository.save(new SimSale(
                Validators.parseDate(d),
                f, s, n, c, p, t, price
        ));
        notifyObservers();
        return null;
    }

    public int countPeriod(List<SimSale> list, String period) {
        if (list == null) return 0;
        String p = period == null ? "" : period.trim();
        int count = 0;

        for (SimSale sale : list) {
            LocalDate d = sale.date();
            boolean ok = switch (p) {
                case "День"   -> d.equals(STUDY_DATE);
                case "Неделя" -> !d.isBefore(STUDY_DATE.minusDays(6)) && !d.isAfter(STUDY_DATE);
                case "Месяц"  -> d.getYear() == STUDY_DATE.getYear()
                        && d.getMonth() == STUDY_DATE.getMonth();
                case "Год"    -> d.getYear() == STUDY_DATE.getYear();
                default       -> false;
            };
            if (ok) count++;
        }
        return count;
    }

    public int revenue(List<SimSale> list) {
        if (list == null) return 0;
        int sum = 0;
        for (SimSale s : list) sum += s.price();
        return sum;
    }

    public String average(List<SimSale> list) {
        if (list == null || list.isEmpty()) return "—";
        return BigDecimal.valueOf(revenue(list))
                .divide(BigDecimal.valueOf(list.size()), 2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    public int revenueByTariff(List<SimSale> list, String tariff) {
        if (list == null) return 0;
        String t = tariff == null ? "" : tariff.trim();
        int sum = 0;
        for (SimSale s : list) if (s.tariff().equals(t)) sum += s.price();
        return sum;
    }

    public List<String> top3(List<SimSale> list) {
        if (list == null || list.isEmpty()) return List.of();

        Map<String, Integer> counts = new HashMap<>();
        for (SimSale s : list) counts.merge(s.tariff(), 1, Integer::sum);

        return counts.entrySet().stream()
                .sorted(Comparator
                        .comparingInt((Map.Entry<String, Integer> e) -> e.getValue()).reversed()
                        .thenComparing(Map.Entry::getKey))
                .limit(3)
                .map(e -> e.getKey() + " — " + e.getValue())
                .toList();
    }

    public int uniqueClients(List<SimSale> list) {
        if (list == null) return 0;
        Set<String> keys = new HashSet<>();
        for (SimSale s : list) keys.add(s.passportSeries() + "|" + s.passportNumber());
        return keys.size();
    }

    // ---------- Дополнительно (для observer / утилит) ----------

    public List<SimSale> all() { return repository.findAll(); }

    public void addObserver(SimShopObserver o)    { observers.add(o); }
    public void removeObserver(SimShopObserver o) { observers.remove(o); }

    private void notifyObservers() {
        for (SimShopObserver o : observers) o.onDataChanged();
    }

    private static String trim(String s) { return s == null ? "" : s.trim(); }
}