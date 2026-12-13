package com.cedarsoftware.util;

import java.text.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_format_Test {

    private static Stream<Arguments> standardFormattingProvider() {
        return Stream.of(
                Arguments.of("yyyy-MM-dd", Instant.parse("2023-01-15T00:00:00Z"), "", new FieldPosition(0), "2023-01-15"),
                Arguments.of("yyyy-MM-dd", Instant.parse("2023-01-15T12:34:56Z"), "Date: ", new FieldPosition(0), "Date: 2023-01-15"),
                Arguments.of("MM/dd/yyyy", Instant.parse("2023-12-31T00:00:00Z"), "", new FieldPosition(0), "12/31/2023"),
                Arguments.of("EEE, MMM d, ''yy", Instant.parse("2023-07-04T00:00:00Z"), "", new FieldPosition(0), "Tue, Jul 4, '23")
        );
    }

    @Test
    void format_DelegatesToUnderlyingSimpleDateFormat() {
        // ----- GIVEN ---------------------------------------------------------
        String pattern = "yyyy-MM-dd";
        // 1970‑01‑01 00:00:00 GMT
        Date date = new Date(0L);
        StringBuffer toAppendTo = new StringBuffer();
        FieldPosition fp = new FieldPosition(0);
        SimpleDateFormat mockSdf = mock(SimpleDateFormat.class);
        StringBuffer expectedResult = new StringBuffer("1970-01-01");
        when(mockSdf.format(date, toAppendTo, fp)).thenReturn(expectedResult);

        // Mock the static factory method SafeSimpleDateFormat.getDateFormat(...)
        try (MockedStatic<SafeSimpleDateFormat> staticMock = mockStatic(SafeSimpleDateFormat.class)) {
            staticMock.when(() -> SafeSimpleDateFormat.getDateFormat(pattern)).thenReturn(mockSdf);

            // ----- WHEN ------------------------------------------------------
            SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(pattern);
            StringBuffer actualResult = safeSdf.format(date, toAppendTo, fp);

            // ----- THEN ------------------------------------------------------
            staticMock.verify(() -> SafeSimpleDateFormat.getDateFormat(pattern));
            verify(mockSdf, times(1)).format(date, toAppendTo, fp);
            assertSame(expectedResult, actualResult,
                    "SafeSimpleDateFormat.format should return the StringBuffer produced by the underlying SimpleDateFormat");
        }
    }

    @ParameterizedTest(name = "[{index}] pattern={0} date={1} buffer=\"{2}\"")
    @MethodSource("standardFormattingProvider")
    void format_StandardPatterns(String pattern, Instant instant, String initialBuffer, FieldPosition fp, String expected) {
        Date date = Date.from(instant);
        StringBuffer sb = new StringBuffer(initialBuffer);
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        StringBuffer result = sdf.format(date, sb, fp);
        assertEquals(expected, result.toString(),
                () -> "Formatted output does not match for pattern " + pattern);
    }

    @Test
    void format_NullDate_ThrowsNPE() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertThrows(NullPointerException.class,
                () -> sdf.format(null, new StringBuffer(), new FieldPosition(0)),
                "Null date should cause NullPointerException");
    }

    @Test
    void format_NullStringBuffer_ThrowsNPE() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        Date date = new Date();
        assertThrows(NullPointerException.class,
                () -> sdf.format(date, null, new FieldPosition(0)),
                "Null StringBuffer should cause NullPointerException");
    }

    @Test
    void format_NullFieldPosition_ThrowsNPE() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        Date date = new Date();
        assertThrows(NullPointerException.class,
                () -> sdf.format(date, new StringBuffer(), null),
                "Null FieldPosition should cause NullPointerException");
    }

    @Test
    void format_InvalidPattern_ThrowsIllegalArgumentException() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("@@@invalid@@@");
        Date date = new Date();
        assertThrows(IllegalArgumentException.class,
                () -> sdf.format(date, new StringBuffer(), new FieldPosition(0)),
                "Invalid pattern should cause IllegalArgumentException");
    }

    @Test
    void format_ConcurrentAccess_AllThreadsReceiveSameResult() throws Exception {
        final String pattern = "yyyy-MM-dd";
        final Instant instant = Instant.parse("2023-08-15T00:00:00Z");
        final Date date = Date.from(instant);
        final int threadCount = 10;
        final SafeSimpleDateFormat shared = new SafeSimpleDateFormat(pattern);
        Callable<String> task = () -> {
            StringBuffer sb = new StringBuffer();
            shared.format(date, sb, new FieldPosition(0));
            return sb.toString();
        };
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<String>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(task));
        }
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        for (Future<String> f : futures) {
            assertEquals("2023-08-15", f.get(), "All threads should receive the same formatted string");
        }
    }

    @Test
    void format_TimezoneChangeDoesNotAffectResult() {
        String pattern = "yyyy-MM-dd HH:mm:ss Z";
        Instant instant = Instant.parse("2023-01-01T12:00:00Z");
        Date date = Date.from(instant);
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        // First format – capture baseline
        StringBuffer sb1 = new StringBuffer();
        sdf.format(date, sb1, new FieldPosition(0));
        String first = sb1.toString();
        // Change the timezone of the SafeSimpleDateFormat (should be ignored)
        sdf.setTimeZone(TimeZone.getTimeZone("GMT+5"));
        StringBuffer sb2 = new StringBuffer();
        sdf.format(date, sb2, new FieldPosition(0));
        String second = sb2.toString();
        assertEquals(first, second, "Changing the SafeSimpleDateFormat's timezone must not affect the formatted output");
        assertEquals("2023-01-01 12:00:00 +0000", first, "Expected UTC representation regardless of timezone change");
    }

    @Test
    void format_FieldPositionYearAccuracy() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        Date date = Date.from(Instant.parse("2023-04-05T00:00:00Z"));
        FieldPosition fp = new FieldPosition(DateFormat.YEAR_FIELD);
        StringBuffer sb = new StringBuffer();
        sdf.format(date, sb, fp);
        assertAll(
                () -> assertEquals(0, fp.getBeginIndex(), "Year begin index"),
                () -> assertEquals(4, fp.getEndIndex(), "Year end index")
        );
    }

    @Test
    void format_FieldPositionDayOfMonthAccuracy() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("dd/MM/yyyy");
        Date date = Date.from(Instant.parse("2023-12-31T00:00:00Z"));
        // Use DATE_FIELD for day of month (the correct constant in DateFormat)
        FieldPosition fp = new FieldPosition(DateFormat.DATE_FIELD);
        StringBuffer sb = new StringBuffer();
        sdf.format(date, sb, fp);
        assertAll(
                () -> assertEquals(0, fp.getBeginIndex(), "Day begin index"),
                () -> assertEquals(2, fp.getEndIndex(), "Day end index")
        );
    }

    @Test
    void format_NegativeEpochDate() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        // 1969‑12‑31 00:00:00 UTC
        Date date = new Date(-86_400_000L);
        StringBuffer sb = new StringBuffer();
        sdf.format(date, sb, new FieldPosition(0));
        assertEquals("1969-12-31", sb.toString(),
                "Formatting a negative‑epoch date should produce the correct string");
    }

    @Test
    void format_MillisecondPrecision() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        Instant instant = Instant.parse("2023-03-10T15:20:30.123Z");
        Date date = Date.from(instant);
        StringBuffer sb = new StringBuffer();
        sdf.format(date, sb, new FieldPosition(0));
        assertEquals("2023-03-10 15:20:30.123", sb.toString(),
                "Pattern with SSS should retain millisecond precision");
    }

    @Test
    void format_CalendarSettingIgnored() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        // Set a calendar in a non‑UTC zone (Asia/Tokyo, UTC+9)
        Calendar tokyoCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo"));
        sdf.setCalendar(tokyoCal);
        Date date = Date.from(Instant.parse("2023-01-01T00:00:00Z"));
        StringBuffer sb = new StringBuffer();
        sdf.format(date, sb, new FieldPosition(0));
        // The formatter should still output the UTC date because the underlying
        // SimpleDateFormat does not inherit the SafeSimpleDateFormat's calendar.
        assertEquals("2023-01-01", sb.toString(),
                "Changing the SafeSimpleDateFormat's calendar must not affect formatting");
    }

    @Test
    void format_TimestampSubclass() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        // 2023‑03‑10 15:20:30.123 UTC
        Timestamp ts = new Timestamp(1_678_492_830_123L);
        StringBuffer sb = new StringBuffer();
        sdf.format(ts, sb, new FieldPosition(0));
        assertEquals("2023-03-10 15:20:30.123", sb.toString(),
                "Timestamp subclass should be formatted correctly");
    }

    @Test
    void format_NullPattern_ThrowsNPE() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(null);
        Date date = new Date(0L);
        assertThrows(NullPointerException.class,
                () -> sdf.format(date, new StringBuffer(), new FieldPosition(0)),
                "Null pattern should propagate NullPointerException from SimpleDateFormat");
    }
}