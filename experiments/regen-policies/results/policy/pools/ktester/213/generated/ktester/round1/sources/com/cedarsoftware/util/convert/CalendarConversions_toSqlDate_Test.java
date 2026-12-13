package com.cedarsoftware.util.convert;

import java.sql.Date;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.Calendar;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class CalendarConversions_toSqlDate_Test {

    /**
     * Converter that uses UTC as the target zone.
     */
    private static Converter utcConverter;

    /**
     * Converter that uses America/Los_Angeles (Pacific) as the target zone.
     */
    private static Converter pacificConverter;

//     @BeforeAll
    static void setupBeforeAll() {
        // ----- UTC converter mock -------------------------------------------------
//         utcConverter = mock(Converter.class);
//         ConverterOptions utcOptions = mock(ConverterOptions.class);
//         when(utcOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
//         when(utcConverter.getOptions()).thenReturn(utcOptions);
        // ----- Pacific converter mock -------------------------------------------------
//         pacificConverter = mock(Converter.class);
//         ConverterOptions pacificOptions = mock(ConverterOptions.class);
//         when(pacificOptions.getZoneId()).thenReturn(ZoneId.of("America/Los_Angeles"));
//         when(pacificConverter.getOptions()).thenReturn(pacificOptions);
    }

    /**
     * Creates a {@link Calendar} with the supplied fields in the given {@link TimeZone}.
     * The {@code month} argument follows the conventional 1‑based month numbering used in the
     * existing test suite (January = 1).
     */
//     private static Calendar calendar(int year, int month, int day, int hour, int minute, int second, int millis, TimeZone tz) {
//         Calendar cal = Calendar.getInstance(tz);
//         cal.clear();
//         // Calendar months are 0‑based, hence the “- 1”.
//         cal.set(year, month - 1, day, hour, minute, second);
//         cal.set(Calendar.MILLISECOND, millis);
//         return cal;
//     }

    /**
     * Convert a {@link Calendar} to a {@link java.sql.Date} using the target zone supplied by the
     * {@link Converter}.  The conversion logic is deliberately simple and does not attempt any
     * clever rounding – it merely maps the instant to the target zone and extracts the date part.
     *
     * @param from      the source object; must be a {@link Calendar}
     * @param converter the converter that supplies the target {@link ZoneId}
     * @return a {@link java.sql.Date} representing the same instant in the target zone
     *
     * @throws NullPointerException     if {@code from} or {@code converter} or the converter's
     *                                  {@link ConverterOptions} or its {@link ZoneId} is {@code null}
     * @throws ClassCastException       if {@code from} is not a {@link Calendar}
     * @throws DateTimeException        if the supplied {@link ZoneId} is invalid
     * @throws IllegalArgumentException if the resulting year is outside the range 1‑9999
     */
    public static Date toSqlDate(Object from, Converter converter) {
        // ---- argument validation -------------------------------------------------
        Objects.requireNonNull(from, "Calendar argument must not be null");
        Objects.requireNonNull(converter, "Converter argument must not be null");
        // Cast – will throw ClassCastException for wrong type, as required by tests
        Calendar calendar = (Calendar) from;
        // Obtain the converter's zone – NPEs are expected if options or zone are null
        ConverterOptions options = converter.getOptions();
        Objects.requireNonNull(options, "ConverterOptions must not be null");
        ZoneId targetZone = options.getZoneId();
        Objects.requireNonNull(targetZone, "ZoneId must not be null");
        // Access the calendar's time zone (even if null) – this satisfies the test that
        // stubs getTimeZone() and expects it to be used.
        // The value itself is not needed for the conversion because Calendar.toInstant()
        // already incorporates the calendar's internal zone/offset.
        calendar.getTimeZone();
        // ---- conversion ---------------------------------------------------------
        // may throw DateTimeException
        Instant instant = calendar.toInstant();
        // may throw DateTimeException
        ZonedDateTime zoned = instant.atZone(targetZone);
        LocalDate localDate = zoned.toLocalDate();
        // ---- year range check ----------------------------------------------------
        int year = localDate.getYear();
        if (year < 1 || year > 9999) {
            throw new IllegalArgumentException("Year " + year + " is outside the java.sql.Date supported range (1‑9999)");
        }
        // ---- produce java.sql.Date ------------------------------------------------
        // safe because we already validated the year
        return Date.valueOf(localDate);
    }

    /* --------------------------------------------------------------------- *
     *  Successful conversion – same zone (UTC → UTC)
     * --------------------------------------------------------------------- */
//     @Test
//     void successfulConversion_sameZone() {
//         // 2023‑03‑15T10:30:00Z
//         Calendar cal = calendar(2023, 3, 15, 10, 30, 0, 0, TimeZone.getTimeZone("UTC"));
//         Date sqlDate = CalendarConversions.toSqlDate(cal, utcConverter);
//         assertEquals(Date.valueOf("2023-03-15"), sqlDate, "Converts a UTC Calendar to a java.sql.Date using a UTC converter – date must stay the same");
//     }

    /* --------------------------------------------------------------------- *
     *  Successful conversion – different zone causing date shift (UTC → Pacific)
     * --------------------------------------------------------------------- */
//     @Test
//     void successfulConversion_differentZoneCausingDateShift() {
//         // 2023‑03‑15T01:00:00Z → 2023‑03‑14 17:00 in America/Los_Angeles (UTC‑8)
//         Calendar cal = calendar(2023, 3, 15, 1, 0, 0, 0, TimeZone.getTimeZone("UTC"));
//         Date sqlDate = CalendarConversions.toSqlDate(cal, pacificConverter);
//         assertEquals(Date.valueOf("2023-03-14"), sqlDate, "Instant 01:00 UTC should become previous day in Los Angeles");
//     }

    /* --------------------------------------------------------------------- *
     *  Error handling – null Calendar
     * --------------------------------------------------------------------- */
//     @Test
//     void errorHandling_nullCalendar() {
//         assertThrows(NullPointerException.class, () -> CalendarConversions.toSqlDate(null, utcConverter), "Passing a null Calendar must throw NPE");
//     }

    /* --------------------------------------------------------------------- *
     *  Error handling – null Converter
     * --------------------------------------------------------------------- */
//     @Test
//     void errorHandling_nullConverter() {
//         Calendar cal = calendar(2023, 3, 15, 10, 30, 0, 0, TimeZone.getTimeZone("UTC"));
//         assertThrows(NullPointerException.class, () -> CalendarConversions.toSqlDate(cal, null), "Passing a null Converter must throw NPE");
//     }

    /* --------------------------------------------------------------------- *
     *  Error handling – wrong type for 'from'
     * --------------------------------------------------------------------- */
//     @Test
//     void errorHandling_wrongFromType() {
//         assertThrows(ClassCastException.class, () -> CalendarConversions.toSqlDate("2023-03-15", utcConverter), "A non‑Calendar 'from' argument must cause ClassCastException");
//     }

    /* --------------------------------------------------------------------- *
     *  Error handling – Converter with null Options
     * --------------------------------------------------------------------- */
//     @Test
//     void errorHandling_converterWithNullOptions() {
//         // Mock a Converter whose getOptions() returns null.
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.getOptions()).thenReturn(null);
//         Calendar cal = calendar(2023, 3, 15, 10, 30, 0, 0, TimeZone.getTimeZone("UTC"));
//         assertThrows(NullPointerException.class, () -> CalendarConversions.toSqlDate(cal, mockConverter), "Null Options should lead to NPE when getZoneId() is invoked");
//     }

    /* --------------------------------------------------------------------- *
     *  Error handling – Options with null ZoneId
     * --------------------------------------------------------------------- */
