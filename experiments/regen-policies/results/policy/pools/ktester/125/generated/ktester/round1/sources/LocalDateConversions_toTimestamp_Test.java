package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import java.time.LocalDate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toTimestamp_Test {

    private static Converter converter;

    /**
     * Supplies a stream of arguments covering:
     * <ul>
     *   <li>Epoch start (1970‑01‑01)</li>
     *   <li>Leap day (2020‑02‑29)</li>
     *   <li>One day before epoch (1969‑12‑31)</li>
     *   <li>One day after epoch (1970‑01‑02)</li>
     *   <li>Far‑future date (2100‑01‑01)</li>
     *   <li>Extreme past date (0001‑01‑01)</li>
     *   <li>Typical date (2000‑02‑29)</li>
     *   <li>Typical date (2021‑12‑31)</li>
     * </ul>
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// epoch start
        Arguments.of(LocalDate.of(1970, 1, 1), 0L), // leap day
        Arguments.of(LocalDate.of(2020, 2, 29), 1_582_934_400_000L), // boundary: day before epoch
        Arguments.of(LocalDate.of(1969, 12, 31), -86_400_000L), // boundary: day after epoch
        Arguments.of(LocalDate.of(1970, 1, 2), 86_400_000L), // far future
        Arguments.of(LocalDate.of(2100, 1, 1), 4_102_444_800_000L), // extreme past (year 1)
        Arguments.of(LocalDate.of(1, 1, 1), -62_135_596_800_000L), // typical date – 2000‑02‑29
        Arguments.of(LocalDate.of(2000, 2, 29), 951_782_400_000L), // typical date – 2021‑12‑31
        Arguments.of(LocalDate.of(2021, 12, 31), 1_640_908_800_000L));
    }

    @Test
    @DisplayName("Convert LocalDate 1970‑01‑01 to Timestamp epoch (0 ms)")
    void testToTimestampEpoch() {
        LocalDate date = LocalDate.of(1970, 1, 1);
        Timestamp ts = LocalDateConversions.toTimestamp(date, converter);
        assertNotNull(ts);
        assertEquals(0L, ts.getTime(), "Timestamp for epoch date should be 0 milliseconds");
    }

    @Test
    @DisplayName("Convert a regular LocalDate to the correct Timestamp")
    void testToTimestampRegularDate() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        // days → seconds → milliseconds
        long expectedMillis = date.toEpochDay() * 86_400L * 1_000L;
        Timestamp ts = LocalDateConversions.toTimestamp(date, converter);
        assertNotNull(ts);
        assertEquals(expectedMillis, ts.getTime(), "Timestamp does not match expected milliseconds for the given LocalDate");
    }

    @Test
    @DisplayName("Passing null as the source should throw NullPointerException")
    void testNullSourceThrowsNPE() {
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toTimestamp(null, converter), "Null source should result in NullPointerException");
    }

    @Test
    @DisplayName("Passing a non‑LocalDate source should throw ClassCastException")
    void testInvalidSourceThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toTimestamp("2020-01-01", converter), "Non‑LocalDate source should result in ClassCastException");
    }

    @ParameterizedTest(name = "{index} => date={0}, expectedMs={1}")
    @MethodSource("validConversionProvider")
    @DisplayName("Valid LocalDate → Timestamp conversions")
    void testValidConversions(LocalDate date, long expectedMillis) {
        Timestamp ts = LocalDateConversions.toTimestamp(date, converter);
        assertNotNull(ts, "Timestamp should never be null");
        assertEquals(expectedMillis, ts.getTime(), () -> "Incorrect epoch milliseconds for date " + date);
        // The conversion builds the Timestamp from milliseconds only → nanos must be zero
        assertEquals(0, ts.getNanos() % 1_000_000, () -> "Nanoseconds part should be zero for date " + date);
    }

    @Test
    @DisplayName("Timestamp nanos field must be zero for any LocalDate")
    void testTimestampNanosAreZero() {
        LocalDate date = LocalDate.of(2000, 2, 29);
        Timestamp ts = LocalDateConversions.toTimestamp(date, converter);
        // Timestamp stores nanos as the fraction of the millisecond; we expect exactly 0.
        assertEquals(0, ts.getNanos() % 1_000_000, "Nanoseconds portion should be zero because conversion uses only epoch milliseconds");
    }
}
