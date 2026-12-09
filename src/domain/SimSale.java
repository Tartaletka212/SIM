package domain;

import java.time.LocalDate;

public record SimSale(
        LocalDate date,
        String fullName,
        String passportSeries,
        String passportNumber,
        String departmentCode,
        String phone,
        String tariff,
        int price
) { }
