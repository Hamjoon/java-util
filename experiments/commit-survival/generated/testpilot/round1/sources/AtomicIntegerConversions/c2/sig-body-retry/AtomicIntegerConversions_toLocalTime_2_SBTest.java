package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.LongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class AtomicIntegerConversions_toLocalTime_2_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – a normal AtomicInteger value and a real Converter instance
        AtomicInteger atomic = new AtomicInteger(12_345);
        ConverterOptions options = new ConverterOptions(); // default options
        Converter converter = new Converter(options);      // default, no special configuration needed

        // Act – invoke the method under test
        LocalTime actual = AtomicIntegerConversions.toLocalTime(atomic, converter);

        // Assert – the result must be identical to the LongConversions delegate
        LocalTime expected = LongConversions.toLocalTime((long) atomic.get(), converter);
        assertEquals("AtomicIntegerConversions should delegate to LongConversions correctly", expected, actual);

        // Additional check – passing a non‑AtomicInteger should result in a ClassCastException
        try {
            AtomicIntegerConversions.toLocalTime("not an atomic", converter);
            fail("Expected ClassCastException when the source object is not an AtomicInteger");
        } catch (ClassCastException ignored) {
            // Expected path
        }
    }
}
