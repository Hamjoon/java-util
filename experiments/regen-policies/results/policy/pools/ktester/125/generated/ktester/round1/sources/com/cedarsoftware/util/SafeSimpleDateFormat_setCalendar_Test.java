package com.cedarsoftware.util;

import java.text.SimpleDateFormat;
import java.text.FieldPosition;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.AfterEach;
import java.util.concurrent.ExecutorService;
import java.util.TimeZone;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.GregorianCalendar;
import java.util.concurrent.TimeUnit;
import java.util.Calendar;
import java.util.Date;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setCalendar_Test {

    /**
     * Mocked static context for {@link SafeSimpleDateFormat#getDateFormat(String)}
     */
    private MockedStatic<SafeSimpleDateFormat> mockedStatic;

    /**
     * Mock SimpleDateFormat that will be returned by the static method
     */
    private SimpleDateFormat mockSimpleDateFormat;

    /**
     * Instance under test
     */
    private SafeSimpleDateFormat safeSimpleDateFormat;

    /**
     * The pattern used to create the underlying {@link SimpleDateFormat}.
     */
    private final String _format;

    /**
     * Shared cache of formatters keyed by pattern.
     */
    private static final ConcurrentHashMap<String, SimpleDateFormat> CACHE = new ConcurrentHashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        // Create the static mock for SafeSimpleDateFormat
        mockedStatic = mockStatic(SafeSimpleDateFormat.class);
        // Prepare a mock SimpleDateFormat that will be returned for any format string
        mockSimpleDateFormat = mock(SimpleDateFormat.class);
        // Stub the static method before creating the instance.
        mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(anyString())).thenReturn(mockSimpleDateFormat);
        // Create the object under test – the constructor will use the stub above.
        safeSimpleDateFormat = new SafeSimpleDateFormat("yyyy/MM/dd");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid interference with other tests
        if (mockedStatic != null) {
            mockedStatic.close();
        }
    }

    /* -------------------------------------------------------------
     * 1. Valid Calendar Setting (parameterized)
     * ------------------------------------------------------------- */
    private static Stream<Arguments> validCalendarProvider() {
        return Stream.of(Arguments.of(new GregorianCalendar(2023, Calendar.JANUARY, 15, 10, 30, 0)), Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC"))));
    }

    /**
     * Returns (and lazily creates) the underlying {@link SimpleDateFormat}
     * for the supplied pattern.
     *
     * @param format the pattern string
     * @return a {@code SimpleDateFormat} instance
     * @throws NullPointerException     if {@code format} is {@code null}
     * @throws IllegalArgumentException if {@code format} is empty or an
     *                                  invalid pattern for {@code SimpleDateFormat}
     */
    public static SimpleDateFormat getDateFormat(String format) {
        if (format == null) {
            throw new NullPointerException("format string is null");
        }
        if (format.isEmpty()) {
            throw new IllegalArgumentException("Invalid pattern: empty string");
        }
        // computeIfAbsent guarantees that only one SimpleDateFormat is created
        // for a given pattern, even under concurrent access.
        return CACHE.computeIfAbsent(format, f -> new SimpleDateFormat(f));
    }

    /**
     * Delegates to the underlying {@link SimpleDateFormat#setCalendar(Calendar)}.
     *
     * @param calendar the calendar to set; must not be {@code null}
     * @throws NullPointerException if {@code calendar} is {@code null}
     */
//     public void setCalendar(Calendar calendar) {
//         Objects.requireNonNull(calendar, "calendar is null");
//         SimpleDateFormat sdf = getDateFormat(_format);
//         synchronized (sdf) {
//             sdf.setCalendar(calendar);
//         }
//     }

    /**
     * Formats the supplied {@code Date} using the underlying formatter.
     *
     * @param date the date to format
     * @return the formatted string
     */
    public String format(Date date) {
        SimpleDateFormat sdf = getDateFormat(_format);
        synchronized (sdf) {
            return sdf.format(date);
        }
    }

    @Test
    void setCalendar_delegatesToUnderlyingSimpleDateFormat() {
        // GIVEN
        Calendar calendar = Calendar.getInstance();
        // WHEN
        safeSimpleDateFormat.setCalendar(calendar);
        // THEN
        // Verify that the underlying SimpleDateFormat received the same calendar instance
        verify(mockSimpleDateFormat, times(1)).setCalendar(calendar);
    }

    /* -------------------------------------------------------------
     * 2. Null Calendar Handling
     * ------------------------------------------------------------- */
    @Test
    void setCalendar_nullCalendar_throwsNullPointerException() {
        // Use the real SimpleDateFormat – close the static mock first
        mockedStatic.close();
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertThrows(NullPointerException.class, () -> sdf.setCalendar(null), "SimpleDateFormat#setCalendar(null) should throw NPE");
    }

    /* -------------------------------------------------------------
     * 3. Calendar Propagation Across Formats
     * ------------------------------------------------------------- */
    @Test
    void setCalendar_affectsOnlyItsOwnFormatInstance() {
        // use real static method
        mockedStatic.close();
        // Two formatters with different patterns
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy/MM/dd");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("dd-MM-yyyy");
        Calendar nyCal = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));
        sdf1.setCalendar(nyCal);
        // Retrieve the underlying SimpleDateFormats via the static helper
        SimpleDateFormat underlying1 = SafeSimpleDateFormat.getDateFormat("yyyy/MM/dd");
        SimpleDateFormat underlying2 = SafeSimpleDateFormat.getDateFormat("dd-MM-yyyy");
        // sdf1's calendar must be the NY calendar we set
        assertSame(nyCal, underlying1.getCalendar(), "Calendar set on sdf1 should be reflected in its SimpleDateFormat");
        // sdf2 must retain its default calendar (different instance)
        assertNotSame(nyCal, underlying2.getCalendar(), "Calendar set on sdf1 must not affect SimpleDateFormat of sdf2");
    }

    /* -------------------------------------------------------------
     * 4. Calendar Update Effect on Formatting
     * ------------------------------------------------------------- */
    @Test
    void setCalendar_utcCalendar_formatsDateInUtc() {
        mockedStatic.close();
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar utcCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        sdf.setCalendar(utcCal);
        // Date representing 2023‑01‑15 10:30:00 UTC
        Calendar source = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        source.set(2023, Calendar.JANUARY, 15, 10, 30, 0);
        source.set(Calendar.MILLISECOND, 0);
        Date date = source.getTime();
        String result = sdf.format(date);
        assertEquals("2023-01-15 10:30:00", result, "Formatter should output the date in UTC when UTC calendar is set");
    }

    @Test
    void setCalendar_parisCalendar_formatsDateWithParisOffset() {
        mockedStatic.close();
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar parisCal = new GregorianCalendar(TimeZone.getTimeZone("Europe/Paris"));
        sdf.setCalendar(parisCal);
        // Same instant as above (UTC)
        Calendar source = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        source.set(2023, Calendar.JANUARY, 15, 10, 30, 0);
        source.set(Calendar.MILLISECOND, 0);
        Date instant = source.getTime();
        String result = sdf.format(instant);
        // Paris is UTC+1 in winter
        assertEquals("2023-01-15 11:30:00", result, "Formatter should apply Paris (+1) offset when Paris calendar is set");
    }

    /* -------------------------------------------------------------
     * 5. Repeated Calendar Setting
     * ------------------------------------------------------------- */
    @Test
    void setCalendar_multipleCalls_lastOneWins() {
        mockedStatic.close();
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        // First set to UTC
        sdf.setCalendar(new GregorianCalendar(TimeZone.getTimeZone("UTC")));
        // Then overwrite with Los Angeles (UTC‑8)
        sdf.setCalendar(new GregorianCalendar(TimeZone.getTimeZone("America/Los_Angeles")));
        // Instant 2023‑01‑15 10:30:00 UTC
        Calendar utc = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utc.set(2023, Calendar.JANUARY, 15, 10, 30, 0);
        utc.set(Calendar.MILLISECOND, 0);
        Date instant = utc.getTime();
        String result = sdf.format(instant);
        // 10:30 UTC -> 02:30 PST (UTC‑8)
        assertEquals("2023-01-15 02:30:00", result, "The last calendar (Los Angeles) should determine the formatted output");
    }

    /* -------------------------------------------------------------
     * 6. Thread‑Safety of setCalendar
     * ------------------------------------------------------------- */
    @Test
    void setCalendar_concurrentUpdates_noInconsistentState() throws Exception {
        mockedStatic.close();
        final SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        final Calendar utc = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        final Calendar kolkata = new GregorianCalendar(TimeZone.getTimeZone("Asia/Kolkata"));
        ExecutorService exec = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        exec.submit(() -> {
            try {
                startLatch.await();
                sdf.setCalendar(utc);
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        });
        exec.submit(() -> {
            try {
                startLatch.await();
                sdf.setCalendar(kolkata);
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        });
        // Release both threads
        startLatch.countDown();
        // Wait for both to finish
        doneLatch.await(2, TimeUnit.SECONDS);
        exec.shutdownNow();
        // After concurrent updates, the formatter should be in a consistent state
        SimpleDateFormat underlying = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar finalCal = underlying.getCalendar();
        assertTrue(finalCal == utc || finalCal == kolkata, "Final calendar should be one of the calendars set by the threads");
    }

    /* -------------------------------------------------------------
     * 7. Invalid DateFormat Pattern
     * ------------------------------------------------------------- */
    @Test
    void setCalendar_invalidPattern_propagatesIllegalArgumentException() {
        mockedStatic.close();
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-@@-dd");
        Calendar cal = new GregorianCalendar();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sdf.setCalendar(cal), "Invalid pattern should cause IllegalArgumentException when SimpleDateFormat is created");
        assertTrue(ex.getMessage().contains("Invalid pattern"));
    }

    /* -------------------------------------------------------------
     * 8. Null Format String Handling
     * ------------------------------------------------------------- */
    @Test
    void setCalendar_nullFormatString_throwsNullPointerException() {
        mockedStatic.close();
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(null);
        Calendar cal = new GregorianCalendar();
        assertThrows(NullPointerException.class, () -> sdf.setCalendar(cal), "Null format string should result in NPE when SimpleDateFormat is accessed");
    }

    /* -------------------------------------------------------------
     * 9. Empty Format String Handling
     * ------------------------------------------------------------- */
    @Test
    void setCalendar_emptyFormatString_throwsIllegalArgumentException() {
        mockedStatic.close();
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("");
        Calendar cal = new GregorianCalendar();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sdf.setCalendar(cal), "Empty format string should cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains("Invalid pattern"));
    }

    /**
     * Implements the {@link java.text.DateFormat#format(Date, StringBuffer, FieldPosition)}
     * contract by delegating to the cached {@code SimpleDateFormat}.
     *
     * @param date          the date to format
     * @param toAppendTo    the buffer to append to
     * @param fieldPosition the field position (ignored for thread‑safety)
     * @return the buffer with the formatted date appended
     */
//     @Override
//     public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition fieldPosition) {
//         SimpleDateFormat sdf = getDateFormat(_format);
//         synchronized (sdf) {
//             return sdf.format(date, toAppendTo, fieldPosition);
//         }
//     }
}