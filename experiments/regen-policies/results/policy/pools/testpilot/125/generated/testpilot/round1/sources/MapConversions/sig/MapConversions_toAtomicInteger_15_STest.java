package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

public class MapConversions_toAtomicInteger_15_STest {

    @Test
    public void testToAtomicInteger() {
        // Simple numeric conversion from Integer
        AtomicInteger fromInt = MapConversions.toAtomicInteger(42, null);
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match the Integer input", 42, fromInt.get());

        // Conversion from a numeric String
        AtomicInteger fromString = MapConversions.toAtomicInteger("123", null);
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicInteger value should match the numeric String input", 123, fromString.get());

        // Conversion from a Long (should be narrowed to int)
        AtomicInteger fromLong = MapConversions.toAtomicInteger(9876543210L, null);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("AtomicInteger value should be the int value of the Long input", (int) 9876543210L, fromLong.get());

        // Null input should result in null output
        AtomicInteger fromNull = MapConversions.toAtomicInteger(null, null);
        assertNull("Conversion of null should return null", fromNull);
    }
}
