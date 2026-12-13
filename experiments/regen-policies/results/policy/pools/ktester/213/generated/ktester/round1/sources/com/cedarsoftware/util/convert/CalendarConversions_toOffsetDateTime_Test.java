package com.cedarsoftware.util.convert;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Calendar;
import java.util.TimeZone;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.time.DateTimeException;
import java.util.GregorianCalendar;
import java.util.SimpleTimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toOffsetDateTime_Test {

    private Converter converter;

    // UTC+9, no DST
    private static final TimeZone TOKYO = TimeZone.getTimeZone("Asia/Tokyo");

    // UTC+1 / UTC+2 (DST)
    private static final TimeZone PARIS = TimeZone.getTimeZone("Europe/Paris");

    // UTC‑5 / UTC‑4 (DST)
    private static final TimeZone NEW_YORK = TimeZone.getTimeZone("America/New_York");

    /**
     * Calendar subclass that deliberately returns {@code null} for {@link #getTimeZone()}.
     */
    private static class CalendarWithNullTimeZone extends GregorianCalendar {

        @Override
        public TimeZone getTimeZone() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter is required by the static method signature, even though the method
        // does not actually use it.  Providing a real instance mirrors normal usage.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Helper that creates a Calendar with the supplied fields and time‑zone.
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
     * Computes the expected OffsetDateTime using the same algorithm as the method under test.
     */
    private OffsetDateTime expectedOffsetDateTime(Calendar cal) {
        ZoneOffset offset = ZoneOffset.ofTotalSeconds(cal.getTimeZone().getOffset(cal.getTimeInMillis()) / 1000);
        return cal.toInstant().atOffset(offset);
    }

    /**
     * Parses an ISO‑8601 string into an {@link OffsetDateTime}.
     */
    private static OffsetDateTime parse(String iso) {
        return OffsetDateTime.parse(iso);
    }

    /**
     * Supplies all valid conversion cases defined in the JSON.
     */
    private static Stream<Arguments> validConversionProvider() {
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone ny = TimeZone.getTimeZone("America/New_York");
        TimeZone kathmandu = TimeZone.getTimeZone("Asia/Kathmandu");
        TimeZone tokyo = TimeZone.getTimeZone("Asia/Tokyo");
        // raw offset +02:15
        TimeZone gmtPlus2_15 = TimeZone.getTimeZone("GMT+02:15");
        // actually UTC‑05:00
        TimeZone etcGmtPlus5 = TimeZone.getTimeZone("Etc/GMT+5");
        // actually UTC+03:00
        TimeZone etcGmtMinus3 = TimeZone.getTimeZone("Etc/GMT-3");
        // Helper to create a GregorianCalendar with the given zone.
        java.util.function.BiFunction<TimeZone, Calendar, Calendar> cloneCal = (tz, src) -> {
            Calendar c = Calendar.getInstance(tz);
            c.setTimeInMillis(src.getTimeInMillis());
            return c;
        };
        // 1. Standard UTC calendar
        Calendar utcCal = new GregorianCalendar(utc);
        utcCal.clear();
        utcCal.set(2023, Calendar.JANUARY, 1, 12, 0, 0);
        utcCal.set(Calendar.MILLISECOND, 0);
        // 2. New York standard offset (UTC‑05)
        Calendar nyStd = new GregorianCalendar(ny);
        nyStd.clear();
        nyStd.set(2023, Calendar.JANUARY, 1, 12, 0, 0);
        nyStd.set(Calendar.MILLISECOND, 0);
        // 3. New York DST offset (UTC‑04)
        Calendar nyDst = new GregorianCalendar(ny);
        nyDst.clear();
        nyDst.set(2023, Calendar.JULY, 1, 12, 0, 0);
        nyDst.set(Calendar.MILLISECOND, 0);
        // 4. Kathmandu (+05:45)
        Calendar kath = new GregorianCalendar(kathmandu);
        kath.clear();
        kath.set(2023, Calendar.JANUARY, 1, 12, 0, 0);
        kath.set(Calendar.MILLISECOND, 0);
        // 5. SimpleTimeZone raw +02:00 at epoch 0
        SimpleTimeZone stzPlus2 = new SimpleTimeZone(2 * 60 * 60 * 1000, "Plus2");
        Calendar stzCal = new GregorianCalendar(stzPlus2);
        stzCal.clear();
        // epoch
        stzCal.setTimeInMillis(0L);
        // 6. Epoch 0 UTC
        Calendar epochUtc = new GregorianCalendar(utc);
        epochUtc.clear();
        epochUtc.setTimeInMillis(0L);
        // 7. SimpleTimeZone with DST (+01 raw, +02 DST) during DST period
        SimpleTimeZone dstZone = new SimpleTimeZone(1 * 60 * 60 * 1000, "DSTZone");
        // DST starts last Sunday of March at 02:00, ends last Sunday of October at 03:00
        dstZone.setStartRule(Calendar.MARCH, -1, Calendar.SUNDAY, 2 * 60 * 60 * 1000);
        dstZone.setEndRule(Calendar.OCTOBER, -1, Calendar.SUNDAY, 3 * 60 * 60 * 1000);
        Calendar dstDuring = new GregorianCalendar(dstZone);
        dstDuring.clear();
        dstDuring.set(2023, Calendar.JUNE, 15, 12, 0, 0);
        dstDuring.set(Calendar.MILLISECOND, 0);
        // 8. Same SimpleTimeZone outside DST
        Calendar dstOutside = new GregorianCalendar(dstZone);
        dstOutside.clear();
        dstOutside.set(2023, Calendar.JANUARY, 15, 12, 0, 0);
        dstOutside.set(Calendar.MILLISECOND, 0);
        // 9. Half‑hour negative offset (America/St_Johns, UTC‑03:30)
        TimeZone stJohns = TimeZone.getTimeZone("America/St_Johns");
        Calendar halfNeg = new GregorianCalendar(stJohns);
        halfNeg.clear();
        halfNeg.set(2023, Calendar.FEBRUARY, 1, 8, 30, 0);
        halfNeg.set(Calendar.MILLISECOND, 0);
        // 10. Half‑hour negative offset (Pacific/Marquesas, UTC‑09:30)
        TimeZone marquesas = TimeZone.getTimeZone("Pacific/Marquesas");
        Calendar halfNeg2 = new GregorianCalendar(marquesas);
        halfNeg2.clear();
        halfNeg2.set(2023, Calendar.FEBRUARY, 1, 8, 30, 0);
        halfNeg2.set(Calendar.MILLISECOND, 0);
        // 11. Etc/GMT+5 (actually UTC‑05)
        Calendar etcPlus5 = new GregorianCalendar(etcGmtPlus5);
        etcPlus5.clear();
        etcPlus5.set(2023, Calendar.MARCH, 10, 15, 0, 0);
        etcPlus5.set(Calendar.MILLISECOND, 0);
        // 12. Etc/GMT-3 (actually UTC+03)
        Calendar etcMinus3 = new GregorianCalendar(etcGmtMinus3);
        etcMinus3.clear();
        etcMinus3.set(2023, Calendar.MARCH, 10, 15, 0, 0);
        etcMinus3.set(Calendar.MILLISECOND, 0);
        // 13. Pre‑epoch UTC‑01 (1969‑12‑31T23:00:00Z)
        Calendar preEpoch = new GregorianCalendar(utc);
        preEpoch.clear();
        preEpoch.set(1969, Calendar.DECEMBER, 31, 23, 0, 0);
        preEpoch.set(Calendar.MILLISECOND, 0);
        // 14. Pre‑epoch Asia/Tokyo (+09)
        Calendar preEpochTokyo = new GregorianCalendar(tokyo);
        preEpochTokyo.clear();
        preEpochTokyo.set(1965, Calendar.JULY, 20, 4, 30, 0);
        preEpochTokyo.set(Calendar.MILLISECOND, 0);
        // 15. GMT+02:15 (quarter‑hour offset)
        Calendar gmtPlus2_15Cal = new GregorianCalendar(gmtPlus2_15);
        gmtPlus2_15Cal.clear();
        gmtPlus2_15Cal.set(2023, Calendar.AUGUST, 15, 10, 0, 0);
        gmtPlus2_15Cal.set(Calendar.MILLISECOND, 0);
        return Stream.of(Arguments.of("Standard conversion with a GregorianCalendar in UTC", utcCal, "2023-01-01T12:00:00+00:00"), Arguments.of("Calendar in America/New_York (standard offset -05)", nyStd, "2023-01-01T12:00:00-05:00"), Arguments.of("Calendar in America/New_York (DST offset -04)", nyDst, "2023-07-01T12:00:00-04:00"), Arguments.of("Calendar in Asia/Kathmandu (+05:45)", kath, "2023-01-01T12:00:00+05:45"), Arguments.of("SimpleTimeZone raw +02:00 at epoch 0", stzCal, "1970-01-01T00:00:00+02:00"), Arguments.of("Epoch 0 UTC", epochUtc, "1970-01-01T00:00:00+00:00"), Arguments.of("SimpleTimeZone with DST active (+02)", dstDuring, "2023-06-15T12:00:00+02:00"), Arguments.of("SimpleTimeZone with DST inactive (+01)", dstOutside, "2023-01-15T12:00:00+01:00"), Arguments.of("Half‑hour negative offset America/St_Johns (-03:30)", halfNeg, "2023-02-01T08:30:00-03:30"), Arguments.of("Half‑hour negative offset Pacific/Marquesas (-09:30)", halfNeg2, "2023-02-01T08:30:00-09:30"), Arguments.of("Etc/GMT+5 (actual UTC‑05)", etcPlus5, "2023-03-10T15:00:00-05:00"), Arguments.of("Etc/GMT-3 (actual UTC+03)", etcMinus3, "2023-03-10T15:00:00+03:00"), Arguments.of("Pre‑epoch UTC (1969‑12‑31T23:00:00Z)", preEpoch, "1969-12-31T23:00:00+00:00"), Arguments.of("Pre‑epoch Asia/Tokyo (+09)", preEpochTokyo, "1965-07-20T04:30:00+09:00"), Arguments.of("GMT+02:15 quarter‑hour offset", gmtPlus2_15Cal, "2023-08-15T10:00:00+02:15"));
    }

    @Test
    void testOffsetDateTime_Tokyo_NoDst() {
        Calendar cal = createCalendar(2023, 6, 15, 12, 30, 45, 123, TOKYO);
        OffsetDateTime expected = expectedOffsetDateTime(cal);
        OffsetDateTime actual = CalendarConversions.toOffsetDateTime(cal, converter);
        assertEquals(expected, actual, "OffsetDateTime should match for Tokyo (UTC+9)");
    }

    @Test
    void testOffsetDateTime_Paris_StandardTime() {
        // 15‑Jan‑2023 is standard time (UTC+1) in Paris.
        Calendar cal = createCalendar(2023, 1, 15, 8, 0, 0, 0, PARIS);
        OffsetDateTime expected = expectedOffsetDateTime(cal);
        OffsetDateTime actual = CalendarConversions.toOffsetDateTime(cal, converter);
        assertEquals(expected, actual, "OffsetDateTime should reflect Paris standard offset (UTC+1)");
    }

    @Test
    void testOffsetDateTime_Paris_DaylightSaving() {
        // 15‑July‑2023 is daylight‑saving time (UTC+2) in Paris.
        Calendar cal = createCalendar(2023, 7, 15, 8, 0, 0, 0, PARIS);
        OffsetDateTime expected = expectedOffsetDateTime(cal);
        OffsetDateTime actual = CalendarConversions.toOffsetDateTime(cal, converter);
        assertEquals(expected, actual, "OffsetDateTime should reflect Paris DST offset (UTC+2)");
    }

    @Test
    void testOffsetDateTime_NewYork_StandardTime() {
        // 15‑Jan‑2023 is standard time (UTC‑5) in New York.
        Calendar cal = createCalendar(2023, 1, 15, 8, 0, 0, 0, NEW_YORK);
        OffsetDateTime expected = expectedOffsetDateTime(cal);
        OffsetDateTime actual = CalendarConversions.toOffsetDateTime(cal, converter);
        assertEquals(expected, actual, "OffsetDateTime should reflect New York standard offset (UTC‑5)");
    }

    @Test
    void testOffsetDateTime_NewYork_DaylightSaving() {
        // 15‑July‑2023 is daylight‑saving time (UTC‑4) in New York.
        Calendar cal = createCalendar(2023, 7, 15, 8, 0, 0, 0, NEW_YORK);
        OffsetDateTime expected = expectedOffsetDateTime(cal);
        OffsetDateTime actual = CalendarConversions.toOffsetDateTime(cal, converter);
        assertEquals(expected, actual, "OffsetDateTime should reflect New York DST offset (UTC‑4)");
    }

    @Test
    void testOffsetDateTime_NullCalendar_ThrowsNpe() {
        Assertions.assertThrows(NullPointerException.class, () -> CalendarConversions.toOffsetDateTime(null, converter), "Passing null as the source should result in NullPointerException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionProvider")
    void testValidConversions(String description, Calendar calendar, String expectedIso) {
        OffsetDateTime expected = parse(expectedIso);
        OffsetDateTime actual = CalendarConversions.toOffsetDateTime(calendar, converter);
        assertEquals(expected, actual, description);
    }

    @Test
    void testNullCalendar_throwsNPE() {
        assertThrows(NullPointerException.class, () -> CalendarConversions.toOffsetDateTime(null, converter), "Passing null as the source should result in NullPointerException");
    }

    @Test
    void testNonCalendarInput_throwsClassCastException() {
        java.util.Date date = new java.util.Date();
        assertThrows(ClassCastException.class, () -> CalendarConversions.toOffsetDateTime(date, converter), "Providing a non‑Calendar object must trigger ClassCastException");
    }

    @Test
    void testCalendarWithNullTimeZone_throwsNPE() {
        Calendar cal = new CalendarWithNullTimeZone();
        assertThrows(NullPointerException.class, () -> CalendarConversions.toOffsetDateTime(cal, converter), "A Calendar whose getTimeZone() returns null should cause NPE");
    }

    @Test
    void testOutOfRangeOffset_throwsDateTimeException() {
        // SimpleTimeZone with raw offset +20:00 (exceeds ±18:00)
        SimpleTimeZone stz = new SimpleTimeZone(20 * 60 * 60 * 1000, "Plus20");
        Calendar cal = new GregorianCalendar(stz);
        cal.clear();
        cal.setTimeInMillis(0L);
        assertThrows(DateTimeException.class, () -> CalendarConversions.toOffsetDateTime(cal, converter), "Offset beyond ±18:00 must cause DateTimeException");
    }

    @Test
    void testInstantOutOfRange_throwsDateTimeException() {
        // GregorianCalendar far in the future (year 100000)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(100_000, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        assertThrows(DateTimeException.class, () -> CalendarConversions.toOffsetDateTime(cal, converter), "Instant outside the supported range should cause DateTimeException");
    }
}
