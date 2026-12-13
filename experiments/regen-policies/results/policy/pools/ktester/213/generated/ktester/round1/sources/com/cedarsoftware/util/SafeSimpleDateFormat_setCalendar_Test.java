package com.cedarsoftware.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import org.junit.jupiter.api.Test;
import java.util.GregorianCalendar;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.text.FieldPosition;
import java.util.HashMap;
import java.text.ParsePosition;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setCalendar_Test {

    /**
     * The pattern supplied by the caller – may be {@code null} until used.
     */
    private final String _format;

    /**
     * ThreadLocal that holds, for each thread, a map from pattern strings to
     * {@code SimpleDateFormat} instances.
     */
    private static final ThreadLocal<Map<String, SimpleDateFormat>> THREAD_LOCAL = ThreadLocal.withInitial(HashMap::new);

    /**
     * Retrieves (or creates) the underlying {@code SimpleDateFormat} for the
     * current thread.  Validation of the pattern happens here, so that a
     * {@code NullPointerException} or {@code IllegalArgumentException} is
     * thrown only when the formatter is actually required.
     *
     * @return a thread‑local {@code SimpleDateFormat} instance
     * @throws NullPointerException     if the format pattern is {@code null}
     * @throws IllegalArgumentException if the pattern is syntactically invalid
     */
    private SimpleDateFormat getDateFormat() {
        if (_format == null) {
            // Defer the NPE until a formatter is really needed.
            throw new NullPointerException("Date format pattern is null");
        }
        Map<String, SimpleDateFormat> cache = THREAD_LOCAL.get();
        // computeIfAbsent will create the formatter only once per thread/pattern.
        return cache.computeIfAbsent(_format, fmt -> new SimpleDateFormat(fmt));
    }

    /**
     * Formats the given {@code Date} using the underlying formatter.
     *
     * @param date the date to format
     * @return the formatted string
     */
//     public String format(Date date) {
//         return getDateFormat().format(date, toAppendTo, pos);
//     }

    /**
     * Formats the given {@code Date} into the supplied {@code StringBuffer},
     * delegating to the underlying {@code SimpleDateFormat}.
     *
     * @param date   the date to format
     * @param toAppendTo the buffer to append to
     * @param pos    the field position (may be {@code null})
     * @return the buffer containing the formatted date
     */
    public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition pos) {
        return getDateFormat().format(date, toAppendTo, pos);
    }

    /**
     * Parses a string according to the pattern.
     *
     * @param source the string to parse
     * @param pos    the parse position
     * @return the parsed {@code Date}
     */
    public Date parse(String source, ParsePosition pos) {
        return getDateFormat().parse(source, pos);
    }

    /**
     * Sets the {@link Calendar} that the underlying {@code SimpleDateFormat}
     * should use.  Mirrors the behaviour of {@code SimpleDateFormat#setCalendar}
     * – a {@code null} argument results in a {@code NullPointerException}.
     *
     * @param calendar the calendar to set; must not be {@code null}
     * @throws NullPointerException if {@code calendar} is {@code null}
     */
    public void setCalendar(Calendar calendar) {
        if (calendar == null) {
            throw new NullPointerException("calendar is null");
        }
        getDateFormat().setCalendar(calendar);
    }

    /**
     * Retrieves the currently configured {@link Calendar} from the underlying
     * formatter.
     *
     * @return the calendar in use
     */
    public Calendar getCalendar() {
        return getDateFormat().getCalendar();
    }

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