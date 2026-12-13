package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toZonedDateTime_Test {

    /**
     * Shared Converter used by all test methods.
     */
    private static Converter converter;

    /**
     * Calendar instance that will be (re)created before each test.
     */
    private Calendar calendar;

    /**
     * Simple subclass of {@link GregorianCalendar} used to verify that subclasses work.
     */
    private static class MyCalendar extends GregorianCalendar {

        MyCalendar(TimeZone tz) {
            super(tz);
        }
    }

    /**
     * Calendar whose {@code getTimeInMillis()} deliberately throws an exception.
     * This causes {@code Calendar#toInstant()} (which is final) to throw the same exception.
     */
    private static class FaultyInstantCalendar extends GregorianCalendar {

        @Override
        public long getTimeInMillis() {
            throw new IllegalStateException("Intentional failure in toInstant()");
        }
    }

    /**
     * Calendar that both returns a {@code null} {@link TimeZone} and throws in {@code getTimeInMillis()}.
     */
    private static class BrokenCalendar extends GregorianCalendar {

        @Override
        public TimeZone getTimeZone() {
            return null;
        }

        @Override
        public long getTimeInMillis() {
            throw new IllegalStateException("Broken toInstant()");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // No special configuration is required for the tests; a null Converter is sufficient.
        converter = null;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh GregorianCalendar for every test.
        // The concrete subclass does not matter – CalendarConversions only uses the
        // Calendar API (toInstant() and getTimeZone()).
        calendar = new GregorianCalendar();
    }

    @AfterEach
    void teardownAfterEach() {
        // No mutable static state to clean up; method kept for symmetry.
        calendar = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared Converter reference.
        converter = null;
    }

    private static Stream<Arguments> validConversionProvider() {
        // 1. UTC GregorianCalendar at the Unix epoch
        Calendar utcEpoch = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcEpoch.setTimeInMillis(0L);
        ZonedDateTime utcEpochExpected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.of("UTC"));
        // 2. GregorianCalendar set to 2023‑07‑15 10:30:45 in America/New_York
        Calendar ny = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));
        ny.set(2023, Calendar.JULY, 15, 10, 30, 45);
        ny.set(Calendar.MILLISECOND, 0);
        ZonedDateTime nyExpected = ZonedDateTime.of(2023, 7, 15, 10, 30, 45, 0, ZoneId.of("America/New_York"));
        // 3. GregorianCalendar with GMT+05:30 offset
        TimeZone plus0530 = TimeZone.getTimeZone("GMT+05:30");
        Calendar plus = new GregorianCalendar(plus0530);
        plus.set(2022, Calendar.DECEMBER, 1, 8, 15, 0);
        plus.set(Calendar.MILLISECOND, 0);
        ZonedDateTime plusExpected = ZonedDateTime.of(2022, 12, 1, 8, 15, 0, 0, ZoneId.of("GMT+05:30"));
        // 4. Custom Calendar subclass (MyCalendar) with Asia/Tokyo
        Calendar myCal = new MyCalendar(TimeZone.getTimeZone("Asia/Tokyo"));
        myCal.set(2024, Calendar.JANUARY, 1, 12, 0, 0);
        myCal.set(Calendar.MILLISECOND, 0);
        ZonedDateTime myCalExpected = ZonedDateTime.of(2024, 1, 1, 12, 0, 0, 0, ZoneId.of("Asia/Tokyo"));
        return Stream.of(arguments("UTC GregorianCalendar at Unix epoch", utcEpoch, utcEpochExpected), arguments("GregorianCalendar 2023-07-15 10:30:45 America/New_York", ny, nyExpected), arguments("GregorianCalendar 2022-12-01 08:15:00 GMT+05:30", plus, plusExpected), arguments("Custom MyCalendar subclass Asia/Tokyo", myCal, myCalExpected));
    }

    @Test
    void toZonedDateTime_WithUtcTimeZone_ShouldMatchCalendarInstantAndZone() {
        // GIVEN
        calendar.setTimeZone(TimeZone.getTimeZone("UTC"));
        // 2022‑01‑01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        calendar.setTimeInMillis(epochMilli);
        // WHEN
        ZonedDateTime result = CalendarConversions.toZonedDateTime(calendar, converter);
        // THEN
        assertNotNull(result, "Resulting ZonedDateTime must not be null");
        assertEquals(ZoneId.of("UTC"), result.getZone(), "Zone must be UTC");
        assertEquals(epochMilli, result.toInstant().toEpochMilli(), "Instant must match the Calendar's instant");
    }

    @Test
    void toZonedDateTime_WithNewYorkTimeZone_ShouldPreserveZoneAndInstant() {
        // GIVEN
        calendar.setTimeZone(TimeZone.getTimeZone("America/New_York"));
        // 2022‑01‑01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        calendar.setTimeInMillis(epochMilli);
        // WHEN
        ZonedDateTime result = CalendarConversions.toZonedDateTime(calendar, converter);
        // THEN
        assertNotNull(result);
        assertEquals(ZoneId.of("America/New_York"), result.getZone(), "Zone must be America/New_York");
        // The instant (UTC) must stay the same regardless of the zone.
        assertEquals(epochMilli, result.toInstant().toEpochMilli(), "Instant must be identical to the Calendar's instant");
    }

    @Test
    void toZonedDateTime_NullCalendar_ShouldThrowNullPointerException() {
        // GIVEN
        Calendar nullCalendar = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CalendarConversions.toZonedDateTime(nullCalendar, converter), "Passing a null Calendar should result in NPE");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionProvider")
    void toZonedDateTime_ValidConversions(String description, Calendar cal, ZonedDateTime expected) {
        // WHEN
        ZonedDateTime result = CalendarConversions.toZonedDateTime(cal, null);
        // THEN
        assertNotNull(result, description);
        assertEquals(expected, result, description);
    }

    @Test
    void toZonedDateTime_NegativeEpoch_ShouldHandlePre1970Date() {
        // GIVEN: 1969‑12‑31T23:59:59.999Z  (epoch -1 ms)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(-1L);
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(-1L), ZoneId.of("UTC"));
        // WHEN
        ZonedDateTime result = CalendarConversions.toZonedDateTime(cal, null);
        // THEN
        assertEquals(expected, result);
    }

    @Test
    void toZonedDateTime_FarFutureEpoch_ShouldConvertLongMaxValue() {
        // GIVEN: Long.MAX_VALUE milliseconds since epoch, UTC zone
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(Long.MAX_VALUE);
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(Long.MAX_VALUE), ZoneId.of("UTC"));
        // WHEN
        ZonedDateTime result = CalendarConversions.toZonedDateTime(cal, null);
        // THEN
        assertEquals(expected, result);
    }

    @Test
    void toZonedDateTime_DstSpringForwardGap_ShouldRollForward() {
        // GIVEN: 2023‑03‑12 02:30:00 in America/New_York (non‑existent)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));
        cal.setLenient(true);
        cal.set(2023, Calendar.MARCH, 12, 2, 30, 0);
        cal.set(Calendar.MILLISECOND, 0);
        // WHEN
        ZonedDateTime result = CalendarConversions.toZonedDateTime(cal, null);
        // THEN
        // Calendar rolls forward to 03:30 with offset -04:00
        ZonedDateTime expected = ZonedDateTime.of(2023, 3, 12, 3, 30, 0, 0, ZoneId.of("America/New_York"));
        assertEquals(expected, result);
    }

    @Test
    void toZonedDateTime_DstFallBackAmbiguous_ShouldPickEarlierOffset() {
        // GIVEN: 2023‑11‑05 01:30:00 in America/New_York (ambiguous)
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));
        cal.setLenient(true);
        cal.set(2023, Calendar.NOVEMBER, 5, 1, 30, 0);
        cal.set(Calendar.MILLISECOND, 0);
        // WHEN
        ZonedDateTime result = CalendarConversions.toZonedDateTime(cal, null);
        // THEN
        // The earlier offset is still DST (UTC‑4)
        ZonedDateTime expected = ZonedDateTime.of(2023, 11, 5, 1, 30, 0, 0, ZoneId.of("America/New_York"));
        assertEquals(expected, result);
        // Verify that the offset is -04:00 (DST) rather than -05:00
        assertEquals(ZoneOffset.of("-04:00"), result.getOffset(), "During fall‑back the earlier occurrence should retain the DST offset");
    }

    @Test
    void toZonedDateTime_InvalidFromType_ShouldThrowClassCastException() {
        // GIVEN
        String notACalendar = "I am not a calendar";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CalendarConversions.toZonedDateTime(notACalendar, null), "Passing a non‑Calendar object must result in ClassCastException");
    }

    @Test
    void toZonedDateTime_CalendarWithNullTimeZone_ShouldThrowNullPointerException() {
        // GIVEN: a Calendar whose getTimeZone() returns null
        Calendar mock = org.mockito.Mockito.mock(Calendar.class);
        org.mockito.Mockito.when(mock.toInstant()).thenReturn(Instant.now());
        org.mockito.Mockito.when(mock.getTimeZone()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CalendarConversions.toZonedDateTime(mock, null), "Null TimeZone should cause NullPointerException");
    }

    @Test
    void toZonedDateTime_CalendarSubclassThrowingInToInstant_ShouldPropagateException() {
        // GIVEN
        Calendar faulty = new FaultyInstantCalendar();
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CalendarConversions.toZonedDateTime(faulty, null), "Exception from toInstant() must be propagated");
        assertEquals("Intentional failure in toInstant()", ex.getMessage());
    }

    @Test
    void toZonedDateTime_BrokenCalendar_NullTimeZoneAndFaultyInstant_ShouldPropagateFirstException() {
        // GIVEN: subclass that throws in getTimeInMillis() but also returns null timezone.
        // According to Java evaluation order, getTimeInMillis() (used by toInstant()) is evaluated first,
        // so the IllegalStateException is expected.
        Calendar broken = new BrokenCalendar();
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CalendarConversions.toZonedDateTime(broken, null), "The exception from toInstant() should be observed first");
        assertEquals("Broken toInstant()", ex.getMessage());
    }
}