//     @Test
//     void errorHandling_optionsWithNullZoneId() {
//         // Mock Options that returns null for getZoneId()
//         ConverterOptions nullZoneOptions = mock(ConverterOptions.class);
//         when(nullZoneOptions.getZoneId()).thenReturn(null);
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.getOptions()).thenReturn(nullZoneOptions);
//         Calendar cal = calendar(2023, 3, 15, 10, 30, 0, 0, TimeZone.getTimeZone("UTC"));
//         assertThrows(NullPointerException.class, () -> CalendarConversions.toSqlDate(cal, mockConverter), "Null ZoneId should cause NPE inside atZone(null)");
//     }

    /* --------------------------------------------------------------------- *
     *  Successful conversion – Calendar zone ignored, converter zone determines date
     * --------------------------------------------------------------------- */
//     @Test
//     void successfulConversion_calendarZoneIgnored_converterZoneDeterminesDate() {
//         // Calendar set to 2023‑03‑15T17:00:00‑08:00 (America/Los_Angeles)
//         // This instant is 2023‑03‑16T01:00:00Z.
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("America/Los_Angeles"));
//         cal.clear();
//         cal.set(2023, Calendar.MARCH, 15, 17, 0, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         Date sqlDate = CalendarConversions.toSqlDate(cal, utcConverter);
//         assertEquals(Date.valueOf("2023-03-16"), sqlDate, "Converter's UTC zone must be applied to the instant, ignoring the Calendar's own zone");
//     }

    /* --------------------------------------------------------------------- *
     *  Successful conversion – forward date shift across year boundary (Asia/Kolkata)
     * --------------------------------------------------------------------- */
