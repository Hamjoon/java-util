package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link AtomicLongConversions}.
 *
 * The suite covers:
 * <ul>
 *   <li>Normal (happy‑path) usage of each conversion method.</li>
 *   <li>Edge‑case handling such as {@code null} arguments and wrong source types.</li>
 *   <li>Verification that a new {@link AtomicLong} instance is created (no aliasing).</li>
 *   <li>Verification that the {@code toLocalTime} conversion forwards the underlying {@code long}
 *       value to {@link LongConversions#toLocalTime(long, Converter)}.</li>
 * </ul>
 *
 * No mocking frameworks are used – all objects are created via their public constructors
 * as required by the problem statement.
 */
public class AtomicLongConversionsTest {

    // -------------------------------------------------------------------------
    // Helper – a simple, reusable Converter instance
    // -------------------------------------------------------------------------
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    // -------------------------------------------------------------------------
    // 1. Tests for toAtomicLong(Object, Converter)
    // -------------------------------------------------------------------------

    /**
     * Basic happy‑path test: an {@link AtomicLong} with a positive value should be
     * converted to a new {@link AtomicLong} containing the same value.
     */
    @Test
    public void testToAtomicLong_HappyPath() {
        AtomicLong source = new AtomicLong(12345L);
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, CONVERTER);

        // The numeric value must be preserved
        assertEquals(source.get(), result.get());

        // Must be a *different* instance (no aliasing)
        assertNotSame("Result should be a new AtomicLong, not the original instance", source, result);
    }

    /**
     * Edge case: passing {@code null} as the source object must result in a
     * {@link NullPointerException}. The method performs a direct cast, so the
     * NPE occurs before any custom logic.
     */
    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullSource() {
        AtomicLongConversions.toAtomicLong(null, CONVERTER);
    }

    /**
     * Edge case: passing {@code null} as the {@link Converter} should also raise
     * a {@link NullPointerException}. The method does not use the converter,
     * but the signature requires a non‑null argument to stay consistent with the
     * conversion framework.
     */
    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullConverter() {
        AtomicLong source = new AtomicLong(0L);
        AtomicLongConversions.toAtomicLong(source, null);
    }

    /**
     * Edge case: providing an object that is *not* an {@link AtomicLong}
     * must cause a {@link ClassCastException} because the method casts the
     * argument directly.
     */
    @Test(expected = ClassCastException.class)
    public void testToAtomicLong_WrongSourceType() {
        String notAnAtomicLong = "I am not an AtomicLong";
        AtomicLongConversions.toAtomicLong(notAnAtomicLong, CONVERTER);
    }

    // -------------------------------------------------------------------------
    // 2. Tests for toLocalTime(Object, Converter)
    // -------------------------------------------------------------------------

    /**
     * Basic happy‑path test: an {@link AtomicLong} representing a number of
     * nanoseconds since midnight is converted to a {@link LocalTime}. The
     * expected {@code LocalTime} is obtained by delegating to the same
     * {@link LongConversions#toLocalTime(long, Converter)} method that the
     * production code uses.
     */
    @Test
    public void testToLocalTime_HappyPath() {
        // Choose a value that maps cleanly to a known LocalTime.
        // 10 hours, 15 minutes, 30 seconds, 123456789 nanoseconds
        long nanosSinceMidnight = 10L * 60 * 60 * 1_000_000_000L
                                 + 15L * 60 * 1_000_000_000L
                                 + 30L * 1_000_000_000L
                                 + 123_456_789L;
        AtomicLong source = new AtomicLong(nanosSinceMidnight);

        LocalTime expected = LongConversions.toLocalTime(nanosSinceMidnight, CONVERTER);
        LocalTime actual   = AtomicLongConversions.toLocalTime(source, CONVERTER);

        assertEquals("LocalTime should be correctly derived from the atomic long value", expected, actual);
    }

    /**
     * Edge case: {@code null} source should throw {@link NullPointerException}
     * because of the unchecked cast.
     */
    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullSource() {
        AtomicLongConversions.toLocalTime(null, CONVERTER);
    }

    /**
     * Edge case: {@code null} converter should throw {@link NullPointerException}
     * when the underlying {@code LongConversions.toLocalTime} method attempts to
     * use it.
     */
    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullConverter() {
        AtomicLong source = new AtomicLong(0L);
        AtomicLongConversions.toLocalTime(source, null);
    }

    /**
     * Edge case: source object of the wrong type (e.g., {@link Long}) must
     * result in a {@link ClassCastException}.
     */
    @Test(expected = ClassCastException.class)
    public void testToLocalTime_WrongSourceType() {
        Long notAtomic = Long.valueOf(42L);
        AtomicLongConversions.toLocalTime(notAtomic, CONVERTER);
    }

    /**
     * Additional edge case: very large values that exceed a day's nanosecond
     * range. {@link LongConversions#toLocalTime} is expected to wrap or throw,
     * but the test asserts that the method forwards the value unchanged.
     * The exact behaviour depends on the implementation of {@code LongConversions},
     * so we only verify that no unexpected exception is thrown and that the
     * result matches a direct call to the delegate.
     */
    @Test
    public void testToLocalTime_LargeValue() {
        long hugeNanos = Long.MAX_VALUE; // far beyond a single day
        AtomicLong source = new AtomicLong(hugeNanos);

        // The delegate may normalize, truncate or throw – we just compare results.
        LocalTime expected = LongConversions.toLocalTime(hugeNanos, CONVERTER);
        LocalTime actual   = AtomicLongConversions.toLocalTime(source, CONVERTER);

        assertEquals("Result should be identical to direct LongConversions call", expected, actual);
    }
}
