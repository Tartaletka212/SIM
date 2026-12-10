import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import application.SimShopModel;
import domain.SimSale;
import infrastructure.InMemorySimSaleRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тестирование бизнес-логики и статистики")
class SimShopModelTest {

    private SimShopModel model;

    @BeforeEach
    void setUp() {
        // Перед каждым тестом создаем чистую модель со стартовыми данными
       // model = new SimShopModel(new InMemorySimSaleRepository());
        model = new SimShopModel(new InMemorySimSaleRepository());
        InMemorySimSaleRepository repo = new InMemorySimSaleRepository();
        repo.save(new SimSale(LocalDate.of(2026, 12, 3),  "Анна Смирнова",  "1111", "111111", "450-001", "+79000000001", "Безлим",  900));
        repo.save(new SimSale(LocalDate.of(2026, 12, 3),  "Пётр Иванов",    "2222", "222222", "450-002", "+79121234567", "Безлим",  900));
        repo.save(new SimSale(LocalDate.of(2026, 12, 3),  "Мария Петрова",  "3333", "333333", "450-003", "+79000000003", "Старт",   300));
        repo.save(new SimSale(LocalDate.of(2026, 12, 3),  "Олег Сидоров",   "4444", "444444", "450-004", "+79000000004", "Оптимум", 500));
        repo.save(new SimSale(LocalDate.of(2026, 12, 1),  "Мария Петрова",  "3333", "333333", "450-003", "+79000000005", "Старт",   300));
        repo.save(new SimSale(LocalDate.of(2026, 12, 2),  "Олег Сидоров",   "4444", "444444", "450-004", "+79000000006", "Оптимум", 500));
        repo.save(new SimSale(LocalDate.of(2026, 11, 28), "Ирина Волкова",  "5555", "555555", "450-005", "+79000000007", "Безлим",  900));
        repo.save(new SimSale(LocalDate.of(2026, 11, 29), "Дмитрий Козлов", "6666", "666666", "450-006", "+79000000008", "Старт",   300));
        repo.save(new SimSale(LocalDate.of(2026, 5, 10),  "Анна Смирнова",  "1111", "111111", "450-001", "+79000000009", "Премиум", 1500));
        repo.save(new SimSale(LocalDate.of(2026, 6, 15),  "Сергей Морозов", "7777", "777777", "450-007", "+79000000010", "Безлим",  900));
        repo.save(new SimSale(LocalDate.of(2026, 7, 20),  "Елена Новикова", "8888", "888888", "450-008", "+79000000011", "Оптимум", 500));
        repo.save(new SimSale(LocalDate.of(2025, 12, 3),  "Павел Соколов",  "9999", "999999", "450-009", "+79000000012", "Премиум", 1500));
        model = new SimShopModel(repo);
    }


    @Test
    @DisplayName("Стартовые данные и статистика без фильтров")
    void testInitialStats() {
        List<SimSale> all = model.filtered("Все", "");

        assertEquals(12, all.size(), "Неверное количество записей");
        assertEquals(9000, model.revenue(all), "Неверная выручка");
        assertEquals("750.00", model.average(all), "Неверный средний чек");
        assertEquals(4, model.countPeriod(all, "День"));
        assertEquals(8, model.countPeriod(all, "Неделя"));
        assertEquals(6, model.countPeriod(all, "Месяц"));
        assertEquals(11, model.countPeriod(all, "Год"));
        assertEquals(9, model.uniqueClients(all), "Неверное число уникальных клиентов");

        // Выручка по тарифам
        assertEquals(900, model.revenueByTariff(all, "Старт"));
        assertEquals(1500, model.revenueByTariff(all, "Оптимум"));
        assertEquals(3600, model.revenueByTariff(all, "Безлим"));
        assertEquals(3000, model.revenueByTariff(all, "Премиум"));

        // Топ-3
        List<String> top3 = model.top3(all);
        assertEquals(3, top3.size());
        assertEquals("Безлим — 4", top3.get(0));
        assertEquals("Оптимум — 3", top3.get(1));
        assertEquals("Старт — 3", top3.get(2));
    }

    @Test
    @DisplayName("Фильтрация по тарифу Безлим")
    void testFilterByTariff() {
        List<SimSale> bezlim = model.filtered("Безлим", "");

        assertEquals(4, bezlim.size());
        assertEquals(3600, model.revenue(bezlim));
        assertEquals("900.00", model.average(bezlim));
        assertEquals(2, model.countPeriod(bezlim, "День"));
        assertEquals(3, model.countPeriod(bezlim, "Неделя"));
        assertEquals(2, model.countPeriod(bezlim, "Месяц"));
        assertEquals(4, model.countPeriod(bezlim, "Год"));
    }

