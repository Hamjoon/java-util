package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.params.provider.Arguments.arguments;
// <-- added
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toDate_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default options – they are sufficient for the simple conversion we are testing.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Helper that creates a {@link Calendar} with the supplied fields.
     * The month argument follows the conventional 1‑based numbering used by the existing tests.
     */
    private static Calendar createCalendar(int year, int month, int day, int hour, int minute, int second, int millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        // Calendar months are zero‑based.
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    static Stream<Arguments> basicFunctionalityProvider() {
        // 1. GregorianCalendar UTC epoch 1622505600000L (2021‑06‑01T00:00:00Z)
        Calendar utcCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(1622505600000L);
        Date utcExpected = new Date(1622505600000L);
        // 2. Generic Calendar set to 2022‑12‑31 23:59:59.123 in default TZ
        Calendar genericCal = Calendar.getInstance();
        genericCal.clear();
        genericCal.set(2022, Calendar.DECEMBER, 31, 23, 59, 59);
        genericCal.set(Calendar.MILLISECOND, 123);
        Date genericExpected = genericCal.getTime();
        // 3. GregorianCalendar America/New_York epoch 0L (1970‑01‑01T00:00:00Z)
        Calendar nyEpochCal = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));
        nyEpochCal.setTimeInMillis(0L);
        Date nyEpochExpected = new Date(0L);
        return Stream.of(arguments("Valid GregorianCalendar UTC epoch", utcCal, utcExpected), arguments("Generic Calendar default TZ", genericCal, genericExpected), arguments("GregorianCalendar New York epoch 0", nyEpochCal, nyEpochExpected));
    }

//     static Stream<Arguments> edgeCasesProvider() {
//         // 1. Negative epoch (1965‑07‑20)
//         Calendar negCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         negCal.setTimeInMillis(-123456789000L);
//         Date negExpected = new Date(-123456789000L);
//         // 2. Far future epoch (3000‑01‑01)
//         Calendar farCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         farCal.setTimeInMillis(32503680000000L);
//         Date farExpected = new Date(32503680000000L);
//         // 3. Subclass overriding getTime() to return 55555L (using a mock)
//         Calendar subclassOk = mock(Calendar.class);
//         when(subclassOk.getTime()).thenReturn(new Date(55555L));
//         Date subclassOkExpected = new Date(55555L);
//         // 4. Subclass getTime() throws IllegalStateException
//         Calendar subclassThrow = mock(Calendar.class);
//         when(subclassThrow.getTime()).thenThrow(new IllegalStateException("boom"));
//         // 5. GMT+01:00 calendar mapping to epoch 0
//         Calendar gmtPlusOne = new GregorianCalendar(TimeZone.getTimeZone("GMT+01:00"));
//         gmtPlusOne.clear();
//         gmtPlusOne.set(1970, Calendar.JANUARY, 1, 1, 0, 0);
//         gmtPlusOne.set(Calendar.MILLISECOND, 0);
//         Date gmtPlusOneExpected = new Date(0L);
//         // 6. Lenient=false invalid date resolves to 2021‑03‑02
//         Calendar lenientCal = new GregorianCalendar(TimeZone.getDefault());
//         lenientCal.setLenient(false);
//         lenientCal.clear();
//         lenientCal.set(2021, Calendar.FEBRUARY, 30, 12, 0, 0);
//         lenientCal.set(Calendar.MILLISECOND, 0);
//         Date lenientExpected = lenientCal.getTime();
//         // 7. Mocked Calendar#getTime() returns null
//         Calendar mockNullCal = mock(Calendar.class);
//         when(mockNullCal.getTime()).thenReturn(null);
//         // 8. Subclass getTime() throws IllegalArgumentException
//         Calendar subclassIAE = mock(Calendar.class);
//         when(subclassIAE.getTime()).thenThrow(new IllegalArgumentException("date out of range"));
//         // 9. Subclass getTime() throws UnsupportedOperationException
//         Calendar subclassUOE = mock(Calendar.class);
//         when(subclassUOE.getTime()).thenThrow(new UnsupportedOperationException("operation not supported"));
//         return Stream.of(arguments("Negative epoch (1965‑07‑20)", negCal, negExpected), arguments("Far future epoch (3000‑01‑01)", farCal, farExpected), arguments("Subclass overriding getTime() to return 55555L", subclassOk, subclassOkExpected), arguments("Subclass getTime() throws IllegalStateException", subclassThrow, IllegalStateException.class), arguments("GMT+01:00 calendar mapping to epoch 0", gmtPlusOne, gmtPlusOneExpected), arguments("Lenient=false invalid date resolves to 2021‑03‑02", lenientCal, lenientExpected), arguments("Mocked Calendar#getTime() returns null", mockNullCal, null), arguments("Subclass getTime() throws IllegalArgumentException", subclassIAE, IllegalArgumentException.class), arguments("Subclass getTime() throws UnsupportedOperationException", subclassUOE, UnsupportedOperationException.class));
//     }

    @Test
    void testToDateReturnsExactDateForVariousTimeZones() {
        // Tokyo (UTC+9)
        Calendar tokyoCal = createCalendar(2023, 6, 15, 15, 30, 0, 500, TimeZone.getTimeZone("Asia/Tokyo"));
        Date expectedTokyo = tokyoCal.getTime();
        assertEquals(expectedTokyo, CalendarConversions.toDate(tokyoCal, converter));
        // Paris (UTC+1/UTC+2 depending on DST)
        Calendar parisCal = createCalendar(1969, 12, 31, 23, 59, 59, 999, TimeZone.getTimeZone("Europe/Paris"));
        Date expectedParis = parisCal.getTime();
        assertEquals(expectedParis, CalendarConversions.toDate(parisCal, converter));
        // New York (UTC‑5/UTC‑4)
        Calendar nyCal = createCalendar(1970, 1, 1, 0, 0, 1, 1, TimeZone.getTimeZone("America/New_York"));
        Date expectedNY = nyCal.getTime();
        assertEquals(expectedNY, CalendarConversions.toDate(nyCal, converter));
    }

    @Test
    void testToDateWithNullThrowsNPE() {
        assertThrows(NullPointerException.class, () -> CalendarConversions.toDate(null, converter));
    }

    @Test
    void testToDateWithNonCalendarThrowsClassCastException() {
        Object notACalendar = "I am not a calendar";
        assertThrows(ClassCastException.class, () -> CalendarConversions.toDate(notACalendar, converter));
    }

    // ---------- Basic functionality ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicFunctionalityProvider")
    void testBasicFunctionality(String description, Calendar calendar, Date expected) {
        Date actual = CalendarConversions.toDate(calendar, converter);
        assertEquals(expected, actual, description);
    }

    // ---------- Mock Converter never used ----------
