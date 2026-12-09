package infrastructure;

import domain.SimSale;
import domain.SimSaleRepository;

import java.util.ArrayList;
import java.util.List;

public class InMemorySimSaleRepository implements SimSaleRepository {
    private final List<SimSale> sales = new ArrayList<>();

    @Override public void save(SimSale sale)   { sales.add(sale); }
    @Override public void delete(SimSale sale) { sales.remove(sale); }
    @Override public List<SimSale> findAll()   { return List.copyOf(sales); }

    @Override
    public boolean existsByPhone(String phone) {
        return sales.stream().anyMatch(s -> s.phone().equals(phone));
    }
}