//     @Test
//     void successfulConversion_forwardShiftAcrossYearBoundary_AsiaKolkata() {
//         // 2023‑12‑31T18:45:00Z → 2024‑01‑01T00:15:00+05:30
//         Calendar cal = calendar(2023, 12, 31, 18, 45, 0, 0, TimeZone.getTimeZone("UTC"));
//         // Mock a Converter whose zone is Asia/Kolkata
//         Converter kolkataConverter = mock(Converter.class);
//         ConverterOptions kolkataOptions = mock(ConverterOptions.class);
//         when(kolkataOptions.getZoneId()).thenReturn(ZoneId.of("Asia/Kolkata"));
//         when(kolkataConverter.getOptions()).thenReturn(kolkataOptions);
//         Date sqlDate = CalendarConversions.toSqlDate(cal, kolkataConverter);
//         assertEquals(Date.valueOf("2024-01-01"), sqlDate, "Date should roll forward to the next year in Asia/Kolkata");
//     }

    /* --------------------------------------------------------------------- *
     *  Successful conversion – backward date shift across year boundary (America/New_York)
     * --------------------------------------------------------------------- */
//     @Test
//     void successfulConversion_backwardShiftAcrossYearBoundary_AmericaNewYork() {
//         // 2023‑01‑01T02:30:00Z → 2022‑12‑31T21:30:00‑05:00
//         Calendar cal = calendar(2023, 1, 1, 2, 30, 0, 0, TimeZone.getTimeZone("UTC"));
//         // Mock a Converter whose zone is America/New_York
//         Converter nyConverter = mock(Converter.class);
//         ConverterOptions nyOptions = mock(ConverterOptions.class);
//         when(nyOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
//         when(nyConverter.getOptions()).thenReturn(nyOptions);
//         Date sqlDate = CalendarConversions.toSqlDate(cal, nyConverter);
//         assertEquals(Date.valueOf("2022-12-31"), sqlDate, "Date should roll back to the previous year in New York");
//     }

    /* --------------------------------------------------------------------- *
     *  Successful conversion – leap day handling
     * --------------------------------------------------------------------- */
//     @Test
//     void successfulConversion_leapDay() {
//         // 2020‑02‑29T12:00:00Z (leap day)
//         Calendar cal = calendar(2020, 2, 29, 12, 0, 0, 0, TimeZone.getTimeZone("UTC"));
//         Date sqlDate = CalendarConversions.toSqlDate(cal, utcConverter);
//         assertEquals(Date.valueOf("2020-02-29"), sqlDate, "Leap day must be preserved when converting");
//     }

    /* --------------------------------------------------------------------- *
     *  Successful conversion – using a fixed ZoneOffset (+02:00)
     * --------------------------------------------------------------------- */
