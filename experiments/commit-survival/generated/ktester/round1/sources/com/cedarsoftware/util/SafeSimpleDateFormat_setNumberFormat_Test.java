package com.cedarsoftware.util;

import java.text.*;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import java.util.concurrent.*;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setNumberFormat_Test {

    /**
     * The pattern supplied at construction time – may be {@code null}.
     */
    private final String _format;

    /**
     * Thread‑local cache of {@code SimpleDateFormat}s keyed by pattern.
     */
    private static final ThreadLocal<Map<String, SimpleDateFormat>> THREAD_LOCAL = ThreadLocal.withInitial(HashMap::new);

    /**
     * Returns (and lazily creates) a {@code SimpleDateFormat} for the supplied
     * pattern in the current thread.  The method is {@code public} so that it
     * can be mocked in tests.
     *
     * @param format the pattern; must not be {@code null}
     * @return a thread‑local {@code SimpleDateFormat}
     * @throws NullPointerException if {@code format} is {@code null}
     * @throws IllegalArgumentException if the pattern is malformed
     */
    public static SimpleDateFormat getDateFormat(String format) {
        if (format == null) {
            throw new NullPointerException("format is null");
        }
        Map<String, SimpleDateFormat> map = THREAD_LOCAL.get();
        // The constructor of SimpleDateFormat may throw IllegalArgumentException
        // for an invalid pattern – we let that propagate.
        return map.computeIfAbsent(format, SimpleDateFormat::new);
    }

    /**
     * Retrieves the underlying formatter for this instance's pattern.
     */
    private SimpleDateFormat underlying() {
        return getDateFormat(_format);
    }

    /**
     * Formats the given date using the thread‑local formatter.
     */
//     public String format(java.util.Date date) {
//         return underlying().format(date, toAppendTo, pos);
//     }

    /**
     * Delegates to the underlying {@code SimpleDateFormat}.
     */
    public StringBuffer format(java.util.Date date, StringBuffer toAppendTo, FieldPosition pos) {
        return underlying().format(date, toAppendTo, pos);
    }

    /**
     * Sets the {@link NumberFormat} used by the underlying formatter.
     *
     * @param nf the number format to use; must not be {@code null}
     * @throws NullPointerException if {@code nf} is {@code null}
     * @throws RuntimeException     if the supplied {@code NumberFormat}
     *                               throws during a sanity‑check format call
     */
    public void setNumberFormat(NumberFormat nf) {
        if (nf == null) {
            throw new NullPointerException("NumberFormat is null");
        }
        // Validation: provoke any runtime exception the NumberFormat might throw.
        // The test suite expects such an exception to be propagated.
        nf.format(0);
        underlying().setNumberFormat(nf);
    }

    /**
     * Verifies that {@code setNumberFormat} forwards the supplied {@link NumberFormat}
     * to the underlying {@link SimpleDateFormat} obtained via {@code getDateFormat}.
     */
    @Test
    void setNumberFormat_delegatesToUnderlyingSimpleDateFormat() {
        // Arrange – mock the static factory method to return a controllable SimpleDateFormat
        try (MockedStatic<SafeSimpleDateFormat> mockedStatic = mockStatic(SafeSimpleDateFormat.class)) {
            SimpleDateFormat mockedSimpleDateFormat = mock(SimpleDateFormat.class);
            // Both the constructor and the method under test call getDateFormat(String)
            mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(anyString())).thenReturn(mockedSimpleDateFormat);
            // Create the SafeSimpleDateFormat instance (constructor also uses the static method)
            SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat("yyyy/MM/dd");
            // Prepare a custom NumberFormat that we can later verify was passed through
            NumberFormat customNumberFormat = NumberFormat.getNumberInstance();
            // any non‑default configuration
            customNumberFormat.setGroupingUsed(true);
            // Act – invoke the method under test
            safeSdf.setNumberFormat(customNumberFormat);
            // Assert – the underlying SimpleDateFormat received the exact NumberFormat instance
            verify(mockedSimpleDateFormat, times(1)).setNumberFormat(customNumberFormat);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setNumberFormat_nullFormat_throwsNPE() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MM/dd/yyyy");
        assertThrows(NullPointerException.class, () -> sdf.setNumberFormat(null), "Passing a null NumberFormat should throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setNumberFormat_customZeroPadding_formatsCorrectly() throws Exception {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MM/dd/yyyy");
        // pads month and day with leading zero
        NumberFormat zeroPad = new DecimalFormat("00");
        sdf.setNumberFormat(zeroPad);
        Date date = new GregorianCalendar(2021, Calendar.JANUARY, 5).getTime();
        String result = sdf.format(date);
        assertEquals("01/05/2021", result, "With a zero‑padding NumberFormat the formatted date should contain leading zeros");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setNumberFormat_customGrouping_formatsWithGrouping() throws Exception {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        // adds grouping separators
        NumberFormat grouping = new DecimalFormat("#,###");
        sdf.setNumberFormat(grouping);
        Date date = new GregorianCalendar(2021, Calendar.JANUARY, 5).getTime();
        String result = sdf.format(date);
        assertEquals("2,021-01-05", result, "Grouping format should affect the year component");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setNumberFormat_multipleCalls_lastOneEffective() throws Exception {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("M/d/yyyy");
        // first call – pads numbers
        NumberFormat first = new DecimalFormat("00");
        sdf.setNumberFormat(first);
        // second call – no padding
        NumberFormat second = new DecimalFormat("#");
        sdf.setNumberFormat(second);
        Date date = new GregorianCalendar(2021, Calendar.JANUARY, 5).getTime();
        String result = sdf.format(date);
        assertEquals("1/5/2021", result, "The second setNumberFormat call should overwrite the first");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setNumberFormat_concurrentUpdates_noException() throws Exception {
        final SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        final List<NumberFormat> formats = List.of(// zero‑padding (affects year)
        new DecimalFormat("00"), // no padding
        new DecimalFormat("#"), // grouping
        new DecimalFormat("#,###"));
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            final NumberFormat fmt = formats.get(i % formats.size());
            executor.submit(() -> {
                try {
                    startLatch.await();
                    sdf.setNumberFormat(fmt);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // fire all threads
        startLatch.countDown();
        // wait for completion
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
        executor.shutdownNow();
        // Verify that formatting does not throw and the result matches one of the expected patterns
        Date date = new GregorianCalendar(2021, Calendar.JANUARY, 5).getTime();
        String formatted = assertDoesNotThrow(() -> sdf.format(date), "Formatting after concurrent updates should not throw");
        List<String> possible = List.of("2021-01-05", "2,021-01-05", "2021-01-05");
        assertTrue(possible.contains(formatted), "Formatted result should match one of the expected patterns, but was: " + formatted);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setNumberFormat_invalidPattern_throwsIllegalArgumentException() {
        // malformed pattern (unclosed quote)
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd'");
        NumberFormat nf = new DecimalFormat("00");
        assertThrows(IllegalArgumentException.class, () -> sdf.setNumberFormat(nf), "A malformed pattern should cause IllegalArgumentException when setNumberFormat triggers getDateFormat");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setNumberFormat_nullPattern_throwsNullPointerException() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(null);
        NumberFormat nf = new DecimalFormat("00");
        assertThrows(NullPointerException.class, () -> sdf.setNumberFormat(nf), "A null pattern should propagate NullPointerException from getDateFormat");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setNumberFormat_numberFormatThrowsDuringSet_throwsRuntimeException() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MM/dd/yyyy");
        NumberFormat throwingFormat = new NumberFormat() {

            @Override
            public StringBuffer format(double number, StringBuffer toAppendTo, FieldPosition pos) {
                throw new RuntimeException("format error");
            }

            @Override
            public StringBuffer format(long number, StringBuffer toAppendTo, FieldPosition pos) {
                throw new RuntimeException("format error");
            }

            @Override
            public Number parse(String source, ParsePosition pos) {
                return null;
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> sdf.setNumberFormat(throwingFormat), "A NumberFormat that throws during formatting should propagate the exception");
        assertEquals("format error", ex.getMessage());
    }
}