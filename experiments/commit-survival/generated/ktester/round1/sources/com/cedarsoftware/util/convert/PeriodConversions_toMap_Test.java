package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Period;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PeriodConversions_toMap_Test {

    /**
     * The {@link Converter} instance required by the method under test. It is not used inside the method,
     *  but we provide a mock to satisfy the signature.
     */
    @Mock
    private Converter converter;

    /**
     * Mocked {@link Converter} – not used by the method under test.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Minimal dummy implementation of {@link Converter}. The real {@code Converter}
     * interface is not needed for the tests because {@code PeriodConversions.toMap}
     * ignores the argument entirely.
     */
//     private static class DummyConverter extends Converter {
        // No additional behaviour required for the purpose of these tests.
    }

    /**
     * Normal, zero and negative periods.
     */
    private static Stream<Arguments> normalCases() {
        return Stream.of(// Standard positive values
        Arguments.of(Period.of(1, 2, 3), null, Map.of(MapConversions.YEARS, 1, MapConversions.MONTHS, 2, MapConversions.DAYS, 3), "Standard period with positive values – verifies that the map contains the correct year, month and day entries."), // All zeros
        Arguments.of(Period.of(0, 0, 0), null, Map.of(MapConversions.YEARS, 0, MapConversions.MONTHS, 0, MapConversions.DAYS, 0), "Zero‑length period – ensures that zero values are stored correctly and no special handling is required."), // Negative components
        Arguments.of(Period.of(-5, -10, -15), null, Map.of(MapConversions.YEARS, -5, MapConversions.MONTHS, -10, MapConversions.DAYS, -15), "Period with negative components – checks that negative values are preserved in the resulting map."));
    }

    /**
     * Edge cases involving extreme or unusual values.
     */
    private static Stream<Arguments> edgeCases() {
        return Stream.of(// Max int values – should be stored without overflow
        Arguments.of(Period.of(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE), null, Map.of(MapConversions.YEARS, Integer.MAX_VALUE, MapConversions.MONTHS, Integer.MAX_VALUE, MapConversions.DAYS, Integer.MAX_VALUE), "Maximum int values for each component verify that the method correctly stores large numbers without overflow."), // 12 months (full year expressed as months) – no normalization performed
        Arguments.of(Period.of(0, 12, 0), null, Map.of(MapConversions.YEARS, 0, MapConversions.MONTHS, 12, MapConversions.DAYS, 0), "A period with a full year expressed as months (12) ensures months are stored as‑is, not normalized."), // Day‑only period
        Arguments.of(Period.of(0, 0, 31), null, Map.of(MapConversions.YEARS, 0, MapConversions.MONTHS, 0, MapConversions.DAYS, 31), "Testing a period that contains only days verifies correct handling of day‑only values."), // Convenience factory: ofYears
        Arguments.of(Period.ofYears(5), null, Map.of(MapConversions.YEARS, 5, MapConversions.MONTHS, 0, MapConversions.DAYS, 0), "Using the convenience factory {@code Period.ofYears} checks that months and days default to zero."), // Negative month via ofMonths
        Arguments.of(Period.ofMonths(-3), null, Map.of(MapConversions.YEARS, 0, MapConversions.MONTHS, -3, MapConversions.DAYS, 0), "A period created with a negative month value ensures negative components are preserved."));
    }

    /**
     * Cases where a non‑null {@link Converter} is supplied – the method should ignore it.
     */
    private static Stream<Arguments> converterIgnoredCases() {
        // Create a real Converter instance using an anonymous concrete ConverterOptions implementation.
        Converter nonNullConverter = new Converter(new ConverterOptions() {
        });
        return Stream.of(Arguments.of(Period.of(10, 0, 0), nonNullConverter, Map.of(MapConversions.YEARS, 10, MapConversions.MONTHS, 0, MapConversions.DAYS, 0), "Even when a non‑null Converter is supplied, the method ignores it; the resulting map must contain the period components unchanged."));
    }

    /**
     * Cases that are expected to throw an exception.
     */
    private static Stream<Arguments> exceptionCases() {
        return Stream.of(// Null `from` argument – cast to Period triggers NPE
        Arguments.of(null, null, NullPointerException.class, "Passing a null `from` argument should cause a NullPointerException because the method casts the value to Period without a null‑check."), // Wrong type – ClassCastException expected
        Arguments.of("not a period", null, ClassCastException.class, "Providing an object that is not a java.time.Period triggers a ClassCastException when the method attempts the cast."));
    }

    @Test
    void toMap_returnsMapWithCorrectKeysAndValues() {
        // GIVEN
        int years = 5;
        int months = 3;
        int days = 12;
        Period period = Period.of(years, months, days);
        // WHEN
        Map<String, Object> result = PeriodConversions.toMap(period, converter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(3, result.size(), "Map should contain exactly three entries");
        // The keys are defined in {@link MapConversions}
        assertEquals(years, result.get(MapConversions.YEARS), "Years value is incorrect");
        assertEquals(months, result.get(MapConversions.MONTHS), "Months value is incorrect");
        assertEquals(days, result.get(MapConversions.DAYS), "Days value is incorrect");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("normalCases")
    void toMap_normalCases(Period period, Converter conv, Map<String, Object> expected, String description) {
        // WHEN
        Map<String, Object> result = PeriodConversions.toMap(period, conv);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(3, result.size(), "Map should contain exactly three entries");
        assertEquals(expected.get(MapConversions.YEARS), result.get(MapConversions.YEARS), "Years value mismatch");
        assertEquals(expected.get(MapConversions.MONTHS), result.get(MapConversions.MONTHS), "Months value mismatch");
        assertEquals(expected.get(MapConversions.DAYS), result.get(MapConversions.DAYS), "Days value mismatch");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("edgeCases")
    void toMap_edgeCases(Period period, Converter conv, Map<String, Object> expected, String description) {
        // WHEN
        Map<String, Object> result = PeriodConversions.toMap(period, conv);
        // THEN – same assertions as normal cases
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(expected.get(MapConversions.YEARS), result.get(MapConversions.YEARS));
        assertEquals(expected.get(MapConversions.MONTHS), result.get(MapConversions.MONTHS));
        assertEquals(expected.get(MapConversions.DAYS), result.get(MapConversions.DAYS));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("converterIgnoredCases")
    void toMap_converterIgnored(Period period, Converter conv, Map<String, Object> expected, String description) {
        // WHEN
        Map<String, Object> result = PeriodConversions.toMap(period, conv);
        // THEN – verify map content is unaffected by the non‑null converter
        assertNotNull(result);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("exceptionCases")
    void toMap_exceptionCases(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> PeriodConversions.toMap(from, conv), description);
    }
}