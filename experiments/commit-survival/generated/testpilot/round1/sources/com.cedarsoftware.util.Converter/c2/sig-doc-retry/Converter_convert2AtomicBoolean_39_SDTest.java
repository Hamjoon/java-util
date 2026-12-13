package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class Converter_convert2AtomicBoolean_39_SDTest {

    @Test
    public void testConvert2AtomicBoolean() {
        // null should produce an AtomicBoolean with value false
        AtomicBoolean ab = Converter.convert2AtomicBoolean(null);
        assertNotNull(ab);
        assertFalse(ab.get());

        // Boolean true / false
        ab = Converter.convert2AtomicBoolean(Boolean.TRUE);
        assertTrue(ab.get());

        ab = Converter.convert2AtomicBoolean(Boolean.FALSE);
        assertFalse(ab.get());

        // String values (case‑insensitive)
        ab = Converter.convert2AtomicBoolean("true");
        assertTrue(ab.get());

        ab = Converter.convert2AtomicBoolean("TRUE");
        assertTrue(ab.get());

        ab = Converter.convert2AtomicBoolean("false");
        assertFalse(ab.get());

        ab = Converter.convert2AtomicBoolean("FaLsE");
        assertFalse(ab.get());

        // Numeric values – zero is false, any non‑zero is true
        ab = Converter.convert2AtomicBoolean(0);
        assertFalse(ab.get());

        ab = Converter.convert2AtomicBoolean(0L);
        assertFalse(ab.get());

        ab = Converter.convert2AtomicBoolean(42);
        assertTrue(ab.get());

        ab = Converter.convert2AtomicBoolean(-7);
        assertTrue(ab.get());

        // Already an AtomicBoolean – should preserve the underlying value
        AtomicBoolean original = new AtomicBoolean(true);
        ab = Converter.convert2AtomicBoolean(original);
        assertTrue(ab.get());

        original = new AtomicBoolean(false);
        ab = Converter.convert2AtomicBoolean(original);
        assertFalse(ab.get());

        // Unrecognised type – should throw IllegalArgumentException (as per current implementation)
        try {
            Converter.convert2AtomicBoolean(new Object());
            fail("Expected IllegalArgumentException for unsupported source type");
        } catch (IllegalArgumentException ignored) {
            // expected outcome
        }
    }
}
