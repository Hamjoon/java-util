package com.cedarsoftware.util.convert;

import java.time.Year;
import java.util.Calendar;
import java.util.TimeZone;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.ZoneId;
import java.time.DateTimeException;
import java.util.GregorianCalendar;
import java.util.stream.Stream;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toYear_Test {

    // UTC+9
    private static final TimeZone TOKYO = TimeZone.getTimeZone("Asia/Tokyo");

    // UTC+1/+2
    private static final TimeZone PARIS = TimeZone.getTimeZone("Europe/Paris");

    // UTC-5/-4
    private static final TimeZone NEW_YORK = TimeZone.getTimeZone("America/New_York");

    private Converter converter;

    @Mock
    private Converter // Mockito mock – injected into each test
    mockConverter;

    //     @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh Converter instance with default options.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Helper that creates a {@link Calendar} with the supplied fields.
     */
    private Calendar createCalendar(int year, int month, int day, int hour, int minute, int second, int millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        // Calendar months are zero‑based.
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    /**
     * Shortcut that returns a mock {@link Converter} whose options report the given {@link ZoneId}.
     */
    private static Converter mockConverterWithZone(ZoneId zone) {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(zone);
        return converter;
    }

//     static Stream<Arguments> validConversionsProvider() {
//         return Stream.of(// 2020‑02‑29T12:34:56Z (UTC) → UTC → 2020 (leap year)
//         Arguments.of(createCalendar(2020, 2, 29, 12, 34, 56, 0, TimeZone.getTimeZone("UTC")), ZoneId.of("UTC"), Year.of(2020), null, "Standard conversion: Calendar in UTC, converter zone UTC – the year extracted should be 2020 (leap year handling)."), // 1999‑12‑31T23:59:59 America/New_York → same zone → 1999
//         Arguments.of(createCalendar(1999, 12, 31, 23, 59, 59, 0, NEW_YORK), ZoneId.of("America/New_York"), Year.of(1999), null, "Calendar and converter share the same America/New_York zone; the local date remains 1999‑12‑31, so the year is 1999."), // 2020‑12‑31T23:00:00Z (UTC) → Asia/Tokyo → 2021 (crosses year boundary)
//         Arguments.of(createCalendar(2020, 12, 31, 23, 0, 0, 0, TimeZone.getTimeZone("UTC")), ZoneId.of("Asia/Tokyo"), Year.of(2021), null, "The instant corresponds to 2021‑01‑01 08:00 in Asia/Tokyo, crossing the year boundary; the method must return 2021."), // 2000‑01‑01T00:00:00 Europe/Paris → America/Los_Angeles → 1999
//         Arguments.of(createCalendar(2000, 1, 1, 0, 0, 0, 0, PARIS), ZoneId.of("America/Los_Angeles"), Year.of(1999), null, "Same instant but converted to a zone 9 hours behind, resulting in local date 1999‑12‑31, thus year 1999."));
//     }

//     static Stream<Arguments> invalidInputsProvider() {
//         return Stream.of(// null 'from'
//         Arguments.of(null, ZoneId.of("UTC"), null, NullPointerException.class, "When the `from` argument is null the method should throw a NullPointerException."), // null converter
//         Arguments.of(createCalendar(2022, 5, 1, 12, 0, 0, 0, TimeZone.getTimeZone("UTC")), null, null, NullPointerException.class, "A null `converter` should cause a NullPointerException when the method accesses `converter.getOptions()`."), // wrong type for 'from'
//         Arguments.of("2022-01-01", ZoneId.of("UTC"), null, ClassCastException.class, "If `from` is not a Calendar instance, the cast `(Calendar) from` will fail."), // converter with null zoneId
//         Arguments.of(createCalendar(2022, 1, 1, 0, 0, 0, 0, TimeZone.getTimeZone("UTC")), null, null, NullPointerException.class, "When the converter's zoneId is null, the call to `converter.getOptions().getZoneId()` yields a NPE."), // converter whose getOptions() returns null
//         Arguments.of(createCalendar(2020, 1, 1, 0, 0, 0, 0, TimeZone.getTimeZone("UTC")), ZoneId.of("UTC"), null, NullPointerException.class, "When the Converter's getOptions() method returns null, a NullPointerException is thrown."), // year far beyond java.time.Year range
//         Arguments.of(createCalendar(1_000_000_000, 1, 1, 0, 0, 0, 0, TimeZone.getTimeZone("UTC")), ZoneId.of("UTC"), null, DateTimeException.class, "The Calendar year exceeds the range accepted by java.time.Year; Year.from throws DateTimeException."));
//     }

//     static Stream<Arguments> edgeYearValuesProvider() {
//         // BCE year -44 using GregorianCalendar with era=BC
//         Calendar bcCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         bcCal.clear();
//         bcCal.set(Calendar.ERA, GregorianCalendar.BC);
//         bcCal.set(Calendar.YEAR, 44);
//         bcCal.set(0, Calendar.JANUARY, 15, 0, 0, 0);
//         bcCal.set(Calendar.MILLISECOND, 0);
//         // Maximum supported year 9999
//         Calendar maxCal = createCalendar(9999, 12, 31, 23, 59, 59, 0, TimeZone.getTimeZone("UTC"));
//         return Stream.of(Arguments.of(bcCal, ZoneId.of("UTC"), Year.of(-44), null, "Conversion of a historic date before the common era should produce Year.of(-44)."), Arguments.of(maxCal, ZoneId.of("UTC"), Year.of(9999), null, "The maximum supported year (9999) should be returned unchanged."));
//     }

    static Stream<Arguments> differentCalendarProvider() {
        // Calendar.getInstance(TimeZone) – which returns a GregorianCalendar
        Calendar kolkataCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"));
        kolkataCal.clear();
        // 2021‑12‑31T18:30:00+05:30
        kolkataCal.set(2021, Calendar.DECEMBER, 31, 18, 30, 0);
        kolkataCal.set(Calendar.MILLISECOND, 0);
        // GregorianCalendar with Pacific/Apia (UTC+13) – date before the 2011‑12‑30 shift
        Calendar apiaCal = new GregorianCalendar(TimeZone.getTimeZone("Pacific/Apia"));
        apiaCal.clear();
        apiaCal.set(2011, Calendar.DECEMBER, 30, 10, 0, 0);
        apiaCal.set(Calendar.MILLISECOND, 0);
        return Stream.of(Arguments.of(kolkataCal, ZoneId.of("Asia/Kolkata"), Year.of(2021), null, "Using Calendar.getInstance with Asia/Kolkata should behave like a direct GregorianCalendar."), Arguments.of(apiaCal, ZoneId.of("Pacific/Apia"), Year.of(2011), null, "GregorianCalendar created with Pacific/Apia should correctly produce the year 2011."));
    }

//     static Stream<Arguments> dstTransitionProvider() {
//         // 2021‑03‑14T01:59:59 America/New_York (just before spring‑forward)
//         Calendar beforeSpringForward = createCalendar(2021, 3, 14, 1, 59, 59, 0, NEW_YORK);
//         // 2020‑11‑01T01:30:00 America/New_York (ambiguous time during fall‑back)
//         Calendar ambiguousFallBack = createCalendar(2020, 11, 1, 1, 30, 0, 0, NEW_YORK);
//         return Stream.of(Arguments.of(beforeSpringForward, ZoneId.of("America/Los_Angeles"), Year.of(2021), null, "Instant just before DST spring‑forward in NY, converted to LA – year should stay 2021."), Arguments.of(ambiguousFallBack, ZoneId.of("Europe/London"), Year.of(2020), null, "Ambiguous time during DST fall‑back in NY, converted to London – year should stay 2020."));
//     }

    @Test
    void testCalendarToYear_Tokyo() {
        Calendar cal = createCalendar(1888, 1, 2, 12, 30, 45, 123, TOKYO);
        Year result = CalendarConversions.toYear(cal, mockConverterWithZone(ZoneId.of("UTC")));
        assertEquals(Year.of(1888), result);
    }

    @Test
    void testCalendarToYear_Paris() {
        Calendar cal = createCalendar(1969, 12, 31, 23, 59, 59, 999, PARIS);
        Year result = CalendarConversions.toYear(cal, mockConverterWithZone(ZoneId.of("UTC")));
        assertEquals(Year.of(1969), result);
    }

    @Test
    void testCalendarToYear_NewYork() {
        Calendar cal = createCalendar(1970, 1, 1, 0, 0, 1, 1, NEW_YORK);
        Year result = CalendarConversions.toYear(cal, mockConverterWithZone(ZoneId.of("UTC")));
        // The instant is still in 1969 UTC, so the year should be 1969.
        assertEquals(Year.of(1969), result);
    }

    @Test
    void testCalendarToYear_MixedTimezones() {
        Calendar c1 = createCalendar(2023, 6, 15, 15, 30, 0, 500, TOKYO);
        Calendar c2 = createCalendar(2023, 6, 15, 21, 5, 55, 888, PARIS);
        Calendar c3 = createCalendar(2023, 6, 15, 10, 0, 0, 0, NEW_YORK);
        assertEquals(Year.of(2023), CalendarConversions.toYear(c1, converter));
        assertEquals(Year.of(2023), CalendarConversions.toYear(c2, converter));
        assertEquals(Year.of(2023), CalendarConversions.toYear(c3, converter));
    }

    @Test
    void testCalendarToYear_EpochBoundary() {
        // 1970‑01‑01T00:00:00Z is the epoch. In New York this is still 1969‑12‑31.
        Calendar cal = createCalendar(1970, 1, 1, 0, 0, 0, 0, NEW_YORK);
        Year result = CalendarConversions.toYear(cal, converter);
        assertEquals(Year.of(1969), result);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("validConversionsProvider")
    void testValidConversions(Calendar cal, ZoneId zone, Year expectedYear, Class<? extends Throwable> expectedException, String description) {
        Converter conv = mockConverterWithZone(zone);
        Year result = CalendarConversions.toYear(cal, conv);
        assertEquals(expectedYear, result);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("invalidInputsProvider")
    void testInvalidInputs(Object from, ZoneId zone, Year ignored, Class<? extends Throwable> expectedException, String description) {
        Converter conv;
        if (zone == null && expectedException == NullPointerException.class && from != null) {
            // Simulate a converter whose getOptions().getZoneId() returns null.
            conv = mock(Converter.class);
            ConverterOptions opt = mock(ConverterOptions.class);
            when(conv.getOptions()).thenReturn(opt);
            when(opt.getZoneId()).thenReturn(null);
        } else if (zone == null && expectedException == NullPointerException.class && from == null) {
            // Both arguments null – the method will NPE before touching the converter.
            conv = null;
        } else if (zone == null) {
            // Null converter case.
            conv = null;
        } else {
            conv = mockConverterWithZone(zone);
        }
        assertThrows(expectedException, () -> CalendarConversions.toYear(from, conv));
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("edgeYearValuesProvider")
    void testEdgeYearValues(Calendar cal, ZoneId zone, Year expectedYear, Class<? extends Throwable> expectedException, String description) {
        Converter conv = mockConverterWithZone(zone);
        Year result = CalendarConversions.toYear(cal, conv);
        assertEquals(expectedYear, result);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("differentCalendarProvider")
    void testDifferentCalendarImplementations(Calendar cal, ZoneId zone, Year expectedYear, Class<? extends Throwable> expectedException, String description) {
        Converter conv = mockConverterWithZone(zone);
        Year result = CalendarConversions.toYear(cal, conv);
        assertEquals(expectedYear, result);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("dstTransitionProvider")
    void testDstTransitionHandling(Calendar cal, ZoneId zone, Year expectedYear, Class<? extends Throwable> expectedException, String description) {
        Converter conv = mockConverterWithZone(zone);
        Year result = CalendarConversions.toYear(cal, conv);
        assertEquals(expectedYear, result);
    }
}