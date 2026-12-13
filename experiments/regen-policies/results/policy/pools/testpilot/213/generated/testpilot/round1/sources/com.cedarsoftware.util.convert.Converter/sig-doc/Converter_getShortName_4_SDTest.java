package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;
import java.util.ArrayList;

/**
 * Tests for {@link Converter#getShortName(Class)}.
 */
public class Converter_getShortName_4_SDTest {

    @Test
    public void testGetShortName() {
        // Specific array type – primitive int[]
        assertEquals("int[]", Converter.getShortName(int[].class));

        // General array type – object array
        assertEquals("String[]", Converter.getShortName(String[].class));

        // java.sql.Date must be returned with its fully‑qualified name
        assertEquals("java.sql.Date", Converter.getShortName(Date.class));

        // Regular (non‑array) class – simple name only
        assertEquals("ArrayList", Converter.getShortName(ArrayList.class));
    }
}
