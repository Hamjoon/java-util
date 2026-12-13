package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.Calendar;
import java.util.TimeZone;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toCalendar_Test {

    private Converter converter;

    private static class ValidCase {

        final BigInteger from;

        final long expectedMillis;

        final TimeZone timeZone;

        final String description;

        ValidCase(BigInteger from, long expectedMillis, TimeZone timeZone, String description) {
            this.from = from;
            this.expectedMillis = expectedMillis;
            this.timeZone = timeZone;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Force the JVM default time‑zone to UTC so that a plain Converter (which
        // uses the default zone when no explicit option is supplied) behaves
        // deterministically for the tests that rely on UTC.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    static Stream<ValidCase> validCasesProvider() {
        return Stream.of(// Positive nanos less than one millisecond (1,500,000 ns → 1 ms)
        new ValidCase(new BigInteger("1500000"), 1L, TimeZone.getTimeZone("UTC"), "1.5 ms should be truncated to 1 ms"), // Positive nanos exactly one millisecond (2,000,000 ns → 2 ms)
        new ValidCase(new BigInteger("2000000"), 2L, TimeZone.getTimeZone("UTC"), "2 ms exact conversion"), // Positive large nanos (Long.MAX_VALUE+1 nanoseconds)
        new ValidCase(new BigInteger("9223372036854775808"), 9223372036854L, TimeZone.getTimeZone("UTC"), "Long.MAX_VALUE+1 ns still fits into long after division"), // Negative epoch nanos (-2,500,000 ns → -2 ms)
        new ValidCase(new BigInteger("-2500000"), -2L, TimeZone.getTimeZone("UTC"), "Negative nanoseconds are truncated toward zero after division"), // Timezone handling – UTC+02:00 (1,000,000 ns → 1 ms)
        new ValidCase(new BigInteger("1000000"), 1L, TimeZone.getTimeZone("UTC+02:00"), "Calendar must use UTC+02:00 zone"), // Timezone handling – America/New_York (86,400,000,000 ns → 86 400 ms = 1 day)
        new ValidCase(new BigInteger("86400000000"), 86400L, TimeZone.getTimeZone("America/New_York"), "Calendar must respect America/New_York zone"), // Overflow to long (epochMillis > Long.MAX_VALUE)
        new ValidCase(new BigInteger("9223372036854775808000001"), Long.MIN_VALUE, TimeZone.getTimeZone("UTC"), "Overflow causes wrap‑around to Long.MIN_VALUE"));
    }

    @Test
    void toCalendar_convertsNanosecondsToCalendarCorrectly() {
        // GIVEN – a known instant expressed as nanoseconds since the epoch.
        // Example: 2023‑01‑01T00:00:00Z  → epoch seconds = 1672531200
        long epochSeconds = 1_672_531_200L;
        BigInteger epochNanos = BigInteger.valueOf(epochSeconds).multiply(BigInteger.valueOf(1_000_000_000L));
        // WHEN – the conversion method is invoked.
        Calendar calendar = BigIntegerConversions.toCalendar(epochNanos, converter);
        // THEN – the Calendar should hold the corresponding epoch milliseconds.
        long expectedMillis = epochSeconds * 1_000L;
        assertNotNull(calendar, "Resulting Calendar must not be null");
        assertEquals(expectedMillis, calendar.getTimeInMillis(), "Calendar time (ms) does not match expected epoch milliseconds");
        // Verify that the Calendar uses the UTC time‑zone supplied via the default JVM zone.
        assertEquals(TimeZone.getTimeZone("UTC"), calendar.getTimeZone(), "Calendar time‑zone should be UTC as configured in ConverterOptions");
    }

    @Test
    void toCalendar_handlesZeroNanoseconds() {
        // GIVEN – zero nanoseconds (epoch start).
        BigInteger epochNanos = BigInteger.ZERO;
        // WHEN
        Calendar calendar = BigIntegerConversions.toCalendar(epochNanos, converter);
        // THEN
        assertNotNull(calendar);
        assertEquals(0L, calendar.getTimeInMillis(), "Zero nanoseconds should result in epoch millisecond value 0");
    }

    @Test
    void toCalendar_handlesNegativeNanoseconds() {
        // GIVEN – a negative nanosecond value (before the epoch).
        // 10 seconds before 1970‑01‑01T00:00:00Z
        long epochSeconds = -10L;
        BigInteger epochNanos = BigInteger.valueOf(epochSeconds).multiply(BigInteger.valueOf(1_000_000_000L));
        // WHEN
        Calendar calendar = BigIntegerConversions.toCalendar(epochNanos, converter);
        // THEN
        long expectedMillis = epochSeconds * 1_000L;
        assertNotNull(calendar);
        assertEquals(expectedMillis, calendar.getTimeInMillis(), "Negative nanoseconds should be correctly converted to negative milliseconds");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validCasesProvider")
    void toCalendar_validConversions(ValidCase tc) {
        // Arrange – create a mock Converter that returns the required time‑zone
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(tc.timeZone);
        // Act
        Calendar calendar = BigIntegerConversions.toCalendar(tc.from, mockConverter);
        // Assert
        assertNotNull(calendar, "Calendar must not be null");
        assertEquals(tc.expectedMillis, calendar.getTimeInMillis(), "Incorrect epoch milliseconds for case: " + tc.description);
        assertEquals(tc.timeZone, calendar.getTimeZone(), "Incorrect time‑zone for case: " + tc.description);
    }

    @Test
    void toCalendar_nonBigIntegerInput_throwsClassCastException() {
        // Arrange – a plain String instead of BigInteger
        Object badInput = "not a BigInteger";
        // Act & Assert
        assertThrows(ClassCastException.class, () -> BigIntegerConversions.toCalendar(badInput, converter), "Passing a non‑BigInteger should throw ClassCastException");
    }

    @Test
    void toCalendar_nullFrom_throwsNullPointerException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toCalendar(null, converter), "Null `from` argument should cause NullPointerException");
    }

    @Test
    void toCalendar_nullConverter_throwsNullPointerException() {
        // Arrange
        Converter nullConverter = null;
        BigInteger value = BigInteger.ONE;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toCalendar(value, nullConverter), "Null `converter` should cause NullPointerException");
    }

    @Test
    void toCalendar_converterWithNullOptions_throwsNullPointerException() {
        // Arrange – mock a Converter that returns null options
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        BigInteger value = BigInteger.ONE;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toCalendar(value, mockConverter), "Null options from Converter should cause NullPointerException");
    }
}