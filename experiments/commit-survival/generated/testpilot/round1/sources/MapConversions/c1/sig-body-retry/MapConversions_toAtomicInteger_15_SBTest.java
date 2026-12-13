package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapConversions_toAtomicInteger_15_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Use the real Converter implementation with default options.
        // The library already knows how to convert Number and String → Integer.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Convert a plain Number
        AtomicInteger fromNumber = MapConversions.toAtomicInteger(7, converter);
        assertNotNull("Conversion from Number should not be null", fromNumber);
        assertEquals("AtomicInteger value should match the Number input", 7, fromNumber.get());

        // 2. Convert a numeric String
        AtomicInteger fromString = MapConversions.toAtomicInteger("12", converter);
        assertNotNull("Conversion from String should not be null", fromString);
        assertEquals("AtomicInteger value should match the parsed String input", 12, fromString.get());

        // 3. Pass an existing AtomicInteger (should be returned unchanged in value)
        AtomicInteger original = new AtomicInteger(3);
        AtomicInteger fromAtomic = MapConversions.toAtomicInteger(original, converter);
        assertNotNull("Conversion from AtomicInteger should not be null", fromAtomic);
        assertEquals("AtomicInteger value should be preserved", 3, fromAtomic.get());

        // 4. Null input should result in null output (per MapConversions contract)
        AtomicInteger fromNull = MapConversions.toAtomicInteger(null, converter);
        assertNull("Conversion from null should return null", fromNull);
    }
}