//     @Test
//     void testConverterArgumentIsIgnored() {
//         // Arrange: a mock Converter that throws on any interaction
//         Converter badConverter = mock(Converter.class);
//         doThrow(new AssertionError("Converter should not be called")).when(badConverter).convert(any(), any());
//         Calendar cal = Calendar.getInstance();
//         cal.setTimeInMillis(123456789L);
//         Date expected = new Date(123456789L);
//         // Act & Assert
//         Date actual = CalendarConversions.toDate(cal, badConverter);
//         assertEquals(expected, actual);
//     }

    // ---------- Additional edge cases ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("edgeCasesProvider")
    void testEdgeCases(String description, Calendar calendar, Object expected) {
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expected an exception
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            Throwable thrown = assertThrows(exClass, () -> CalendarConversions.toDate(calendar, converter), description);
            // Verify messages for known cases
            if (description.contains("boom") || description.contains("date out of range") || description.contains("operation not supported")) {
                assertTrue(thrown.getMessage().contains("boom") || thrown.getMessage().contains("date out of range") || thrown.getMessage().contains("operation not supported"));
            }
        } else {
            // Expected a Date (or null)
            Date actual = CalendarConversions.toDate(calendar, converter);
            assertEquals(expected, actual, description);
        }
    }

    // ---------- Additional tests for Timestamp (non‑Calendar) ----------
    @Test
    void testTimestampIsNotACalendar() {
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        assertThrows(ClassCastException.class, () -> CalendarConversions.toDate(ts, converter));
    }

    // ---------- Verify that a real GregorianCalendar with a specific timezone works ----------
    @Test
    void testGregorianCalendarWithSpecificZone() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("America/Los_Angeles"));
        cal.setTimeInMillis(0L);
        Date result = CalendarConversions.toDate(cal, converter);
        assertEquals(new Date(0L), result);
    }
}