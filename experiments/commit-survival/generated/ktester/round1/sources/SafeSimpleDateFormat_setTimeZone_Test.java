package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.TimeZone;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.text.*;
import java.util.Calendar;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setTimeZone_Test {

    private static final String FORMAT = "yyyy-MM-dd";

    private static final String BASIC_FORMAT = "yyyy-MM-dd";

    private static final String CACHE_FORMAT = "MM/dd/yyyy HH:mm:ss";

    private static final String PARSE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    @BeforeEach
    void setupBeforeEach() {
        // Ensure each test runs with a clean ThreadLocal cache.
        // The cache lives inside a ThreadLocal; clearing the ThreadLocal by reflection.
        try {
            Field threadLocalField = SafeSimpleDateFormat.class.getDeclaredField("threadLocal");
            threadLocalField.setAccessible(true);
            ThreadLocal<?> tl = (ThreadLocal<?>) threadLocalField.get(null);
            if (tl != null) {
                // clear cached maps for the current thread
                tl.remove();
            }
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            // If the implementation changes, the tests still remain valid – they will just use a fresh JVM per test.
        }
    }

    @Test
    void testSetTimeZoneDelegatesToUnderlyingSimpleDateFormat() {
        // Arrange
        TimeZone tz = TimeZone.getTimeZone("UTC");
        SimpleDateFormat mockSdf = mock(SimpleDateFormat.class);
        // Mock the static getDateFormat method of SafeSimpleDateFormat
        try (MockedStatic<SafeSimpleDateFormat> mockedStatic = mockStatic(SafeSimpleDateFormat.class)) {
            // The constructor also calls getDateFormat, so we need to return the mock for both calls
            mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(FORMAT)).thenReturn(mockSdf);
            // Act
            SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(FORMAT);
            safeSdf.setTimeZone(tz);
            // Assert
            // Verify that the underlying SimpleDateFormat received the call with the exact TimeZone instance
            verify(mockSdf, times(1)).setTimeZone(tz);
        }
    }

    /* --------------------------------------------------------------
     *  Basic functionality – observable formatting changes.
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("setTimeZone forwards the TimeZone and formatting reflects UTC")
    void testBasicFunctionalityUtc() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MM/dd/yyyy HH:mm:ss");
        TimeZone utc = TimeZone.getTimeZone("UTC");
        sdf.setTimeZone(utc);
        Date instant = Date.from(java.time.Instant.parse("2023-01-01T00:00:00Z"));
        String formatted = sdf.format(instant);
        assertEquals("01/01/2023 00:00:00", formatted);
    }

    @Test
    @DisplayName("setTimeZone with null propagates NullPointerException")
    void testSetTimeZoneNullArgument() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MM/dd/yyyy HH:mm:ss");
        assertThrows(NullPointerException.class, () -> sdf.setTimeZone(null));
    }

    @Test
    @DisplayName("Changing timezone dynamically updates formatted output")
    void testDynamicTimezoneChange() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MM/dd/yyyy HH:mm:ss");
        Date instant = Date.from(java.time.Instant.parse("2023-01-01T00:00:00Z"));
        // First UTC
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        assertEquals("01/01/2023 00:00:00", sdf.format(instant));
        // Then New York (UTC‑5 in winter)
        sdf.setTimeZone(TimeZone.getTimeZone("America/New_York"));
        assertEquals("12/31/2022 19:00:00", sdf.format(instant));
    }

    @Test
    @DisplayName("Different format strings are isolated")
    void testIsolationBetweenDifferentFormats() {
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("MM/dd/yyyy HH:mm:ss");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("yyyy/MM/dd HH:mm");
        sdf1.setTimeZone(TimeZone.getTimeZone("UTC"));
        sdf2.setTimeZone(TimeZone.getTimeZone("Asia/Tokyo"));
        Date instant = Date.from(java.time.Instant.parse("2023-01-01T00:00:00Z"));
        assertEquals("01/01/2023 00:00:00", sdf1.format(instant));
        // Tokyo is +9 hours
        assertEquals("2023/01/01 09:00", sdf2.format(instant));
    }

    /* --------------------------------------------------------------
     *  Shared cache effect – two instances with same format share SDF.
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Two instances sharing the same format string share the cached SimpleDateFormat")
    void testSharedCacheEffect() {
        SafeSimpleDateFormat first = new SafeSimpleDateFormat(CACHE_FORMAT);
        SafeSimpleDateFormat second = new SafeSimpleDateFormat(CACHE_FORMAT);
        // Change timezone via first instance
        first.setTimeZone(TimeZone.getTimeZone("UTC"));
        Date instant = Date.from(java.time.Instant.parse("2023-01-01T00:00:00Z"));
        assertEquals("01/01/2023 00:00:00", second.format(instant));
        // Change timezone via second instance
        second.setTimeZone(TimeZone.getTimeZone("America/Los_Angeles"));
        // Los Angeles is UTC‑8 (standard time)
        assertEquals("12/31/2022 16:00:00", first.format(instant));
    }

    /* --------------------------------------------------------------
     *  Custom GMT offset timezone.
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Custom GMT+02:00 offset is applied correctly")
    void testCustomOffsetTimezone() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MM/dd/yyyy HH:mm:ss");
        sdf.setTimeZone(TimeZone.getTimeZone("GMT+02:00"));
        // 1970-01-01T00:00:00Z
        Date epoch = new Date(0);
        assertEquals("01/01/1970 02:00:00", sdf.format(epoch));
    }

    /* --------------------------------------------------------------
     *  Parsing behaviour with different time zones.
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Parsing respects the formatter's timezone (UTC)")
    void testParsingUtc() throws ParseException {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(PARSE_FORMAT);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        Date parsed = sdf.parse("2023-03-10 12:00:00");
        assertEquals(1678459200000L, parsed.getTime());
    }

    @Test
    @DisplayName("Parsing respects the formatter's timezone (America/New_York)")
    void testParsingNewYork() throws ParseException {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(PARSE_FORMAT);
        sdf.setTimeZone(TimeZone.getTimeZone("America/New_York"));
        Date parsed = sdf.parse("2023-03-10 12:00:00");
        // 12:00 EST = 17:00 UTC (5 hour offset)
        assertEquals(1678477200000L, parsed.getTime());
    }

    /* --------------------------------------------------------------
     *  DST transition handling.
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Formatting during a DST gap yields the next valid local time")
    void testDstGapFormatting() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MM/dd/yyyy HH:mm:ss");
        sdf.setTimeZone(TimeZone.getTimeZone("America/New_York"));
        // 2023-03-12 07:30:00 UTC -> 02:30 EST (non‑existent), should become 03:30 EDT
        Date instant = Date.from(java.time.Instant.parse("2023-03-12T07:30:00Z"));
        assertEquals("03/12/2023 03:30:00", sdf.format(instant));
    }

    /* --------------------------------------------------------------
     *  Idempotent calls.
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Calling setTimeZone twice with the same instance is harmless")
    void testIdempotentCalls() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MM/dd/yyyy HH:mm:ss");
        TimeZone utc = TimeZone.getTimeZone("UTC");
        sdf.setTimeZone(utc);
        // second call
        sdf.setTimeZone(utc);
        Date instant = Date.from(java.time.Instant.parse("2023-01-01T00:00:00Z"));
        assertEquals("01/01/2023 00:00:00", sdf.format(instant));
    }

    /* --------------------------------------------------------------
     *  Interaction with setCalendar.
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("setTimeZone overrides a timezone previously set via setCalendar")
    void testSetCalendarThenSetTimeZone() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MM/dd/yyyy HH:mm:ss");
        // Calendar initially in GMT
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        sdf.setCalendar(cal);
        // Now change timezone to Tokyo
        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Tokyo"));
        Date epoch = new Date(0);
        assertEquals("01/01/1970 09:00:00", sdf.format(epoch));
    }

    /* --------------------------------------------------------------
     *  Invalid internal state – null format string.
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Null internal format string leads to NullPointerException on setTimeZone")
    void testNullInternalFormatString() throws Exception {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        // Force the private _format field to null via reflection
        Field fmtField = SafeSimpleDateFormat.class.getDeclaredField("_format");
        fmtField.setAccessible(true);
        fmtField.set(sdf, null);
        assertThrows(NullPointerException.class, () -> sdf.setTimeZone(TimeZone.getTimeZone("UTC")));
    }
}
