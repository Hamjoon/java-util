package com.cedarsoftware.util.convert;

import java.time.YearMonth;
import java.util.Calendar;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.GregorianCalendar;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toYearMonth_Test {

    /**
     * Converter used for the tests – created once per test method.
     */
    private Converter converter;

    // UTC+9
    private static final TimeZone TOKYO = TimeZone.getTimeZone("Asia/Tokyo");

    // UTC+1/+2
    private static final TimeZone PARIS = TimeZone.getTimeZone("Europe/Paris");

    // UTC‑5/‑4
    private static final TimeZone NEW_YORK = TimeZone.getTimeZone("America/New_York");

    @BeforeEach
    void setupBeforeEach() {
        // The Converter needs a ConverterOptions instance; the library provides a
        // DefaultConverterOptions implementation that supplies sensible defaults.
        this.converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Helper that builds a {@link Calendar} with the supplied fields.
     */
    private Calendar createCalendar(int year, int month, int day, int hour, int minute, int second, int millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        // Calendar months are zero‑based, hence the “- 1”.
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    /**
     * Provides a stream of valid conversion arguments:
     * <ul>
     *   <li>Calendar instance (UTC or with its own zone)</li>
     *   <li>ZoneId that the Converter should apply</li>
     *   <li>Expected YearMonth result</li>
     * </ul>
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Same zone (UTC) – basic case
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                clear();
                set(2022, Calendar.MAY, 10, 15, 30, 0);
            }
        }, ZoneId.of("UTC"), YearMonth.of(2022, 5)), // Different zone causing date shift (Los Angeles → UTC)
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("America/Los_Angeles")) {

            {
                clear();
                set(2022, Calendar.DECEMBER, 31, 23, 0, 0);
            }
        }, ZoneId.of("UTC"), YearMonth.of(2023, 1)), // Custom zone (UTC → Asia/Tokyo)
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                clear();
                set(2023, Calendar.MARCH, 15, 12, 0, 0);
            }
        }, ZoneId.of("Asia/Tokyo"), YearMonth.of(2023, 3)), // Zone causing month decrement (UTC → America/New_York)
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                clear();
                set(2022, Calendar.JANUARY, 1, 1, 0, 0);
            }
        }, ZoneId.of("America/New_York"), YearMonth.of(2021, 12)), // Leap‑year February
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                clear();
                set(2020, Calendar.FEBRUARY, 29, 12, 30, 45);
            }
        }, ZoneId.of("UTC"), YearMonth.of(2020, 2)), // Epoch start
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                clear();
                set(1970, Calendar.JANUARY, 1, 0, 0, 0);
            }
        }, ZoneId.of("UTC"), YearMonth.of(1970, 1)), // Negative epoch (pre‑1970)
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                clear();
                set(1969, Calendar.DECEMBER, 31, 23, 0, 0);
            }
        }, ZoneId.of("UTC"), YearMonth.of(1969, 12)), // DST forward (spring) – America/New_York
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                clear();
                set(2022, Calendar.MARCH, 13, 7, 30, 0);
            }
        }, ZoneId.of("America/New_York"), YearMonth.of(2022, 3)), // DST backward (fall) – America/New_York
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                clear();
                set(2022, Calendar.NOVEMBER, 6, 5, 30, 0);
            }
        }, ZoneId.of("America/New_York"), YearMonth.of(2022, 11)), // Extreme future date
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                clear();
                set(9999, Calendar.DECEMBER, 31, 23, 59, 59);
            }
        }, ZoneId.of("UTC"), YearMonth.of(9999, 12)), // Calendar with non‑UTC internal zone (America/Los_Angeles)
        Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("America/Los_Angeles")) {

            {
                clear();
                set(2022, Calendar.MAY, 10, 10, 0, 0);
            }
        }, ZoneId.of("UTC"), YearMonth.of(2022, 5)));
    }

    @Test
    void testToYearMonth() {
        // The expected YearMonth values are derived from the calendar’s date
        // after it has been converted to the zone supplied by the Converter.
        assertEquals(YearMonth.of(1888, 1), CalendarConversions.toYearMonth(createCalendar(1888, 1, 2, 12, 30, 45, 123, TOKYO), converter));
        assertEquals(YearMonth.of(1969, 12), CalendarConversions.toYearMonth(createCalendar(1969, 12, 31, 23, 59, 59, 999, PARIS), converter));
        assertEquals(YearMonth.of(1970, 1), CalendarConversions.toYearMonth(createCalendar(1970, 1, 1, 0, 0, 1, 1, NEW_YORK), converter));
        assertEquals(YearMonth.of(2023, 6), CalendarConversions.toYearMonth(createCalendar(2023, 6, 15, 15, 30, 0, 500, TOKYO), converter));
    }

    @ParameterizedTest(name = "{index}: {2} from {0} with zone {1}")
    @MethodSource("validConversionProvider")
    void testValidConversions(Calendar calendar, ZoneId targetZone, YearMonth expected) {
        // Mock a Converter whose options return the desired ZoneId
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(targetZone);
        YearMonth actual = CalendarConversions.toYearMonth(calendar, mockConverter);
        assertEquals(expected, actual, () -> String.format("Expected %s but got %s for calendar %s with target zone %s", expected, actual, calendar.getTime(), targetZone));
    }

    @Test
    void testNullFromThrowsNPE() {
        assertThrows(NullPointerException.class, () -> CalendarConversions.toYearMonth(null, converter), "Passing null as the source object should throw NullPointerException");
    }

    @Test
    void testNonCalendarFromThrowsClassCastException() {
        String notACalendar = "2022-01-01";
        assertThrows(ClassCastException.class, () -> CalendarConversions.toYearMonth(notACalendar, converter), "Providing a non‑Calendar object should throw ClassCastException");
    }

    @Test
    void testNullConverterThrowsNPE() {
        Calendar cal = createCalendar(2022, 1, 1, 0, 0, 0, 0, TimeZone.getTimeZone("UTC"));
        assertThrows(NullPointerException.class, () -> CalendarConversions.toYearMonth(cal, null), "A null Converter should cause NullPointerException");
    }

    @Test
    void testConverterWithNullOptionsThrowsNPE() {
        Converter mockConverter = mock(Converter.class);
        // options == null
        when(mockConverter.getOptions()).thenReturn(null);
        Calendar cal = createCalendar(2022, 1, 1, 0, 0, 0, 0, TimeZone.getTimeZone("UTC"));
        assertThrows(NullPointerException.class, () -> CalendarConversions.toYearMonth(cal, mockConverter), "Converter with null Options should cause NullPointerException");
    }

    @Test
    void testConverterWithNullZoneIdThrowsNPE() {
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // zoneId == null
        when(mockOptions.getZoneId()).thenReturn(null);
        Calendar cal = createCalendar(2022, 1, 1, 0, 0, 0, 0, TimeZone.getTimeZone("UTC"));
        assertThrows(NullPointerException.class, () -> CalendarConversions.toYearMonth(cal, mockConverter), "Converter whose Options return null ZoneId should cause NullPointerException");
    }

    @Test
    void testCalendarToInstantThrowsNPE() {
        // Subclass that throws NPE when getTimeInMillis() is called (toInstant() is final)
        Calendar broken = new GregorianCalendar() {

            @Override
            public long getTimeInMillis() {
                throw new NullPointerException("simulated NPE from getTimeInMillis");
            }
        };
        assertThrows(NullPointerException.class, () -> CalendarConversions.toYearMonth(broken, converter), "Calendar that throws NPE from toInstant should propagate the exception");
    }

    @Test
    void testCalendarToInstantThrowsDateTimeException() {
        // Subclass that throws DateTimeException when getTimeInMillis() is called
        Calendar broken = new GregorianCalendar() {

            @Override
            public long getTimeInMillis() {
                throw new DateTimeException("simulated DateTimeException from getTimeInMillis");
            }
        };
        assertThrows(DateTimeException.class, () -> CalendarConversions.toYearMonth(broken, converter), "Calendar that throws DateTimeException from toInstant should propagate the exception");
    }

    @Test
    void testOutOfRangeInstantThrowsDateTimeException() {
        // Year beyond Instant.MAX (292278994‑12‑31). Using 292278995‑01‑01 triggers exception.
        Calendar outOfRange = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        outOfRange.clear();
        outOfRange.set(292278995, Calendar.JANUARY, 1, 0, 0, 0);
        // No need to mock the converter; default (UTC) is fine.
        assertThrows(DateTimeException.class, () -> CalendarConversions.toYearMonth(outOfRange, converter), "Calendar with instant out of java.time.Instant range should throw DateTimeException");
    }
}
