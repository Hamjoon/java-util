package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toTimestamp_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    mockConverter;

    /**
     * Provides a set of {@link LocalDate} instances together with the
     * expected epoch‑millisecond value for the resulting {@link Timestamp}.
     *
     * <p>Values are taken directly from the supplied JSON test cases.</p>
     */
    private static Stream<Arguments> validDateProvider() {
        return Stream.of(// Epoch start – should produce 0 ms
        Arguments.of(LocalDate.of(1970, 1, 1), 0L, "Epoch start date should produce a zero‑millisecond Timestamp"), // One day after epoch – 86,400,000 ms
        Arguments.of(LocalDate.of(1970, 1, 2), 86_400_000L, "One day after epoch should yield 86,400,000 ms"), // One day before epoch – -86,400,000 ms
        Arguments.of(LocalDate.of(1969, 12, 31), -86_400_000L, "One day before epoch should produce a negative millisecond value"), // Leap day 2000‑02‑29 – pre‑computed value
        Arguments.of(LocalDate.of(2000, 2, 29), 951_782_400_000L, "Leap‑day conversion should match the expected epoch milliseconds"), // Random historic date
        Arguments.of(LocalDate.of(1985, 10, 26), 500_400_000_000L, "Random historic date conversion should be correct"));
    }

    @Test
    void toTimestamp_givenEpochStart_returnsZeroTimestamp() {
        // GIVEN
        LocalDate epochStart = LocalDate.of(1970, 1, 1);
        // (0 epoch days * 86400) * 1000
        long expectedMillis = 0L;
        // WHEN
        Timestamp result = LocalDateConversions.toTimestamp(epochStart, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "Timestamp for 1970‑01‑01 should be zero milliseconds since epoch");
    }

    @Test
    void toTimestamp_givenTypicalDate_returnsCorrectTimestamp() {
        // GIVEN
        LocalDate date = LocalDate.of(2023, 1, 1);
        // days → seconds → millis
        long expectedMillis = date.toEpochDay() * 86_400L * 1_000L;
        // WHEN
        Timestamp result = LocalDateConversions.toTimestamp(date, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTime(), "Timestamp does not match expected milliseconds for " + date);
    }

    @Test
    void toTimestamp_givenNull_throwsNullPointerException() {
        // GIVEN
        LocalDate nullDate = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toTimestamp(nullDate, mockConverter), "Calling toTimestamp with a null LocalDate should throw NPE");
    }

    @Test
    void toTimestamp_givenWrongType_throwsClassCastException() {
        // GIVEN
        String notALocalDate = "2023-01-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toTimestamp(notALocalDate, mockConverter), "Calling toTimestamp with a non‑LocalDate should throw CCE");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validDateProvider")
    void toTimestamp_validDates_returnsExpectedTimestamp(LocalDate input, long expectedMillis, String description) {
        // WHEN
        Timestamp result = LocalDateConversions.toTimestamp(input, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Timestamp must not be null");
        assertEquals(expectedMillis, result.getTime(), () -> "Timestamp milliseconds mismatch for input " + input + ": " + description);
    }

    @Test
    void toTimestamp_givenString_throwsClassCastException() {
        // GIVEN
        String notALocalDate = "2020-01-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toTimestamp(notALocalDate, mockConverter), "Passing a String should cause a ClassCastException");
    }

    @Test
    void toTimestamp_givenLocalDateTime_throwsClassCastException() {
        // GIVEN
        Object notALocalDate = java.time.LocalDateTime.now();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toTimestamp(notALocalDate, mockConverter), "Providing a LocalDateTime (not a LocalDate) should trigger a ClassCastException");
    }
}
