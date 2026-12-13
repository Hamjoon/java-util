package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.math.BigInteger;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toBigInteger_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter is not used by CalendarConversions.toBigInteger,
        // but the method signature requires it, so we create a default instance.
        converter = new Converter(new DefaultConverterOptions());
    }

    /* --------------------------------------------------------------------- */
    private Calendar createCalendar(int year, int month, int day, int hour, int minute, int second, int millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        // Calendar months are zero‑based
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    /* --------------------------------------------------------------------- */
    private static Calendar calendarFromEpochMillis(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /**
     * Supplies the test data extracted from the JSON specification.
     *
     * <p>Each {@link Arguments} instance contains:
     * <ul>
     *   <li>The {@code from} object (a {@link Calendar}, {@code null}, or a non‑calendar value).</li>
     *   <li>The expected result as a {@code String} – either a numeric value or the fully qualified
     *       exception class name.</li>
     *   <li>A human‑readable description used as the test name.</li>
     * </ul>
     */
    private static Stream<Arguments> provideToBigIntegerCases() {
        return Stream.of(// 1 second after epoch
        Arguments.of(calendarFromEpochMillis(1_000L), "1000000000", "Convert a Calendar representing 1 second after the epoch (1000 ms)."), // Epoch zero
        Arguments.of(calendarFromEpochMillis(0L), "0", "Convert a Calendar at the epoch (0 ms)."), // 5 seconds before epoch
        Arguments.of(calendarFromEpochMillis(-5_000L), "-5000000000", "Convert a Calendar representing 5 seconds before the epoch (-5000 ms)."), // Null input – should throw NPE
        Arguments.of(null, "java.lang.NullPointerException", "Pass a null 'from' argument, expecting NullPointerException."), // Non‑Calendar input – should throw ClassCastException
        Arguments.of("not-a-calendar", "java.lang.ClassCastException", "Pass a String instead of Calendar, expecting ClassCastException."), // Long.MAX_VALUE epoch – overflow to Long.MIN_VALUE
        Arguments.of(calendarFromEpochMillis(Long.MAX_VALUE), "-9223372036854775808", "Calendar with timestamp Long.MAX_VALUE causes overflow to Long.MIN_VALUE."), // 1 ms after epoch
        Arguments.of(calendarFromEpochMillis(1L), "1000000", "Convert a Calendar representing 1 ms after the epoch."), // 1 ms before epoch
        Arguments.of(calendarFromEpochMillis(-1L), "-1000000", "Convert a Calendar representing 1 ms before the epoch."), // Large positive epoch that stays within long range after multiplication
        Arguments.of(calendarFromEpochMillis(9_223_372_036L), "9223372036000000", "Convert a large positive epoch (9,223,372,036 ms)."), // Long.MIN_VALUE epoch – multiplication wraps to 0
        Arguments.of(calendarFromEpochMillis(Long.MIN_VALUE), "0", "Convert a Calendar at Long.MIN_VALUE, expecting result 0 due to overflow."), // Dummy non‑null converter (ignored by method)
        Arguments.of(calendarFromEpochMillis(12_345L), "12345000000", "Pass a non‑null dummy converter; result should be 12,345 × 1_000_000."));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testToBigInteger_TokyoTimezone() {
        Calendar cal = createCalendar(2023, 6, 15, 12, 30, 45, 123, TimeZone.getTimeZone("Asia/Tokyo"));
        BigInteger expected = BigInteger.valueOf(cal.getTimeInMillis() * 1_000_000L);
        assertEquals(expected, CalendarConversions.toBigInteger(cal, converter));
    }

    @Test
    void testToBigInteger_ParisTimezone() {
        Calendar cal = createCalendar(1969, 12, 31, 23, 59, 59, 999, TimeZone.getTimeZone("Europe/Paris"));
        BigInteger expected = BigInteger.valueOf(cal.getTimeInMillis() * 1_000_000L);
        assertEquals(expected, CalendarConversions.toBigInteger(cal, converter));
    }

    @Test
    void testToBigInteger_NewYorkTimezone() {
        Calendar cal = createCalendar(1970, 1, 1, 0, 0, 1, 1, TimeZone.getTimeZone("America/New_York"));
        BigInteger expected = BigInteger.valueOf(cal.getTimeInMillis() * 1_000_000L);
        assertEquals(expected, CalendarConversions.toBigInteger(cal, converter));
    }

    @Test
    void testToBigInteger_EpochZero() {
        Calendar cal = createCalendar(1970, 1, 1, 0, 0, 0, 0, TimeZone.getTimeZone("UTC"));
        BigInteger expected = BigInteger.valueOf(0L);
        assertEquals(expected, CalendarConversions.toBigInteger(cal, converter));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testToBigInteger_NullInputThrowsNPE() {
        assertThrows(NullPointerException.class, () -> CalendarConversions.toBigInteger(null, converter));
    }

    @Test
    void testToBigInteger_NonCalendarInputThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> CalendarConversions.toBigInteger("not a calendar", converter));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideToBigIntegerCases")
    void testToBigInteger_Parameterized(Object from, String expectedOrException, String description) {
        if (expectedOrException.startsWith("java.lang.")) {
            // Expected an exception – verify the correct type is thrown
            Class<? extends Throwable> expectedException;
            try {
                expectedException = (Class<? extends Throwable>) Class.forName(expectedOrException);
            } catch (ClassNotFoundException e) {
                fail("Exception class not found: " + expectedOrException, e);
                return;
            }
            assertThrows(expectedException, () -> CalendarConversions.toBigInteger(from, converter), description);
        } else {
            // Expected a numeric result – compare as BigInteger
            BigInteger expected = new BigInteger(expectedOrException);
            BigInteger actual = CalendarConversions.toBigInteger(from, converter);
            assertEquals(expected, actual, description);
        }
    }
}