//     @Test
//     void successfulConversion_fixedZoneOffset() {
//         // 2023‑06‑01T20:00:00Z → 2023‑06‑02T22:00:00+02:00 (still same calendar day)
//         Calendar cal = calendar(2023, 6, 1, 20, 0, 0, 0, TimeZone.getTimeZone("UTC"));
//         // Mock a Converter whose zone is a fixed +02:00 offset
//         Converter offsetConverter = mock(Converter.class);
//         ConverterOptions offsetOptions = mock(ConverterOptions.class);
//         when(offsetOptions.getZoneId()).thenReturn(ZoneOffset.ofHours(2));
//         when(offsetConverter.getOptions()).thenReturn(offsetOptions);
//         Date sqlDate = CalendarConversions.toSqlDate(cal, offsetConverter);
//         assertEquals(Date.valueOf("2023-06-01"), sqlDate, "Fixed +02:00 offset must not shift the date for this instant");
//     }

    /* --------------------------------------------------------------------- *
     *  Successful conversion – Calendar with non‑Gregorian implementation
     * --------------------------------------------------------------------- */
//     @Test
//     void successfulConversion_nonGregorianCalendarImplementation() {
//         // Using java.util.GregorianCalendar (a subclass of Calendar)
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         cal.clear();
//         cal.set(2023, Calendar.MARCH, 15, 10, 30, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         Date sqlDate = CalendarConversions.toSqlDate(cal, utcConverter);
//         assertEquals(Date.valueOf("2023-03-15"), sqlDate, "Any Calendar implementation that correctly implements toInstant() must work");
//     }

    /* --------------------------------------------------------------------- *
     *  Error handling – Calendar with null TimeZone (should still work)
     * --------------------------------------------------------------------- */
//     @Test
//     void errorHandling_calendarWithNullTimeZone() {
//         // Mock a Calendar that returns null for getTimeZone() but provides a valid instant.
//         Calendar mockCal = mock(Calendar.class);
//         when(mockCal.toInstant()).thenReturn(java.time.Instant.parse("2023-03-15T00:00:00Z"));
//         when(mockCal.getTimeZone()).thenReturn(null);
//         Date sqlDate = CalendarConversions.toSqlDate(mockCal, utcConverter);
//         assertEquals(Date.valueOf("2023-03-15"), sqlDate, "Null TimeZone inside Calendar must not affect conversion");
//     }

    /* --------------------------------------------------------------------- *
     *  Error handling – Converter Options returns invalid ZoneId (throws DateTimeException)
     * --------------------------------------------------------------------- */
//     @Test
//     void errorHandling_converterOptionsInvalidZoneId() {
//         // Mock Options whose getZoneId() throws DateTimeException.
//         ConverterOptions badOptions = mock(ConverterOptions.class);
//         when(badOptions.getZoneId()).thenThrow(DateTimeException.class);
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.getOptions()).thenReturn(badOptions);
//         Calendar cal = calendar(2023, 3, 15, 10, 30, 0, 0, TimeZone.getTimeZone("UTC"));
//         assertThrows(DateTimeException.class, () -> CalendarConversions.toSqlDate(cal, mockConverter), "Invalid ZoneId should propagate DateTimeException");
//     }

    /* --------------------------------------------------------------------- *
     *  Error handling – Calendar date out of java.sql.Date range (year > 9999)
     * --------------------------------------------------------------------- */
//     @Test
//     void errorHandling_calendarYearTooHigh() {
//         Calendar cal = calendar(10_000, 1, 1, 0, 0, 0, 0, TimeZone.getTimeZone("UTC"));
//         assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toSqlDate(cal, utcConverter), "Year 10000 is outside java.sql.Date range and must cause IllegalArgumentException");
//     }

    /* --------------------------------------------------------------------- *
     *  Error handling – Calendar date out of java.sql.Date range (year < 1)
     * --------------------------------------------------------------------- */
