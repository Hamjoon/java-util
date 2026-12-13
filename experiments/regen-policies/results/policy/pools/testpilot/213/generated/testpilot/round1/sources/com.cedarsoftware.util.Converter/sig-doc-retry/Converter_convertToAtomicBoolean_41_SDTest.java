package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicBoolean_41_SDTest {

    @Test
    public void testConvertToAtomicBoolean() {
        // null input should return null
        assertNull(Converter.convertToAtomicBoolean(null));

        // Boolean inputs
        assertTrue(Converter.convertToAtomicBoolean(Boolean.TRUE).get());
        assertFalse(Converter.convertToAtomicBoolean(Boolean.FALSE).get());

        // AtomicBoolean input should be returned unchanged (value‑wise)
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean fromAtomic = Converter.convertToAtomicBoolean(original);
        // The original implementation creates a new AtomicBoolean, so we verify the value rather than identity
        assertEquals("AtomicBoolean value should be preserved", original.get(), fromAtomic.get());

        // String inputs (case‑insensitive)
        assertTrue(Converter.convertToAtomicBoolean("true").get());
        assertTrue(Converter.convertToAtomicBoolean("TRUE").get());
        assertFalse(Converter.convertToAtomicBoolean("false").get());
        assertFalse(Converter.convertToAtomicBoolean("FALSE").get());

        // Numeric inputs (zero = false, non‑zero = true)
        assertTrue(Converter.convertToAtomicBoolean(1).get());
        assertTrue(Converter.convertToAtomicBoolean(12345).get());
        assertFalse(Converter.convertToAtomicBoolean(0).get());

        // Unrecognised strings default to false (Boolean.parseBoolean behaviour)
        assertFalse(Converter.convertToAtomicBoolean("yes").get());
        assertFalse(Converter.convertToAtomicBoolean("nope").get());

        // Ensure a non‑null result for a valid conversion
        assertNotNull(Converter.convertToAtomicBoolean("true"));
    }
}
