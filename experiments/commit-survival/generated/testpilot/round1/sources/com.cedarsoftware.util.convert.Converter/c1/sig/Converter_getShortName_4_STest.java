package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_getShortName_4_STest {

    // Simple inner class to test inner‑class handling
    static class MyInner {}

    @Test
    public void testGetShortName() {
        // primitives
        assertEquals("int", Converter.getShortName(int.class));
        assertEquals("boolean", Converter.getShortName(boolean.class));
        // wrapper / regular classes
        assertEquals("Integer", Converter.getShortName(Integer.class));
        assertEquals("String", Converter.getShortName(String.class));
        // arrays (single and multi‑dimensional)
        assertEquals("int[]", Converter.getShortName(int[].class));
        assertEquals("String[][]", Converter.getShortName(String[][].class));
        // inner class
        assertEquals("MyInner", Converter.getShortName(MyInner.class));
    }
}
