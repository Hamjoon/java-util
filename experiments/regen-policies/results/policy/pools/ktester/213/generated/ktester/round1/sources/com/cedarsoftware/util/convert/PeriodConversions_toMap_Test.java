package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Period;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.LinkedHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PeriodConversions_toMap_Test {

    /**
     * Mocked {@link Converter} – the method under test should never call it.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Sample period used by the tests.
     */
    private Period samplePeriod;

    /**
     * Minimal implementation of {@link Converter} used only to satisfy the
     * method signature in test cases where a concrete instance is needed.
     */
//     private static class DummyConverter extends Converter {
        // No behaviour – the PeriodConversions.toMap implementation never calls any method.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a deterministic Period instance for the non‑parameterised tests.
        // P1Y2M15D
        samplePeriod = Period.of(1, 2, 15);
        // Mockito initialises @Mock fields automatically.
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the mock converter was never interacted with.
        verifyNoInteractions(mockConverter);
    }

    /**
     * Provides normal and boundary test data.
     *
     * Each {@link Arguments} contains:
     *   1. the {@link Period} to convert,
     *   2. the expected ISO‑8601 string,
     *   3. a flag indicating whether the returned map must be an instance of {@link LinkedHashMap}.
     */
    private static Stream<Arguments> periodProvider() {
        return Stream.of(// ---- Normal Cases -------------------------------------------------
        Arguments.of(Period.of(1, 2, 3), "P1Y2M3D", true), Arguments.of(Period.ZERO, "P0D", true), Arguments.of(Period.of(-1, -2, -3), "P-1Y-2M-3D", true), // ---- Additional Normal Cases --------------------------------------
        Arguments.of(Period.ofYears(5), "P5Y", true), Arguments.of(Period.ofMonths(7), "P7M", true), Arguments.of(Period.ofDays(9), "P9D", true), Arguments.of(Period.of(1, -2, 3), "P1Y-2M3D", true), Arguments.of(Period.of(Integer.MAX_VALUE, 0, 0), "P2147483647Y", true), // ---- Boundary Cases -----------------------------------------------
        Arguments.of(Period.of(0, 5, 0), "P5M", true), Arguments.of(Period.of(0, 0, -10), "P-10D", true));
    }

    @Test
    void toMap_ShouldReturnMapContainingPeriodKeyAndStringValue() {
        // GIVEN
        // (samplePeriod and mockConverter are already prepared by @BeforeEach)
        // WHEN
        Map<String, Object> result = PeriodConversions.toMap(samplePeriod, mockConverter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        // The key is defined in MapConversions; use the public constant for safety.
        assertTrue(result.containsKey(MapConversions.PERIOD), "Map should contain the key defined by MapConversions.PERIOD");
        assertEquals(samplePeriod.toString(), result.get(MapConversions.PERIOD), "Map value must be the ISO‑8601 string representation of the Period");
        // The map should contain exactly one entry.
        assertEquals(1, result.size(), "Map should contain only the period entry");
    }

    @Test
    void toMap_ShouldThrowClassCastExceptionWhenSourceIsNotAPeriod() {
        // GIVEN
        Object notAPeriod = "Not a Period";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> PeriodConversions.toMap(notAPeriod, mockConverter), "Providing a non‑Period source should result in a ClassCastException");
    }

    @Test
    void toMap_ShouldThrowNullPointerExceptionWhenSourceIsNull() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> PeriodConversions.toMap(nullSource, mockConverter), "Providing a null source should result in a NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] Period {0} → expected map value \"{1}\"")
    @MethodSource("periodProvider")
    void toMap_ShouldConvertVariousPeriodsCorrectly(Period period, String expectedString, boolean expectLinkedHashMap) {
        // GIVEN
        // (period is supplied by the method source, mockConverter is injected by Mockito)
        // WHEN
        Map<String, Object> result = PeriodConversions.toMap(period, mockConverter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map must contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.PERIOD), "Map should contain the key defined by MapConversions.PERIOD");
        assertEquals(expectedString, result.get(MapConversions.PERIOD), "Map value must match the ISO‑8601 string representation of the Period");
        if (expectLinkedHashMap) {
            assertTrue(result instanceof LinkedHashMap, "Resulting map should be an instance of LinkedHashMap");
        }
    }

    @Test
    void toMap_ShouldReturnDistinctMapInstancesOnSuccessiveCalls() {
        // GIVEN
        Period period = Period.of(1, 2, 3);
        // WHEN
        Map<String, Object> first = PeriodConversions.toMap(period, mockConverter);
        Map<String, Object> second = PeriodConversions.toMap(period, mockConverter);
        // THEN
        assertNotSame(first, second, "Each call must return a new map instance (no shared mutable state)");
        // Also verify both maps contain the correct entry.
        assertEquals("P1Y2M3D", first.get(MapConversions.PERIOD));
        assertEquals("P1Y2M3D", second.get(MapConversions.PERIOD));
    }
}