package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicBoolean_40_STest {

    @Test
    public void testConvertToAtomicBoolean() {
        // null input should return null
        assertNull(Converter.convertToAtomicBoolean(null));

        // Boolean true
        AtomicBoolean result = Converter.convertToAtomicBoolean(Boolean.TRUE);
        assertNotNull(result);
        assertTrue(result.get());

        // Boolean false
        result = Converter.convertToAtomicBoolean(Boolean.FALSE);
        assertNotNull(result);
        assertFalse(result.get());

        // String "true" (case‑insensitive)
        result = Converter.convertToAtomicBoolean("true");
        assertNotNull(result);
        assertTrue(result.get());

        // String "false"
        result = Converter.convertToAtomicBoolean("false");
        assertNotNull(result);
        assertFalse(result.get());

        // Numeric zero -> false
        result = Converter.convertToAtomicBoolean(0);
        assertNotNull(result);
        assertFalse(result.get());

        // Numeric non‑zero -> true
        result = Converter.convertToAtomicBoolean(42);
        assertNotNull(result);
        assertTrue(result.get());

        // Existing AtomicBoolean should preserve its value
        AtomicBoolean original = new AtomicBoolean(true);
        result = Converter.convertToAtomicBoolean(original);
        assertNotNull(result);
        // The returned AtomicBoolean should have the same boolean value as the original.
        // The implementation may return a new instance, so we only assert value equality.
        assertEquals("Converter should preserve the boolean value of the given AtomicBoolean",
                     original.get(), result.get());
    }
}
