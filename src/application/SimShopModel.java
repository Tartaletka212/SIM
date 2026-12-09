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
        loadStartData(); // <--- ОБЯЗАТЕЛЬНО ДОЛЖНО БЫТЬ ЗДЕСЬ
    }

    private void loadStartData() {
        String[] rows = {
                "03.12.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234567; Безлим",
                "03.12.2026; Иван Петров; 4512; 234567; 450-002; +79121234568; Старт",
                "03.12.2026; Ольга Иванова; 4513; 345678; 450-003; +79031112233; Оптимум",
                "01.12.2026; Пётр Соколов; 4513; 456789; 450-004; +79031112234; Премиум",
                "28.11.2026; Мария Лебедева; 4514; 567890; 450-005; +79129998877; Безлим",
                "27.11.2026; Дмитрий Ким; 4514; 678901; 450-006; +79035556677; Старт",
                "20.11.2026; Сергей Волков; 4515; 789012; 450-007; +79261112233; Оптимум",
                "15.10.2026; Елена Морозова; 4515; 890123; 450-008; +79261112234; Безлим",
                "05.03.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234569; Премиум",
                "12.12.2025; Иван Петров; 4512; 234567; 450-002; +79121234570; Старт",
                "02.12.2026; Артём Новиков; 4516; 901234; 450-009; +79811112233; Оптимум",
                "03.12.2026; Артём Новиков; 4516; 901234; 450-009; +79811112234; Безлим"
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
        if (!Validators.isValidPhone(p))          return "Телефон: неверный формат";
        if (!Validators.isValidDate(d))           return "Дата: формат ДД.ММ.ГГГГ и существующая дата";

        Integer price = PRICES.get(t);
        if (price == null) return "Тариф: выберите тариф из списка";

        // НОРМАЛИЗАЦИЯ: приводим к виду +7XXXXXXXXXX, чтобы 8 912... и +7 912... считались одним номером
        String normalizedPhone = Validators.normalizePhone(p);

        if (repository.existsByPhone(normalizedPhone)) {
            return "Телефон: номер уже есть в журнале";
        }

        repository.save(new SimSale(
                Validators.parseDate(d),
                f, s, n, c, normalizedPhone, t, price // сохраняем уже нормализованный номер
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

    public List<SimSale> all() { return repository.findAll(); }

    public void addObserver(SimShopObserver o)    { observers.add(o); }
    public void removeObserver(SimShopObserver o) { observers.remove(o); }

    private void notifyObservers() {
        for (SimShopObserver o : observers) o.onDataChanged();
    }

    private static String trim(String s) { return s == null ? "" : s.trim(); }
}