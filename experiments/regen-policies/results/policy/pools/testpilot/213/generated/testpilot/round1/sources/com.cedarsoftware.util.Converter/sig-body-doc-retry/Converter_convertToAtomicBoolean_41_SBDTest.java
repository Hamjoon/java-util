package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicBoolean_41_SBDTest {

    @Test
    public void testConvertToAtomicBoolean() {
        // null input should return null
        assertNull(Converter.convertToAtomicBoolean(null));

        // Boolean inputs
        AtomicBoolean fromTrue = Converter.convertToAtomicBoolean(Boolean.TRUE);
        assertNotNull(fromTrue);
        assertTrue(fromTrue.get());

        AtomicBoolean fromFalse = Converter.convertToAtomicBoolean(Boolean.FALSE);
        assertNotNull(fromFalse);
        assertFalse(fromFalse.get());

        // String inputs (case‑insensitive)
        assertTrue(Converter.convertToAtomicBoolean("true").get());
        assertFalse(Converter.convertToAtomicBoolean("false").get());
        assertTrue(Converter.convertToAtomicBoolean("TrUe").get());

        // Numeric inputs (non‑zero = true, zero = false)
        assertTrue(Converter.convertToAtomicBoolean(1).get());
        assertFalse(Converter.convertToAtomicBoolean(0).get());
        assertTrue(Converter.convertToAtomicBoolean(42L).get());
        assertFalse(Converter.convertToAtomicBoolean(0.0).get());

        // Unconvertible type should throw IllegalArgumentException
        try {
            Converter.convertToAtomicBoolean(new Object());
            fail("Expected IllegalArgumentException for unsupported conversion");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
