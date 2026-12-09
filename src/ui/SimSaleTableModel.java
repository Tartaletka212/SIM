package ui;

import domain.SimSale;
import domain.Validators;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class SimSaleTableModel extends AbstractTableModel {

    private static final String[] COLUMNS =
            {"№", "Дата", "ФИО", "Телефон", "Тариф", "Цена", "Паспорт"};

    private List<SimSale> sales = new ArrayList<>();

    public void setSales(List<SimSale> sales) {
        this.sales = new ArrayList<>(sales);
        fireTableDataChanged();
    }

    @Override public int getRowCount()    { return sales.size(); }
    @Override public int getColumnCount() { return COLUMNS.length; }
    @Override public String getColumnName(int column) { return COLUMNS[column]; }
    @Override public boolean isCellEditable(int rowIndex, int columnIndex) { return false; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        SimSale s = sales.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> rowIndex + 1;
            case 1 -> Validators.formatDate(s.date());
            case 2 -> s.fullName();
            case 3 -> s.phone();
            case 4 -> s.tariff();
            case 5 -> s.price();
            case 6 -> s.passportSeries() + " " + s.passportNumber();
            default -> "";
        };
    }
}
