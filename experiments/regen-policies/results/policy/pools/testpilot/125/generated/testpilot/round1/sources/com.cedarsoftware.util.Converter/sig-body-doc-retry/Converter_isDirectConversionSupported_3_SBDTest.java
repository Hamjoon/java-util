package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

public class Converter_isDirectConversionSupported_3_SBDTest {

    @Test
    public void testIsDirectConversionSupported() {
        // Direct simple conversions that are known to be supported by Cedar's Converter
        assertTrue("String -> Integer should be directly supported",
                Converter.isDirectConversionSupported(String.class, Integer.class));
        assertTrue("Integer -> String should be directly supported",
                Converter.isDirectConversionSupported(Integer.class, String.class));
        assertTrue("Integer -> Integer (identity) should be directly supported",
                Converter.isDirectConversionSupported(Integer.class, Integer.class));
        assertTrue("int (primitive) -> Integer (wrapper) should be directly supported",
                Converter.isDirectConversionSupported(int.class, Integer.class));
        assertTrue("Integer (wrapper) -> int (primitive) should be directly supported",
                Converter.isDirectConversionSupported(Integer.class, int.class));

        // Direct conversion that is actually supported (String -> Date)
        assertTrue("String -> Date should be directly supported",
                Converter.isDirectConversionSupported(String.class, Date.class));

        // Array‑to‑array conversion where component conversion is supported
        assertTrue("String[] -> Integer[] should be directly supported (array + component)",
                Converter.isDirectConversionSupported(String[].class, Integer[].class));

        // Array‑to‑array conversion where component conversion is also supported (String -> Date)
        assertTrue("String[] -> Date[] should be directly supported (array + component)",
                Converter.isDirectConversionSupported(String[].class, Date[].class));

        // Same array type should always be supported
        assertTrue("Integer[] -> Integer[] (identity) should be directly supported",
                Converter.isDirectConversionSupported(Integer[].class, Integer[].class));
    }
}
