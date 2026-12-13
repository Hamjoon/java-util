package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.GregorianCalendar;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setCalendar_Test {

    /**
     * Verifies that {@code setCalendar} updates the calendar used by the internal
     * {@link SimpleDateFormat} instance. The formatted output should match that of a
     * regular {@link SimpleDateFormat} configured with the same calendar.
     */
    @Test
    void setCalendar_delegatesToUnderlyingDateFormat() {
        // GIVEN – a format pattern and a calendar with a known time zone and date
        String pattern = "yyyy-MM-dd HH:mm:ss Z";
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // start from a clean state
        calendar.clear();
        // 2020‑01‑02 03:04:05 UTC
        calendar.set(2020, Calendar.JANUARY, 2, 3, 4, 5);
        Date instant = calendar.getTime();
        // AND – a SafeSimpleDateFormat instance for the same pattern
        SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(pattern);
        // WHEN – the calendar is set on the SafeSimpleDateFormat
        safeSdf.setCalendar(calendar);
        String actual = safeSdf.format(instant);
        // THEN – formatting with a plain SimpleDateFormat configured the same way yields the same result
        SimpleDateFormat plainSdf = new SimpleDateFormat(pattern);
        plainSdf.setCalendar(calendar);
        String expected = plainSdf.format(instant);
        assertEquals(expected, actual, "SafeSimpleDateFormat should produce the same output as SimpleDateFormat when the calendar is set");
    }

    /**
     * Verifies that a {@code null} argument results in a {@link NullPointerException},
     * matching the behaviour of {@link SimpleDateFormat#setCalendar(Calendar)}.
     */
    @Test
    void setCalendar_nullArgument_throwsNullPointerException() {
        // GIVEN
        SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> safeSdf.setCalendar(null), "Calling setCalendar(null) should throw NullPointerException");
    }

    /**
     * {@code SafeSimpleDateFormat} constructed with a {@code null} format string should
     * propagate the {@link NullPointerException} thrown by {@code SimpleDateFormat}
     * when {@code setCalendar} attempts to obtain the underlying formatter.
     */
    @Test
    void setCalendar_nullFormat_throwsNullPointerException() {
        // GIVEN – a SafeSimpleDateFormat with a null format pattern
        SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(null);
        Calendar cal = new GregorianCalendar();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> safeSdf.setCalendar(cal), "setCalendar should throw NullPointerException when the SafeSimpleDateFormat was created with a null format");
    }

    /**
     * An invalid date pattern (e.g., malformed syntax) should cause
     * {@link IllegalArgumentException} to be thrown from the underlying
     * {@link SimpleDateFormat} creation, and this exception must be propagated by
     * {@code setCalendar}.
     */
    @Test
    void setCalendar_invalidFormat_throwsIllegalArgumentException() {
        // GIVEN – a SafeSimpleDateFormat with an invalid pattern
        String invalidPattern = "@@@invalid@@@";
        SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(invalidPattern);
        Calendar cal = new GregorianCalendar();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> safeSdf.setCalendar(cal), "setCalendar should propagate IllegalArgumentException for an invalid format pattern");
    }
}
