import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import domain.Validators;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Тестирование валидаторов полей")
class ValidatorsTest {

    @Test
    @DisplayName("Валидация ФИО")
    void testFullName() {
        assertTrue(Validators.isValidFullName("Анна Смирнова"));
        assertTrue(Validators.isValidFullName("Иван-Петров"));
        assertTrue(Validators.isValidFullName("Артём Новиков"));

        assertFalse(Validators.isValidFullName("Анна1"));
        assertFalse(Validators.isValidFullName("Анна"));
        assertFalse(Validators.isValidFullName("Анна Смирнова 2"));
        assertFalse(Validators.isValidFullName(""));
        assertFalse(Validators.isValidFullName(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"4512", "0000", "9999"})
    @DisplayName("Валидация серии паспорта (Позитив)")
    void testValidPassportSeries(String series) {
        assertTrue(Validators.isValidPassportSeries(series));
    }

    @ParameterizedTest
    @ValueSource(strings = {"451", "45123", "45a2", " 4512 "})
    @DisplayName("Валидация серии паспорта (Негатив)")
    void testInvalidPassportSeries(String series) {
        assertFalse(Validators.isValidPassportSeries(series));
    }

    @Test
    @DisplayName("Валидация номера паспорта")
    void testPassportNumber() {
        assertTrue(Validators.isValidPassportNumber("123456"));
        assertFalse(Validators.isValidPassportNumber("12345"));
        assertFalse(Validators.isValidPassportNumber("1234567"));
        assertFalse(Validators.isValidPassportNumber("12345a"));
    }

    @Test
    @DisplayName("Валидация кода подразделения")
    void testDepartmentCode() {
        assertTrue(Validators.isValidDepartmentCode("450-001"));
        assertFalse(Validators.isValidDepartmentCode("450001"));
        assertFalse(Validators.isValidDepartmentCode("45-0001"));
        assertFalse(Validators.isValidDepartmentCode("450 001"));
    }

    @Test
    @DisplayName("Валидация телефона")
    void testPhone() {
        assertTrue(Validators.isValidPhone("+79121234567"));
        assertTrue(Validators.isValidPhone("+79812223344"));

        assertFalse(Validators.isValidPhone("89121234567")); // нет +7
        assertFalse(Validators.isValidPhone("+7912123456")); // мало цифр
        assertFalse(Validators.isValidPhone("+791212345678")); // много цифр
        assertFalse(Validators.isValidPhone("+7 912 123 45 67")); // пробелы
    }

    @Test
    @DisplayName("Валидация даты (календарная и формат)")
    void testDate() {
        assertTrue(Validators.isValidDate("03.12.2026"));
        assertTrue(Validators.isValidDate("29.02.2024")); // Високосный

        assertFalse(Validators.isValidDate("2026-12-03")); // неверный формат
        assertFalse(Validators.isValidDate("32.12.2026")); // даты не существует
        assertFalse(Validators.isValidDate("29.02.2023")); // не високосный
        assertFalse(Validators.isValidDate("1.12.2026")); // одна цифра в дне
    }
}