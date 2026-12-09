package ui;

import application.SimShopModel;
import domain.SimSale;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

public class SimShopWindow extends JFrame implements SimShopView {

    // --- Форма ---
    private final JTextField fullNameField = new JTextField(20);
    private final JTextField seriesField   = new JTextField(5);
    private final JTextField numberField   = new JTextField(7);
    private final JTextField codeField     = new JTextField(8);
    private final JTextField phoneField    = new JTextField(13);
    private final JTextField dateField     = new JTextField(11);
    private final JComboBox<String> formTariffBox =
            new JComboBox<>(new String[]{"Старт", "Оптимум", "Безлим", "Премиум"});
    private final JButton addButton = new JButton("Оформить");
    private final JLabel errorLabel = new JLabel(" ");

    // --- Фильтры ---
    private final JComboBox<String> filterTariffBox =
            new JComboBox<>(new String[]{"Все", "Старт", "Оптимум", "Безлим", "Премиум"});
    private final JTextField filterNameField = new JTextField(15);

    // --- Таблица ---
    private final SimSaleTableModel tableModel = new SimSaleTableModel();
    private final JTable table = new JTable(tableModel);

    // --- Карточки статистики ---
    private final JComboBox<String> periodBox =
            new JComboBox<>(new String[]{"День", "Неделя", "Месяц", "Год"});
    private final JLabel periodCountLabel = new JLabel("0", SwingConstants.CENTER);
    private final JComboBox<String> statTariffBox =
            new JComboBox<>(new String[]{"Старт", "Оптимум", "Безлим", "Премиум"});
    private final JLabel tariffRevenueLabel = new JLabel("0", SwingConstants.CENTER);
    private final JLabel top3Label = new JLabel("—", SwingConstants.LEFT);

    // --- Строка состояния ---
    private final JLabel shownLabel    = new JLabel("Показано 0 из 0");
    private final JLabel revenueLabel  = new JLabel("Выручка: 0");
    private final JLabel avgLabel      = new JLabel("Средний чек: —");
    private final JLabel uniqueLabel   = new JLabel("Уникальных: 0");

    private final SimShopPresenter presenter;

    public SimShopWindow(SimShopModel model) {
        this.presenter = new SimShopPresenter(this, model);

        setTitle("Салон связи. Оформление SIM-карт");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildLayout();
        wireListeners();
        setSize(1150, 720);
        setLocationRelativeTo(null);

        presenter.initialize();
    }

