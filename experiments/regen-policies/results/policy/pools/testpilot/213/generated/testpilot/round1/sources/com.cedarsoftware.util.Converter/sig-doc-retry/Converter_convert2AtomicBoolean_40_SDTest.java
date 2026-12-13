package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class Converter_convert2AtomicBoolean_40_SDTest {

    @Test
    public void testConvert2AtomicBoolean() {
        // null should give false
        AtomicBoolean abNull = Converter.convert2AtomicBoolean(null);
        assertNotNull(abNull);
        assertFalse(abNull.get());

        // Boolean values
        assertTrue(Converter.convert2AtomicBoolean(Boolean.TRUE).get());
        assertFalse(Converter.convert2AtomicBoolean(Boolean.FALSE).get());

        // String values – the current Converter implementation does NOT interpret strings,
        // so they should default to false
        assertFalse(Converter.convert2AtomicBoolean("true").get());
        assertFalse(Converter.convert2AtomicBoolean("false").get());
        assertFalse(Converter.convert2AtomicBoolean("TRUE").get());
        assertFalse(Converter.convert2AtomicBoolean("FALSE").get());

        // Numeric values – zero is false, any non‑zero is true
        assertTrue(Converter.convert2AtomicBoolean(1).get());
        assertFalse(Converter.convert2AtomicBoolean(0).get());
        assertTrue(Converter.convert2AtomicBoolean(2L).get());
        assertFalse(Converter.convert2AtomicBoolean(0L).get());
        assertTrue(Converter.convert2AtomicBoolean(0.1d).get());
        assertFalse(Converter.convert2AtomicBoolean(0.0d).get());

        // An object that cannot be converted should default to false
        assertFalse(Converter.convert2AtomicBoolean(new Object()).get());
    }
}
