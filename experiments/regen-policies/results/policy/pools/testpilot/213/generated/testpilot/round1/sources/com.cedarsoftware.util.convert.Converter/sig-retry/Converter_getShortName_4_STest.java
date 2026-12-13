package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Map;

/**
 * Tests for the static method {@link Converter#getShortName(Class)}.
 */
public class Converter_getShortName_4_STest {

    // a simple inner class to test inner‑class name handling
    static class SampleInner {}

    @Test
    public void testGetShortName() {
        // regular class
        assertEquals("ArrayList", Converter.getShortName(ArrayList.class));

        // primitive type
        assertEquals("int", Converter.getShortName(int.class));
        assertEquals("boolean", Converter.getShortName(boolean.class));

        // one‑dimensional primitive array
        assertEquals("int[]", Converter.getShortName(int[].class));

        // multi‑dimensional primitive array
        assertEquals("int[][]", Converter.getShortName(int[][].class));

        // object array
        assertEquals("String[]", Converter.getShortName(String[].class));

        // inner class (static nested class)
        // Converter.getShortName returns only the simple name for static nested classes
        assertEquals("SampleInner", Converter.getShortName(SampleInner.class));

        // interface inner class (Map.Entry)
        assertEquals("Map.Entry", Converter.getShortName(Map.Entry.class));
    }
}
