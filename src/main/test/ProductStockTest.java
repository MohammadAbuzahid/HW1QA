package main.test;

import main.java.ProductStock;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ProductStock Core Tests")
class ProductStockTest {

    private ProductStock stock;

    @BeforeAll
    static void beforeAll() {
        System.out.println(">>> Starting ProductStock test suite");
    }

    @AfterAll
    static void afterAll() {
        System.out.println(">>> Finished ProductStock test suite");
    }

    @BeforeEach
    void setUp() {
        // initialStock = 50, reorderThreshold = 10, maxCapacity = 100
        stock = new ProductStock("P-1", 50, 10, 100);
        System.out.println("---- New test, ProductStock initialized");
    }

    @AfterEach
    void tearDown() {
        System.out.println("---- Test finished");
    }

    @Test
    @Tag("sanity")
    @DisplayName("Constructor: valid parameters should initialize fields correctly")
    void constructor_validParameters_shouldInitializeFields() {
        ProductStock p = new ProductStock("P-123", 20, 5, 50);

        assertAll("Constructor fields",
                () -> assertEquals("P-123", p.getProductId()),
                () -> assertEquals(20, p.getAvailableQuantity()),
                () -> assertEquals(0, p.getReservedQuantity()),
                () -> assertEquals(5, p.getReorderThreshold()),
                () -> assertEquals(50, p.getMaxCapacity())
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("Constructor: negative initial stock should throw exception")
    void constructor_negativeInitialStock_shouldThrowException() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("X", -1, 5, 50));
    }

    @Test
    @DisplayName("Constructor: negative reorder threshold should throw exception")
    void constructor_negativeReorderThreshold_shouldThrowException() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("X", 10, -1, 50));
    }

    @Test
    @DisplayName("Constructor: maxCapacity < initialStock should throw exception")
    void constructor_maxCapacityLessThanInitialStock_shouldThrowException() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("X", 20, 5, 10));
    }

    @Test
    @DisplayName("Constructor: null or empty productId should throw exception")
    void constructor_nullOrEmptyProductId_shouldThrowException() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ProductStock(null, 10, 2, 20)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ProductStock("", 10, 2, 20))
        );
    }

    @Nested
    @DisplayName("When stock is freshly initialized with 50 units")
    class WhenInitialized {

        @Test
        @DisplayName("addStock: valid amount within capacity should increase available")
        void addStock_validAmountWithinCapacity_shouldIncreaseAvailableQuantity() {
            stock.addStock(10);
            assertEquals(60, stock.getAvailableQuantity());
            assertEquals(0, stock.getReservedQuantity());
        }

        @Test
        @DisplayName("addStock: fill to max capacity (boundary case)")
        void addStock_fillToExactlyMaxCapacity_boundaryCase() {
            stock.addStock(50); // 50 + 50 = 100
            assertEquals(100, stock.getAvailableQuantity());
        }

        @Test
        @DisplayName("addStock: negative amount should throw exception")
        void addStock_negativeAmount_shouldThrowException() {
            assertThrows(IllegalArgumentException.class,
                    () -> stock.addStock(-5));
        }

        @Test
        @DisplayName("addStock: exceed maxCapacity should throw exception")
        void addStock_exceedMaxCapacity_shouldThrowException() {
            assertThrows(IllegalArgumentException.class,
                    () -> stock.addStock(51)); // 50 + 51 > 100
        }

        @Test
        @DisplayName("reserve: valid amount should move from available to reserved")
        void reserve_validAmount_shouldMoveFromAvailableToReserved() {
            stock.reserve(10);
            assertEquals(40, stock.getAvailableQuantity());
            assertEquals(10, stock.getReservedQuantity());
        }

        @Test
        @DisplayName("reserve: more than available should throw exception")
        void reserve_moreThanAvailable_shouldThrowException() {
            assertThrows(IllegalArgumentException.class,
                    () -> stock.reserve(60));
        }

        @Test
        @DisplayName("releaseReservation: valid amount should return to available")
        void releaseReservation_validAmount_shouldReturnToAvailable() {
            stock.reserve(20);          // avail 30, res 20
            stock.releaseReservation(5); // avail 35, res 15

            assertEquals(35, stock.getAvailableQuantity());
            assertEquals(15, stock.getReservedQuantity());
        }

        @Test
        @DisplayName("releaseReservation: more than reserved should throw exception")
        void releaseReservation_moreThanReserved_shouldThrowException() {
            stock.reserve(10);
            assertThrows(IllegalArgumentException.class,
                    () -> stock.releaseReservation(20));
        }

        @Test
        @Timeout(1)
        @DisplayName("shipReserved: valid amount should decrease reserved only (with timeout)")
        void shipReserved_validAmount_shouldDecreaseReservedOnly() {
            stock.reserve(20);
            stock.shipReserved(5);

            assertEquals(15, stock.getReservedQuantity());
            assertEquals(30, stock.getAvailableQuantity());
        }

        @Test
        @DisplayName("shipReserved: more than reserved should throw exception")
        void shipReserved_moreThanReserved_shouldThrowException() {
            stock.reserve(5);
            assertThrows(IllegalArgumentException.class,
                    () -> stock.shipReserved(10));
        }

        @Test
        @DisplayName("removeDamaged: valid amount should decrease available")
        void removeDamaged_validAmount_shouldDecreaseAvailable() {
            stock.removeDamaged(10);
            assertEquals(40, stock.getAvailableQuantity());
        }

        @Test
        @DisplayName("removeDamaged: more than available should throw exception")
        void removeDamaged_moreThanAvailable_shouldThrowException() {
            assertThrows(IllegalArgumentException.class,
                    () -> stock.removeDamaged(60));
        }

        @Test
        @DisplayName("isReorderNeeded: true when available <= threshold")
        void isReorderNeeded_trueWhenAvailableBelowOrEqualThreshold() {
            stock.removeDamaged(45); // avail = 5, threshold = 10
            assertTrue(stock.isReorderNeeded());
        }

        @Test
        @DisplayName("isReorderNeeded: false when available > threshold")
        void isReorderNeeded_falseWhenAboveThreshold() {
            stock.removeDamaged(30); // avail = 20
            assertFalse(stock.isReorderNeeded());
        }

        @Test
        @DisplayName("updateReorderThreshold: valid value should update")
        void updateReorderThreshold_validValueWithinCapacity_shouldUpdate() {
            stock.updateReorderThreshold(15);
            assertEquals(15, stock.getReorderThreshold());
        }

        @Test
        @DisplayName("updateMaxCapacity: increase capacity is allowed")
        void updateMaxCapacity_increaseCapacity_valid() {
            stock.updateMaxCapacity(150);
            assertEquals(150, stock.getMaxCapacity());
        }

        @Test
        @DisplayName("updateMaxCapacity: too small should throw exception")
        void updateMaxCapacity_tooSmall_shouldThrowException() {
            assertThrows(IllegalArgumentException.class,
                    () -> stock.updateMaxCapacity(5)); // أقل من threshold & stock
        }
    }

    @Test
    @Disabled("Future feature: auto-redistribute stock across warehouses")
    @DisplayName("Future feature (disabled): auto-redistribute stock")
    void futureFeature_autoRedistributeStock_notImplementedYet() {
        fail("Not implemented yet");
    }
}
