package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getShortName_4_STest {

    @Test
    public void testGetShortName() {
        // Simple top‑level class
        assertEquals("String", Converter.getShortName(String.class));

        // Primitive type
        assertEquals("int", Converter.getShortName(int.class));

        // Primitive array type
        assertEquals("int[]", Converter.getShortName(int[].class));

        // Object array type
        assertEquals("String[]", Converter.getShortName(String[].class));

        // Inner class (static nested interface in java.util.Map)
        assertEquals("Entry", Converter.getShortName(java.util.Map.Entry.class));

        // Anonymous class – should return the short name of the generated class (e.g., "1")
        // We only verify that it does not return the full package name.
        Object anon = new Object() {};
        String shortName = Converter.getShortName(anon.getClass());
        assertNotNull(shortName);
        assertFalse("Short name should not contain a dot", shortName.contains("."));
    }
}
