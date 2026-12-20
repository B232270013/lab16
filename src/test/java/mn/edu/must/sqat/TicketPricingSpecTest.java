package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Specification-based cases T1-T67 from test-design.md. */
class TicketPricingSpecTest {

    private final TicketPricing tp = new TicketPricing();

    @ParameterizedTest(name = "age={0}, expected={1}")
    @CsvSource({
        "0, 0", "1, 0", "4, 0", "5, 0", "6, 5000", "7, 5000",
        "16, 5000", "17, 5000", "18, 10000", "19, 10000",
        "63, 10000", "64, 10000", "65, 4000", "66, 4000", "119, 4000", "120, 4000"
    })
    void basePriceAtBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age));
    }

    @ParameterizedTest(name = "invalid age={0}")
    @CsvSource({"-2147483648", "-1", "121", "122", "2147483647"})
    void basePriceRejectsInvalidAge(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    @ParameterizedTest(name = "age={0}, weekend={1}, group={2}, expected={3}")
    @CsvSource({
        "3, false, 9, 0", "3, false, 10, 0", "3, true, 9, 0", "3, true, 10, 0",
        "12, false, 9, 5000", "12, false, 10, 4250", "12, true, 9, 6000", "12, true, 10, 5100",
        "30, false, 9, 10000", "30, false, 10, 8500", "30, true, 9, 12000", "30, true, 10, 10200",
        "70, false, 9, 4000", "70, false, 10, 3400", "70, true, 9, 4800", "70, true, 10, 4080"
    })
    void finalPriceAcrossPartitions(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize));
    }

    @ParameterizedTest(name = "group={0}, expected={1}")
    @CsvSource({"1, 10000", "2, 10000", "8, 10000", "11, 8500", "2147483647, 8500"})
    void finalPriceAtGroupBoundaries(int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(30, false, groupSize));
    }

    @ParameterizedTest(name = "invalid group={0}, weekend={1}")
    @CsvSource({
        "-2147483648, false", "-2147483648, true", "-1, false", "-1, true", "0, false", "0, true"
    })
    void finalPriceRejectsInvalidGroup(int groupSize, boolean weekend) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, weekend, groupSize));
    }

    @ParameterizedTest(name = "invalid age={0}, weekend={1}")
    @CsvSource({
        "-2147483648, false", "-2147483648, true", "-1, false", "-1, true",
        "121, false", "121, true", "122, false", "122, true", "2147483647, false", "2147483647, true"
    })
    void finalPriceRejectsInvalidAge(int age, boolean weekend) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(age, weekend, 10));
    }

    @ParameterizedTest(name = "age={0}, weekend=true, group=10, expected={1}")
    @CsvSource({"0, 0", "5, 0", "6, 5100", "17, 5100", "18, 10200", "64, 10200", "65, 4080", "120, 4080"})
    void finalPriceAtAgeBoundaries(int age, int expected) {
        assertEquals(expected, tp.finalPrice(age, true, 10));
    }

    @Test
    void finalPriceRejectsBothInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(-1, true, 0));
    }
}
