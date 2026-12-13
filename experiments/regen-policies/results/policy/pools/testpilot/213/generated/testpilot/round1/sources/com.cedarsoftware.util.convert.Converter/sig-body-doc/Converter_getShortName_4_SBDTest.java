package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getShortName_4_SBDTest {

    @Test
    public void testGetShortName() {
        // Simple non‑array class – should return the simple name
        assertEquals("String", Converter.getShortName(String.class));

        // java.sql.Date – special case, should return the fully‑qualified name
        assertEquals("java.sql.Date", Converter.getShortName(java.sql.Date.class));

        // Array of a reference type – component simple name + "[]"
        assertEquals("String[]", Converter.getShortName(String[].class));

        // Array of a primitive type – component simple name + "[]"
        assertEquals("int[]", Converter.getShortName(int[].class));

        // Another primitive array (byte[]) – also component simple name + "[]"
        assertEquals("byte[]", Converter.getShortName(byte[].class));
    }
}
