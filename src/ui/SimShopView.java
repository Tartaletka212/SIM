package ui;
import domain.SimSale;

import java.util.List;

public interface SimShopView {

    // Контракт
    String[] formValues();          // ФИО, серия, номер паспорта, код, телефон, дата
    String filterTariff();
    String filterName();
    String statPeriod();
    String statTariff();

    void showTable(List<SimSale> list);
    void showStatus(int shown, int total, int revenue, String average);
    void showPeriodCount(int n);
    void showTariffRevenue(int sum);
    void showTop3(List<String> lines);
    void showUnique(int n);
    void showError(String message);
    void clearError();

    // Дополнительно для стыковки (тариф из комбобокса формы + очистка формы)
    String formTariff();
    void clearForm();
}
