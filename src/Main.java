import application.SimShopModel;
import infrastructure.InMemorySimSaleRepository;
import ui.SimShopWindow;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimShopModel model = new SimShopModel(new InMemorySimSaleRepository());
            new SimShopWindow(model).setVisible(true);
        });
    }
}
