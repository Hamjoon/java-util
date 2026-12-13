package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBoolean_34_SDTest {

    @Test
    public void testConvertToBoolean() {
        // null input should return null
        assertNull(Converter.convertToBoolean(null));

        // direct Boolean instances are returned unchanged
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(Boolean.TRUE));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(Boolean.FALSE));

        // numeric values: zero => false, any non‑zero => true
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(Integer.valueOf(0)));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(Integer.valueOf(5)));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(Long.valueOf(-3)));

        // String representations (case‑insensitive)
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("true"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("TRUE"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("false"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("FALSE"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("yes"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("no"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("1"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("0"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("on"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("off"));

        // Unrecognizable strings should result in null
        assertNull(Converter.convertToBoolean("maybe"));
    }
}
