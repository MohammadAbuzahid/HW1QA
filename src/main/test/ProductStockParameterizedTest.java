package main.test;

import main.java.ProductStock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("ProductStock Parameterized Tests")
class ProductStockParameterizedTest {

    private ProductStock stock;

    @BeforeEach
    void setUp() {
        stock = new ProductStock("P-Param", 0, 5, 100);
    }

    @ParameterizedTest(name = "addStock({0}) should set availableQuantity to {0}")
    @ValueSource(ints = {1, 10, 50})
    @Tag("regression")
    @DisplayName("addStock with different valid amounts")
    void addStock_withDifferentAmounts_shouldIncreaseStock(int amount) {
        stock.addStock(amount);
        assertEquals(amount, stock.getAvailableQuantity());
    }
}