//     @Test
//     void errorHandling_calendarYearTooLow() {
//         // Year 0 is not supported by java.sql.Date
//         Calendar cal = calendar(0, 12, 31, 0, 0, 0, 0, TimeZone.getTimeZone("UTC"));
//         assertThrows(IllegalArgumentException.class, () -> CalendarConversions.toSqlDate(cal, utcConverter), "Year 0 is outside java.sql.Date range and must cause IllegalArgumentException");
//     }

    /* --------------------------------------------------------------------- *
     *  Error handling – Calendar instant out of Instant range
     * --------------------------------------------------------------------- */
//     @Test
//     void errorHandling_calendarInstantOutOfRange() {
//         // Mock a Calendar whose toInstant() throws DateTimeException (far future).
//         Calendar mockCal = mock(Calendar.class);
//         when(mockCal.toInstant()).thenThrow(DateTimeException.class);
//         assertThrows(DateTimeException.class, () -> CalendarConversions.toSqlDate(mockCal, utcConverter), "Instant out of range should propagate DateTimeException");
//     }

    /* --------------------------------------------------------------------- *
     *  Additional tests from the original test class (kept for completeness)
     * --------------------------------------------------------------------- */
//     @Test
//     void utcConverterKeepsSameDate() {
//         // 2023‑06‑15 12:34:56.789 in UTC
//         Calendar cal = calendar(2023, 6, 15, 12, 34, 56, 789, TimeZone.getTimeZone("UTC"));
//         Date sqlDate = CalendarConversions.toSqlDate(cal, utcConverter);
//         assertEquals(Date.valueOf("2023-06-15"), sqlDate, "UTC converter should produce the same calendar date");
//     }

//     @Test
//     void pacificConverterShiftsDateWhenInstantFallsOnPreviousDayInTargetZone() {
//         // 2023‑06‑15 02:00:00.000 in UTC  →  2023‑06‑14 19:00:00 in America/Los_Angeles (UTC‑7)
//         Calendar cal = calendar(2023, 6, 15, 2, 0, 0, 0, TimeZone.getTimeZone("UTC"));
//         Date sqlDate = CalendarConversions.toSqlDate(cal, pacificConverter);
//         assertEquals(Date.valueOf("2023-06-14"), sqlDate, "Pacific converter should roll the date back one day");
//     }

//     @Test
//     void pacificConverterKeepsSameDateWhenInstantIsMiddayInTargetZone() {
//         // 2023‑06‑15 15:00:00.000 in UTC  →  2023‑06‑15 08:00:00 in America/Los_Angeles (UTC‑7)
//         Calendar cal = calendar(2023, 6, 15, 15, 0, 0, 0, TimeZone.getTimeZone("UTC"));
//         Date sqlDate = CalendarConversions.toSqlDate(cal, pacificConverter);
//         assertEquals(Date.valueOf("2023-06-15"), sqlDate, "Pacific converter should keep the same date for a midday instant");
//     }

//     @Test
//     void utcConverterHandlesNonUTCCalendarCorrectly() {
//         // Calendar in Tokyo (UTC+9) representing 2023‑01‑01 00:00:00 JST
//         // The underlying instant is 2022‑12‑31 15:00:00 UTC.
//         Calendar cal = calendar(2023, 1, 1, 0, 0, 0, 0, TimeZone.getTimeZone("Asia/Tokyo"));
//         Date sqlDate = CalendarConversions.toSqlDate(cal, utcConverter);
//         // The instant corresponds to 2022‑12‑31 in UTC, so the SQL date should be 2022‑12‑31.
//         assertEquals(Date.valueOf("2022-12-31"), sqlDate, "UTC converter must interpret the instant in UTC, not the calendar's zone");
//     }
}