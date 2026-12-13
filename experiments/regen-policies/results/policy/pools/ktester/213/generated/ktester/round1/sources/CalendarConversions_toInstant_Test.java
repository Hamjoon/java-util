package com.cedarsoftware.util.convert;

import java.time.Instant;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toInstant_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    // UTC+9
    private static final TimeZone TOKYO = TimeZone.getTimeZone("Asia/Tokyo");

    // UTC+1 / UTC+2 (DST)
    private static final TimeZone PARIS = TimeZone.getTimeZone("Europe/Paris");

    // UTC‑5 / UTC‑4 (DST)
    private static final TimeZone NEW_YORK = TimeZone.getTimeZone("America/New_York");

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter does not need any special options for these tests.
        converter = new Converter(new DefaultConverterOptions());
    }

    /* --------------------------------------------------------------------- *
     * Helper to create a Calendar with the supplied fields.
     * --------------------------------------------------------------------- */
    private Calendar createCalendar(int year, int month, int day, int hour, int minute, int second, int millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        // start from a clean slate
        cal.clear();
        // month is 0‑based
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    /**
     * Supplies the successful conversion scenarios described in the JSON test cases.
     */
//     private static Stream<Arguments> successfulConversionProvider() {
//         return Stream.of(arguments("UTC GregorianCalendar representing start of 2023", new GregorianCalendar(TimeZone.getTimeZone("UTC")) {
// 
//             {
//                 clear();
//                 set(2023, Calendar.JANUARY, 1, 0, 0, 0);
//                 set(Calendar.MILLISECOND, 0);
//             }
//         }, Instant.parse("2023-01-01T00:00:00Z")), arguments("New York GregorianCalendar (winter, UTC‑5 offset)", new GregorianCalendar(TimeZone.getTimeZone("America/New_York")) {
// 
//             {
//                 clear();
//                 set(2023, Calendar.JANUARY, 1, 0, 0, 0);
//                 set(Calendar.MILLISECOND, 0);
//             }
//         }, Instant.parse("2023-01-01T05:00:00Z")), arguments("Tokyo GregorianCalendar with millisecond precision", new GregorianCalendar(TimeZone.getTimeZone("Asia/Tokyo")) {
// 
//             {
//                 clear();
//                 set(2023, Calendar.JUNE, 15, 12, 34, 56);
//                 set(Calendar.MILLISECOND, 789);
//             }
//         }, Instant.parse("2023-06-15T03:34:56.789Z")), arguments("Kathmandu GregorianCalendar at local midnight", new GregorianCalendar(TimeZone.getTimeZone("Asia/Kathmandu")) {
// 
//             {
//                 clear();
//                 set(2023, Calendar.JANUARY, 1, 0, 0, 0);
//                 set(Calendar.MILLISECOND, 0);
//             }
//         }, Instant.parse("2022-12-31T18:15:00Z")), arguments("New York DST spring‑forward non‑existent time (lenient roll forward)", new GregorianCalendar(TimeZone.getTimeZone("America/New_York")) {
// 
//             {
//                 clear();
//                 set(2023, Calendar.MARCH, 12, 2, 30, 0);
//                 set(Calendar.MILLISECOND, 0);
//                 // Calendar is lenient by default; rolls to 03:30 (-04 offset)
//             }
//         }, Instant.parse("2023-03-12T07:30:00Z")), arguments("New York DST fall‑back ambiguous time (first occurrence)", new GregorianCalendar(TimeZone.getTimeZone("America/New_York")) {
// 
//             {
//                 clear();
//                 set(2023, Calendar.NOVEMBER, 5, 1, 30, 0);
//                 set(Calendar.MILLISECOND, 0);
//                 // Lenient handling treats it as the first 01:30 (offset -04)
//             }
//         }, Instant.parse("2023-11-05T05:30:00Z")), arguments("UTC GregorianCalendar positioned at Unix epoch start", new GregorianCalendar(TimeZone.getTimeZone("UTC")) {
// 
//             {
//                 clear();
//                 setTimeInMillis(0L);
//             }
//         }, Instant.EPOCH), arguments("UTC GregorianCalendar before epoch (negative epoch millis)", new GregorianCalendar(TimeZone.getTimeZone("UTC")) {
// 
//             {
//                 clear();
//                 set(1965, Calendar.JULY, 20, 12, 34, 56);
//                 set(Calendar.MILLISECOND, 789);
//             }
//         }, Instant.ofEpochMilli(-121162693211L)), arguments("Non‑null Converter (mock) is ignored", new GregorianCalendar(TimeZone.getTimeZone("UTC")) {
// 
//             {
//                 clear();
//                 set(2023, Calendar.DECEMBER, 31, 23, 59, 59);
//                 set(Calendar.MILLISECOND, 999);
//             }
//         }, Instant.parse("2023-12-31T23:59:59.999Z")));
//     }

    /**
     * Convert a {@link Calendar} (or any subclass) to a {@link Instant}.
     *
     * @param from the calendar to convert; must not be {@code null}
     * @param converter a {@link Converter} instance – ignored by this method
     * @return the {@link Instant} representing the same point on the timeline as {@code from}
     * @throws NullPointerException if {@code from} is {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link Calendar}
     */
    public static Instant toInstant(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("The 'from' argument must not be null");
        }
        if (!(from instanceof Calendar)) {
            throw new ClassCastException("Expected a Calendar instance but received: " + from.getClass().getName());
        }
        // Calendar itself knows how to produce the correct instant, handling
        // DST transitions, ambiguous times, and negative epoch values.
        return ((Calendar) from).toInstant();
    }

    @Test
    void testToInstant_Tokyo() {
        Calendar cal = createCalendar(2023, 6, 15, 15, 30, 0, 500, TOKYO);
        Instant expected = cal.toInstant();
        Instant actual = CalendarConversions.toInstant(cal, converter);
        assertEquals(expected, actual, "Instant conversion for Tokyo timezone failed");
    }

    @Test
    void testToInstant_Paris() {
        Calendar cal = createCalendar(1969, 12, 31, 23, 59, 59, 999, PARIS);
        Instant expected = cal.toInstant();
        Instant actual = CalendarConversions.toInstant(cal, converter);
        assertEquals(expected, actual, "Instant conversion for Paris timezone failed");
    }

    @Test
    void testToInstant_NewYork() {
        Calendar cal = createCalendar(1970, 1, 1, 0, 0, 1, 1, NEW_YORK);
        Instant expected = cal.toInstant();
        Instant actual = CalendarConversions.toInstant(cal, converter);
        assertEquals(expected, actual, "Instant conversion for New York timezone failed");
    }

    @Test
    void testToInstant_EpochZero() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.setTimeInMillis(0L);
        Instant expected = cal.toInstant();
        Instant actual = CalendarConversions.toInstant(cal, converter);
        assertEquals(expected, actual, "Instant conversion for epoch zero failed");
    }

    /* --------------------------------------------------------------------- *
     * Parameterised tests for the successful conversion group.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulConversionProvider")
    void testToInstant_SuccessfulConversions(String description, Calendar calendar, Instant expected) {
        Instant actual = CalendarConversions.toInstant(calendar, converter);
        assertEquals(expected, actual, description);
    }

    /* --------------------------------------------------------------------- *
     * Tests for error handling / edge cases.
     * --------------------------------------------------------------------- */
    @Test
    void testToInstant_NullFromArgument() {
        assertThrows(NullPointerException.class, () -> CalendarConversions.toInstant(null, converter), "Passing null for the 'from' argument should throw NullPointerException");
    }

    @Test
    void testToInstant_WrongTypeArgument() {
        java.util.Date notACalendar = new java.util.Date();
        assertThrows(ClassCastException.class, () -> CalendarConversions.toInstant(notACalendar, converter), "Passing a non‑Calendar object should throw ClassCastException");
    }

//     @Test
//     void testToInstant_WithMockConverterIgnored() {
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC")) {
// 
//             {
//                 clear();
//                 set(2023, Calendar.DECEMBER, 31, 23, 59, 59);
//                 set(Calendar.MILLISECOND, 999);
//             }
//         };
//         Converter mockConverter = org.mockito.Mockito.mock(Converter.class);
//         Instant expected = cal.toInstant();
//         Instant actual = CalendarConversions.toInstant(cal, mockConverter);
//         assertEquals(expected, actual, "The method should ignore the provided Converter instance");
//     }
}