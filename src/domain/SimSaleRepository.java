package domain;

import java.util.List;

public interface SimSaleRepository {
    void save(SimSale sale);
    void delete(SimSale sale);
    List<SimSale> findAll();
    boolean existsByPhone(String phone);
}
