package ui;

import application.SimShopModel;
import application.SimShopObserver;
import domain.SimSale;

import java.util.List;

public class SimShopPresenter implements SimShopListener, SimShopObserver {

    private final SimShopView view;
    private final SimShopModel model;

    public SimShopPresenter(SimShopView view, SimShopModel model) {
        this.view = view;
        this.model = model;
        model.addObserver(this);
    }

    public void initialize() {
        refreshAll();
    }

    @Override public void onDataChanged()      { refreshAll(); }
    @Override public void onFilterChanged()    { refreshAll(); }
    @Override public void onPeriodChanged()    { refreshPeriodCard(); }
    @Override public void onStatTariffChanged(){ refreshTariffCard(); }

    @Override
    public void onAdd() {
        try {
            String[] v = view.formValues();
            String tariff = view.formTariff();
            String error = model.tryAdd(v[0], v[1], v[2], v[3], v[4], v[5], tariff);
            if (error != null) {
                view.showError(error);
            } else {
                view.clearError();
                view.clearForm();
            }
        } catch (RuntimeException ex) {
            view.showError("Ошибка: " + ex.getMessage());
        }
    }

    private List<SimSale> currentFiltered() {
        return model.filtered(view.filterTariff(), view.filterName());
    }

    private void refreshAll() {
        List<SimSale> filtered = currentFiltered();

        view.showTable(filtered);

        int revenue = model.revenue(filtered);
        String avg  = model.average(filtered);
        view.showStatus(filtered.size(), model.all().size(), revenue, avg);

        view.showPeriodCount(model.countPeriod(filtered, view.statPeriod()));
        view.showTariffRevenue(model.revenueByTariff(filtered, view.statTariff()));
        view.showTop3(model.top3(filtered));
        view.showUnique(model.uniqueClients(filtered));
    }

    private void refreshPeriodCard() {
        List<SimSale> filtered = currentFiltered();
        view.showPeriodCount(model.countPeriod(filtered, view.statPeriod()));
    }

    private void refreshTariffCard() {
        List<SimSale> filtered = currentFiltered();
        view.showTariffRevenue(model.revenueByTariff(filtered, view.statTariff()));
    }
}
