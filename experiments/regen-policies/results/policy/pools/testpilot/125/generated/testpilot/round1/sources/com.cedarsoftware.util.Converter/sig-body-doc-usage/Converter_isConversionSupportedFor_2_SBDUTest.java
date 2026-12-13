package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

/**
 * Tests for {@link Converter#isConversionSupportedFor(Class, Class)}.
 */
public class Converter_isConversionSupportedFor_2_SBDUTest {

    @Test
    public void testIsConversionSupportedFor() {
        // Simple direct conversion: String -> Integer
        assertTrue("String should be convertible to Integer", 
                Converter.isConversionSupportedFor(String.class, Integer.class));

        // Simple direct conversion: String -> Date (built‑in JDK type conversion)
        assertTrue("String should be convertible to Date", 
                Converter.isConversionSupportedFor(String.class, Date.class));

        // Inherited conversion: Integer (source) -> Number (target) – assignable
        assertTrue("Integer should be convertible to Number via inheritance", 
                Converter.isConversionSupportedFor(Integer.class, Number.class));

        // Array conversion where component conversion is supported: String[] -> Integer[]
        assertTrue("String[] should be convertible to Integer[] (component conversion supported)", 
                Converter.isConversionSupportedFor(String[].class, Integer[].class));

        // Array conversion where component conversion is NOT supported: String[] -> Thread[]
        assertFalse("String[] should NOT be convertible to Thread[] (component conversion unsupported)", 
                Converter.isConversionSupportedFor(String[].class, Thread[].class));

        // Completely unsupported conversion: String -> Thread
        assertFalse("String should NOT be convertible to Thread", 
                Converter.isConversionSupportedFor(String.class, Thread.class));
    }
}
