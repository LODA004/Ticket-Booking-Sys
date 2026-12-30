package booking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static booking.CustomerType.*;
import static org.junit.jupiter.api.Assertions.*;

class DiscountCalculatorTest {
    private final DiscountCalculator calculator = new DiscountCalculator();

    @ParameterizedTest(name = "{0}: {1}, {2}, newsletter={3} -> {4}%")
    @MethodSource("feasibleRows")
    void calculatesExpectedDiscountForPairwiseCases(String row, CustomerType type,
                                                     int orders, boolean subscribed, int expected) {
        assertEquals(expected, calculator.calculate(type, orders, subscribed), row);
    }

    static Stream<Arguments> feasibleRows() {
        return Stream.of(
            Arguments.of("P1", NEW, 0, false, 5),
            Arguments.of("P2", NEW, 9, true, 7),
            Arguments.of("P3", REGULAR, 9, false, 8),
            Arguments.of("P4", REGULAR, 10, true, 15),
            Arguments.of("P5", PREMIUM, 0, true, 12),
            Arguments.of("P6", PREMIUM, 10, false, 15)
        );
    }

    @Test
    void rejectsNegativeOrderCount() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(REGULAR, -1, false));
    }

    @Test
    void rejectsNullCustomerType() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(null, 0, false));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void rejectsInfeasibleNewLoyalCustomer(boolean subscribed) {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(NEW, 10, subscribed));
    }

    @Test
    void capsRawSeventeenPercentAtFifteen() {
        assertEquals(15, calculator.calculate(PREMIUM, 10, true));
    }
}