    @Test
    @DisplayName("Фильтрация по ФИО (подстрока 'анна')")
    void testFilterByName() {
        List<SimSale> anna = model.filtered("Все", "анна");

        assertEquals(2, anna.size());
        assertEquals(2400, model.revenue(anna));
        assertEquals("1200.00", model.average(anna));
        assertEquals(1, model.countPeriod(anna, "День"));
        assertEquals(1, model.countPeriod(anna, "Неделя"));
        assertEquals(1, model.countPeriod(anna, "Месяц"));
        assertEquals(2, model.countPeriod(anna, "Год"));
        assertEquals(1, model.uniqueClients(anna));

        List<String> top3Anna = model.top3(anna);
        assertEquals(2, top3Anna.size());
        assertEquals("Безлим — 1", top3Anna.get(0));
        assertEquals("Премиум — 1", top3Anna.get(1));
    }

    @Test
    @DisplayName("Комбинированный фильтр: Безлим + 'анна'")
    void testCombinedFilter() {
        List<SimSale> result = model.filtered("Безлим", "анна");

        assertEquals(1, result.size());
        assertEquals(900, model.revenue(result));
        assertEquals("900.00", model.average(result));
        assertEquals(1, model.countPeriod(result, "Год"));
    }

    @Test
    @DisplayName("Пустая выборка не дает NaN и исключений")
    void testEmptySelection() {
        List<SimSale> empty = model.filtered("Все", "яяяя");

        assertEquals(0, empty.size());
        assertEquals(0, model.revenue(empty));
        assertEquals("—", model.average(empty));
        assertEquals(0, model.uniqueClients(empty));
        assertTrue(model.top3(empty).isEmpty());

        // Проверка, что методы не бросают исключений на пустом списке
        assertDoesNotThrow(() -> {
            model.countPeriod(empty, "День");
            model.revenueByTariff(empty, "Старт");
        });
    }

    @Test
    @DisplayName("Успешное добавление записи и пересчет статистики")
    void testAddValidRecord() {
        String error = model.tryAdd("Егор Орлов", "4517", "012345", "450-010",
                "+79812223344", "03.12.2026", "Оптимум");

        assertNull(error, "Ошибки быть не должно");

        List<SimSale> all = model.filtered("Все", "");
        assertEquals(13, all.size());
        assertEquals(9500, model.revenue(all));
        assertEquals("730.77", model.average(all));
        assertEquals(5, model.countPeriod(all, "День"));
        assertEquals(9, model.countPeriod(all, "Неделя"));
        assertEquals(7, model.countPeriod(all, "Месяц"));
        assertEquals(12, model.countPeriod(all, "Год"));
    }

    @Test
    @DisplayName("Отклонение дубля телефона")
    void testDuplicatePhone() {
        // +79121234567 уже есть в стартовых данных
        String error = model.tryAdd("Егор Орлов", "4517", "012345", "450-010",
                "+79121234567", "03.12.2026", "Оптимум");

        assertNotNull(error);
        assertTrue(error.contains("Телефон"), "Сообщение должно содержать название поля");

        // Журнал не изменился
        assertEquals(12, model.filtered("Все", "").size());
    }

    @Test
    @DisplayName("Негативные сценарии формы")
    void testNegativeCases() {
        // ФИО с цифрой
        assertNotNull(model.tryAdd("Анна1", "4517", "012345", "450-010", "+79812223344", "03.12.2026", "Оптимум"));
        // Серия 3 цифры
        assertNotNull(model.tryAdd("Егор Орлов", "451", "012345", "450-010", "+79812223344", "03.12.2026", "Оптимум"));
        // Номер 5 цифр
        assertNotNull(model.tryAdd("Егор Орлов", "4517", "12345", "450-010", "+79812223344", "03.12.2026", "Оптимум"));
        // Код без дефиса
        assertNotNull(model.tryAdd("Егор Орлов", "4517", "012345", "450001", "+79812223344", "03.12.2026", "Оптимум"));
        // Телефон начинается с 8
        assertNotNull(model.tryAdd("Егор Орлов", "4517", "012345", "450-010", "89121234567", "03.12.2026", "Оптимум"));
        // Телефон меньше 10 цифр
        assertNotNull(model.tryAdd("Егор Орлов", "4517", "012345", "450-010", "+7912123456", "03.12.2026", "Оптимум"));
        // Дата неверный формат
        assertNotNull(model.tryAdd("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "2026-12-03", "Оптимум"));
        // Дата не существует
        assertNotNull(model.tryAdd("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "32.12.2026", "Оптимум"));

        // Проверяем, что ни одна запись не добавилась
        assertEquals(12, model.filtered("Все", "").size());
    }
}
