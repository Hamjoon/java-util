package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicInteger_36_SBTest {

    @Test
    public void testConvertToAtomicInteger() {
        // Convert from Integer
        AtomicInteger fromInt = Converter.convertToAtomicInteger(Integer.valueOf(42));
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match Integer input", 42, fromInt.get());

        // Convert from numeric String
        AtomicInteger fromString = Converter.convertToAtomicInteger("123");
        assertNotNull("Conversion from String should not be null", fromString);
        assertEquals("AtomicInteger value should match numeric String input", 123, fromString.get());

        // Convert from an existing AtomicInteger (value should be preserved)
        AtomicInteger original = new AtomicInteger(7);
        AtomicInteger fromAtomic = Converter.convertToAtomicInteger(original);
        assertNotNull("Conversion from AtomicInteger should not be null", fromAtomic);
        assertEquals("AtomicInteger value should be preserved", 7, fromAtomic.get());
        // The converter may return a new instance with the same value, so we only check equality of the value.
        // If the implementation changes to return the same instance, this test will still pass.
        // assertSame is intentionally omitted.

        // Convert from null (should return null)
        assertNull("Conversion from null should return null", Converter.convertToAtomicInteger(null));
    }
}
