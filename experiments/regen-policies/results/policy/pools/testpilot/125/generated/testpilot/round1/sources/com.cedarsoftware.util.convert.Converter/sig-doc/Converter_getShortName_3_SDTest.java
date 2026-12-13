package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getShortName_3_SDTest {

    @Test
    public void testGetShortName() {
        // Specific primitive array type – should return the custom short name
        assertEquals("int[]", Converter.getShortName(int[].class));

        // General object array – component simple name + "[]"
        assertEquals("String[]", Converter.getShortName(String[].class));

        // java.sql.Date – should return fully‑qualified name
        assertEquals("java.sql.Date", Converter.getShortName(java.sql.Date.class));

        // Regular class – simple name
        assertEquals("ArrayList", Converter.getShortName(java.util.ArrayList.class));

        // Primitive type (non‑array) – simple name
        assertEquals("int", Converter.getShortName(int.class));
    }
}