    private void buildLayout() {
        // ----- Форма -----
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        row1.add(new JLabel("ФИО:"));     row1.add(fullNameField);
        row1.add(new JLabel("Серия:"));   row1.add(seriesField);
        row1.add(new JLabel("Номер:"));   row1.add(numberField);
        row1.add(new JLabel("Код:"));     row1.add(codeField);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        row2.add(new JLabel("Телефон:")); row2.add(phoneField);
        row2.add(new JLabel("Дата:"));    row2.add(dateField);
        row2.add(new JLabel("Тариф:"));   row2.add(formTariffBox);
        row2.add(addButton);

        errorLabel.setForeground(Color.RED);
        errorLabel.setFont(errorLabel.getFont().deriveFont(Font.BOLD));

        JPanel rows = new JPanel(new GridLayout(2, 1, 0, 2));
        rows.add(row1);
        rows.add(row2);

        JPanel formPanel = new JPanel(new BorderLayout(0, 4));
        formPanel.setBorder(BorderFactory.createTitledBorder("Оформление SIM-карты"));
        formPanel.add(rows, BorderLayout.CENTER);
        formPanel.add(errorLabel, BorderLayout.SOUTH);

        // ----- Фильтры -----
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        filterPanel.add(new JLabel("Тариф:"));
        filterPanel.add(filterTariffBox);
        filterPanel.add(new JLabel("ФИО содержит:"));
        filterPanel.add(filterNameField);
        filterPanel.setBorder(BorderFactory.createTitledBorder("Фильтры"));

        // ----- Таблица -----
        table.setFillsViewportHeight(true);
        JPanel centerPanel = new JPanel(new BorderLayout(0, 4));
        centerPanel.add(filterPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // ----- Карточки статистики -----
        JPanel periodCard = new JPanel(new BorderLayout(0, 4));
        periodCard.setBorder(BorderFactory.createTitledBorder("Оформлено за период"));
        periodCard.add(periodBox, BorderLayout.NORTH);
        periodCard.add(periodCountLabel, BorderLayout.CENTER);

        JPanel tariffCard = new JPanel(new BorderLayout(0, 4));
        tariffCard.setBorder(BorderFactory.createTitledBorder("Выручка по тарифу"));
        tariffCard.add(statTariffBox, BorderLayout.NORTH);
        tariffCard.add(tariffRevenueLabel, BorderLayout.CENTER);

        JPanel top3Card = new JPanel(new BorderLayout());
        top3Card.setBorder(BorderFactory.createTitledBorder("Топ-3 тарифа"));
        top3Card.add(top3Label, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        statsPanel.add(periodCard);
        statsPanel.add(tariffCard);
        statsPanel.add(top3Card);

        // ----- Строка состояния -----
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 2));
        statusPanel.add(shownLabel);
        statusPanel.add(revenueLabel);
        statusPanel.add(avgLabel);
        statusPanel.add(uniqueLabel);

        JPanel southPanel = new JPanel(new BorderLayout(0, 4));
        southPanel.add(statsPanel, BorderLayout.CENTER);
        southPanel.add(statusPanel, BorderLayout.SOUTH);

        // ----- Сборка -----
        add(formPanel,   BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(southPanel,  BorderLayout.SOUTH);
    }

    private void wireListeners() {
        addButton.addActionListener(e -> presenter.onAdd());
        filterTariffBox.addActionListener(e -> presenter.onFilterChanged());
        filterNameField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { presenter.onFilterChanged(); }
            public void removeUpdate(DocumentEvent e)  { presenter.onFilterChanged(); }
            public void changedUpdate(DocumentEvent e) { presenter.onFilterChanged(); }
        });
        periodBox.addActionListener(e      -> presenter.onPeriodChanged());
        statTariffBox.addActionListener(e  -> presenter.onStatTariffChanged());
    }

    // ======== SimShopView ========

    @Override
    public String[] formValues() {
        return new String[]{
                fullNameField.getText(),
                seriesField.getText(),
                numberField.getText(),
                codeField.getText(),
                phoneField.getText(),
                dateField.getText()
        };
    }

    @Override public String formTariff()   { return (String) formTariffBox.getSelectedItem(); }
    @Override public String filterTariff() { return (String) filterTariffBox.getSelectedItem(); }
    @Override public String filterName()   { return filterNameField.getText(); }
    @Override public String statPeriod()   { return (String) periodBox.getSelectedItem(); }
    @Override public String statTariff()   { return (String) statTariffBox.getSelectedItem(); }

    @Override public void showTable(List<SimSale> list)   { tableModel.setSales(list); }

    @Override
    public void showStatus(int shown, int total, int revenue, String average) {
        shownLabel.setText("Показано " + shown + " из " + total);
        revenueLabel.setText("Выручка: " + revenue);
        avgLabel.setText("Средний чек: " + average);
    }

    @Override public void showPeriodCount(int n)   { periodCountLabel.setText(String.valueOf(n)); }
    @Override public void showTariffRevenue(int s) { tariffRevenueLabel.setText(String.valueOf(s)); }

    @Override
    public void showTop3(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            top3Label.setText("—");
            return;
        }
        StringBuilder sb = new StringBuilder("<html>");
        for (String line : lines) sb.append(line).append("<br>");
        sb.append("</html>");
        top3Label.setText(sb.toString());
    }

    @Override public void showUnique(int n) { uniqueLabel.setText("Уникальных: " + n); }

    @Override public void showError(String message) { errorLabel.setText(message); }
    @Override public void clearError()              { errorLabel.setText(" "); }

    @Override
    public void clearForm() {
        fullNameField.setText("");
        seriesField.setText("");
        numberField.setText("");
        codeField.setText("");
        phoneField.setText("");
        dateField.setText("");
    }
}
