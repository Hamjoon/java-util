package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SDUTest {

    @Test
    public void testIsConversionSupportedFor() {
        // Direct conversion that the library knows about (String -> Integer)
        assertTrue("String should be convertible to Integer", 
                Converter.isConversionSupportedFor(String.class, Integer.class));

        // Inherited conversion – source is a subclass of target (Integer -> Number)
        assertTrue("Integer should be convertible to its superclass Number", 
                Converter.isConversionSupportedFor(Integer.class, Number.class));

        // Interface inheritance – source implements target interface (ArrayList -> List)
        assertTrue("ArrayList should be convertible to List (interface inheritance)", 
                Converter.isConversionSupportedFor(ArrayList.class, List.class));

        // Array conversion where component conversion is supported (String[] -> Integer[])
        assertTrue("String[] should be convertible to Integer[] (component conversion supported)", 
                Converter.isConversionSupportedFor(String[].class, Integer[].class));

        // Array conversion where component conversion is NOT supported (String[] -> Thread[])
        assertFalse("String[] should NOT be convertible to Thread[] (component conversion unsupported)", 
                Converter.isConversionSupportedFor(String[].class, Thread[].class));

        // Completely unsupported conversion (String -> Thread)
        assertFalse("String should NOT be convertible to Thread (no conversion defined)", 
                Converter.isConversionSupportedFor(String.class, Thread.class));
    }
}
