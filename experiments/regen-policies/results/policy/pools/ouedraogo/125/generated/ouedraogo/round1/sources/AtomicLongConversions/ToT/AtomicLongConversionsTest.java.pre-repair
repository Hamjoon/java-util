package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LongConversions;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AtomicLongConversions}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal conversion paths for both {@code toAtomicLong} and {@code toLocalTime}</li>
 *   <li>Edge cases such as {@code null} inputs</li>
 *   <li>Incorrect source types that should cause {@code ClassCastException}</li>
 *   <li>Verification that a new {@link AtomicLong} instance is created (no aliasing)</li>
 *   <li>Verification that the {@code toLocalTime} method delegates correctly to {@link LongConversions}</li>
 * </ul>
 *
 * <p>No mocking frameworks are used – only real objects constructed via the public API
 * of the library are employed, as required by the task description.
 */
public class AtomicLongConversionsTest {

    /** Helper to create a minimal {@link Converter} instance. */
    private static Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor (as implied by the public API).
        return new Converter(new ConverterOptions());
    }

    /* --------------------------------------------------------------
     *  Tests for AtomicLongConversions.toAtomicLong(...)
     *  -------------------------------------------------------------- */

    @Test
    public void testToAtomicLongCreatesNewInstanceWithSameValue() {
        Converter converter = createConverter();
        AtomicLong source = new AtomicLong(12345L);

        AtomicLong result = AtomicLongConversions.toAtomicLong(source, converter);

        // Verify that the value is preserved.
        assertEquals(source.get(), result.get());

        // Verify that a *new* instance is returned (no aliasing).
        assertNotSame("Result should be a new AtomicLong instance", source, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNullInputThrowsNPE() {
        Converter converter = createConverter();
        // Passing null should cause a NullPointerException when the method attempts
        // to dereference the casted AtomicLong.
        AtomicLongConversions.toAtomicLong(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongInvalidSourceTypeThrowsClassCastException() {
        Converter converter = createConverter();
        // Any object that is not an AtomicLong will trigger a ClassCastException
        String notAnAtomicLong = "I am not an AtomicLong";
        AtomicLongConversions.toAtomicLong(notAnAtomicLong, converter);
    }

    /* --------------------------------------------------------------
     *  Tests for AtomicLongConversions.toLocalTime(...)
     *  -------------------------------------------------------------- */

    @Test
    public void testToLocalTimeDelegatesCorrectlyToLongConversions() {
        Converter converter = createConverter();

        // Choose a value that maps cleanly to a LocalTime.
        // For the purpose of this test we rely on the existing LongConversions
        // implementation (which is part of the same library) to compute the expected result.
        long nanosSinceMidnight = 5_000_000_000L; // 5 seconds after midnight
        AtomicLong source = new AtomicLong(nanosSinceMidnight);

        LocalTime expected = LongConversions.toLocalTime(nanosSinceMidnight, converter);
        LocalTime actual   = AtomicLongConversions.toLocalTime(source, converter);

        assertEquals("The LocalTime returned by AtomicLongConversions should match LongConversions",
                     expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTimeNullInputThrowsNPE() {
        Converter converter = createConverter();
        // Null input should result in a NPE when the method attempts to cast and dereference.
        AtomicLongConversions.toLocalTime(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalTimeInvalidSourceTypeThrowsClassCastException() {
        Converter converter = createConverter();
        // Passing an object of the wrong type must cause a ClassCastException.
        Integer notAtomicLong = Integer.valueOf(42);
        AtomicLongConversions.toLocalTime(notAtomicLong, converter);
    }
}
