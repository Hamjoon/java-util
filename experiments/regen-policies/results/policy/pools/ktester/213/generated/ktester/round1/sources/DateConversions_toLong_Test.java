package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.util.Date;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class DateConversions_toLong_Test {

    @Mock
    private Converter // Converter is not used by the method but required for the signature
    mockConverter;

    private static Stream<Arguments> validDateProvider() {
        return Stream.of(arguments("Epoch (0 ms) → 0L", new Date(0L), 0L), arguments("Known timestamp 2021‑06‑01T12:00:00Z → 1622548800000L", new Date(1622548800000L), 1622548800000L), arguments("java.sql.Timestamp subclass → 123456789L", new Timestamp(123456789L), 123456789L));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(arguments("One millisecond before epoch → -1L", new Date(-1L), -1L), arguments("Long.MAX_VALUE milliseconds → Long.MAX_VALUE", new Date(Long.MAX_VALUE), Long.MAX_VALUE), arguments("Long.MIN_VALUE milliseconds → Long.MIN_VALUE", new Date(Long.MIN_VALUE), Long.MIN_VALUE));
    }

    @Test
    void toLong_returnsCorrectEpochMillis_forDate() {
        // GIVEN
        // 2021‑06‑01T00:00:00Z
        long expectedMillis = 1_622_548_800_000L;
        Date date = new Date(expectedMillis);
        // WHEN
        long actual = DateConversions.toLong(date, mockConverter);
        // THEN
        assertEquals(expectedMillis, actual, "toLong should return the exact millisecond value of the supplied Date");
    }

    @Test
    void toLong_throwsClassCastException_whenSourceIsNotDate() {
        assertThrows(ClassCastException.class, () -> DateConversions.toLong("2021-01-01", mockConverter), "Expected ClassCastException for a String source");
        assertThrows(ClassCastException.class, () -> DateConversions.toLong(Integer.valueOf(42), mockConverter), "Expected ClassCastException for an Integer source");
    }

    @Test
    void toLong_throwsNullPointerException_whenSourceIsNull() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toLong(nullSource, mockConverter), "toLong should throw NullPointerException when the source is null");
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for normal Date/Timestamp conversions
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validDateProvider")
    void toLong_returnsExpectedValue_forValidDates(String description, Object from, long expected) {
        // WHEN
        // converter is ignored
        long actual = DateConversions.toLong(from, null);
        // THEN
        assertEquals(expected, actual, description);
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for edge‑case timestamps
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeCaseProvider")
    void toLong_handlesEdgeCases(String description, Date from, long expected) {
        long actual = DateConversions.toLong(from, mockConverter);
        assertEquals(expected, actual, description);
    }

    /* -------------------------------------------------------------
     *  Converter argument handling – method should ignore it
     * ------------------------------------------------------------- */
    @Test
    void toLong_ignoresNonNullConverter_andReturnsDateMillis() {
        // GIVEN
        Date date = new Date(123456L);
        // WHEN
        long result = DateConversions.toLong(date, mockConverter);
        // THEN
        assertEquals(123456L, result, "Converter should be ignored and the Date's millis returned");
    }

    /* -------------------------------------------------------------
     *  Subclass of Date that overrides getTime()
     * ------------------------------------------------------------- */
    @Test
    void toLong_usesOverriddenGetTime_inDateSubclass() {
        // GIVEN: anonymous subclass overriding getTime()
        Date customDate = new Date(0L) {

            @Override
            public long getTime() {
                return 999L;
            }
        };
        // WHEN
        long result = DateConversions.toLong(customDate, mockConverter);
        // THEN
        assertEquals(999L, result, "Should use the overridden getTime() value");
    }

    @Test
    void toLong_propagatesException_fromOverriddenGetTime() {
        // GIVEN: subclass whose getTime() throws
        Date explodingDate = new Date(0L) {

            @Override
            public long getTime() {
                throw new IllegalStateException("boom");
            }
        };
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> DateConversions.toLong(explodingDate, mockConverter), "Exception from overridden getTime() should propagate");
        assertEquals("boom", ex.getMessage());
    }
}
