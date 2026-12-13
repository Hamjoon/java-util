package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LongConversions;
import org.junit.Test;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class AtomicLongConversionsTest {

    // Helper to create a minimal Converter instance – the actual conversion logic
    // is not exercised by AtomicLongConversions, it is merely passed through.
    private static Converter createDummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToAtomicLongCopiesValueAndIsNewInstance() {
        AtomicLong original = new AtomicLong(12345L);
        Converter converter = createDummyConverter();

        AtomicLong result = AtomicLongConversions.toAtomicLong(original, converter);

        // Verify that the returned value matches the original
        assertEquals(original.get(), result.get());

        // Verify that a new instance is created (not the same reference)
        assertNotSame("Result should be a new AtomicLong instance", original, result);

        // Changing the original should not affect the result
        original.set(999L);
        assertEquals(12345L, result.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNullInputThrowsNPE() {
        Converter converter = createDummyConverter();
        // This will cause a NullPointerException when atomicLong.get() is invoked
        AtomicLongConversions.toAtomicLong(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongInvalidTypeThrowsClassCastException() {
        Converter converter = createDummyConverter();
        // Pass an object that is not an AtomicLong – cast will fail
        AtomicLongConversions.toAtomicLong("not an atomic long", converter);
    }

    @Test
    public void testToLocalTimeDelegatesToLongConversions() {
        // Choose a known epoch milli value that maps to a predictable LocalTime.
        // LongConversions.toLocalTime interprets the long as the number of nanos since midnight.
        // For the purpose of this test we only need to assert that the delegation passes the same long.
        long nanosSinceMidnight = 5_000_000_000L; // 5 seconds = 00:00:05
        AtomicLong atomicLong = new AtomicLong(nanosSinceMidnight);
        Converter converter = createDummyConverter();

        LocalTime expected = LongConversions.toLocalTime(nanosSinceMidnight, converter);
        LocalTime actual = AtomicLongConversions.toLocalTime(atomicLong, converter);

        assertEquals("AtomicLongConversions should return the same LocalTime as LongConversions", expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTimeNullInputThrowsNPE() {
        Converter converter = createDummyConverter();
        AtomicLongConversions.toLocalTime(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToLocalTimeInvalidTypeThrowsClassCastException() {
        Converter converter = createDummyConverter();
        AtomicLongConversions.toLocalTime("not an atomic long", converter);
    }
}
