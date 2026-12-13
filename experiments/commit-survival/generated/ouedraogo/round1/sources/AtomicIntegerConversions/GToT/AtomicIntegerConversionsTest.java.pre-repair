package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LongConversions;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class AtomicIntegerConversionsTest {

    // -----------------------------------------------------------------
    // Helper to create a minimal, functional Converter instance.
    // -----------------------------------------------------------------
    private Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        // No special configuration is required for the tests that use it.
        return new Converter(new ConverterOptions());
    }

    // -----------------------------------------------------------------
    // Tests for toAtomicInteger(Object, Converter)
    // -----------------------------------------------------------------

    @Test
    public void testToAtomicInteger_BasicConversion() {
        AtomicInteger source = new AtomicInteger(42);
        Converter converter = createConverter();

        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, converter);

        // Result must be a new instance with the same int value.
        assertNotNull(result);
        assertNotSame(source, result);
        assertEquals(source.intValue(), result.intValue());
    }

    @Test
    public void testToAtomicInteger_NullSource() {
        Converter converter = createConverter();

        try {
            AtomicIntegerConversions.toAtomicInteger(null, converter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException e) {
            // Expected – the method dereferences the casted object.
        }
    }

    @Test
    public void testToAtomicInteger_WrongSourceType() {
        Converter converter = createConverter();
        String notAnAtomic = "not an atomic integer";

        try {
            AtomicIntegerConversions.toAtomicInteger(notAnAtomic, converter);
            fail("Expected ClassCastException when source is not an AtomicInteger");
        } catch (ClassCastException e) {
            // Expected
        }
    }

    @Test
    public void testToAtomicInteger_ExtremeValues() {
        Converter converter = createConverter();

        AtomicInteger max = new AtomicInteger(Integer.MAX_VALUE);
        AtomicInteger min = new AtomicInteger(Integer.MIN_VALUE);

        AtomicInteger resultMax = AtomicIntegerConversions.toAtomicInteger(max, converter);
        AtomicInteger resultMin = AtomicIntegerConversions.toAtomicInteger(min, converter);

        assertEquals(Integer.MAX_VALUE, resultMax.intValue());
        assertEquals(Integer.MIN_VALUE, resultMin.intValue());
    }

    // -----------------------------------------------------------------
    // Tests for toLocalTime(Object, Converter)
    // -----------------------------------------------------------------

    @Test
    public void testToLocalTime_BasicConversion() {
        // Use a value that corresponds to a well‑known time of day.
        // 0 seconds -> 00:00, 3600 seconds -> 01:00, etc.
        AtomicInteger source = new AtomicInteger(3600); // 01:00:00
        Converter converter = createConverter();

        LocalTime expected = LongConversions.toLocalTime((long) source.get(), converter);
        LocalTime result   = AtomicIntegerConversions.toLocalTime(source, converter);

        assertNotNull(result);
        assertEquals(expected, result);
    }

    @Test
    public void testToLocalTime_NullSource() {
        Converter converter = createConverter();

        try {
            AtomicIntegerConversions.toLocalTime(null, converter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException e) {
            // Expected – the casted object is dereferenced.
        }
    }

    @Test
    public void testToLocalTime_NullConverter() {
        AtomicInteger source = new AtomicInteger(1234);

        try {
            AtomicIntegerConversions.toLocalTime(source, null);
            fail("Expected NullPointerException when converter is null");
        } catch (NullPointerException e) {
            // Expected – LongConversions will try to use the converter.
        }
    }

    @Test
    public void testToLocalTime_WrongSourceType() {
        Converter converter = createConverter();
        String notAnAtomic = "not an atomic integer";

        try {
            AtomicIntegerConversions.toLocalTime(notAnAtomic, converter);
            fail("Expected ClassCastException when source is not an AtomicInteger");
        } catch (ClassCastException e) {
            // Expected
        }
    }

    @Test
    public void testToLocalTime_EdgeSecondOfDay() {
        // Verify conversion around the day boundary (e.g., 86399 seconds -> 23:59:59)
        AtomicInteger source = new AtomicInteger(86_399);
        Converter converter = createConverter();

        LocalTime expected = LongConversions.toLocalTime((long) source.get(), converter);
        LocalTime result   = AtomicIntegerConversions.toLocalTime(source, converter);

        assertEquals(expected, result);
        assertEquals(23, result.getHour());
        assertEquals(59, result.getMinute());
        assertEquals(59, result.getSecond());
    }
}
