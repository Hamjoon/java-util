package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class Converter_isDirectConversionSupported_3_SBDUTest {

    @Test
    public void testIsDirectConversionSupported() {
        // -----------------------------------------------------------------
        // 1. Simple direct conversion (String -> Integer) – should be true
        // -----------------------------------------------------------------
        assertTrue("String → Integer should be a direct conversion",
                Converter.isDirectConversionSupported(String.class, Integer.class));

        // -----------------------------------------------------------------
        // 2. Direct conversion not supported when inheritance is required
        //    (Number -> Integer) – should be false because the method does
        //    not look up the inheritance hierarchy.
        // -----------------------------------------------------------------
        assertFalse("Number → Integer should NOT be a direct conversion (no inheritance lookup)",
                Converter.isDirectConversionSupported(Number.class, Integer.class));

        // -----------------------------------------------------------------
        // 3. Identity conversion – a class to itself is always directly
        //    supported.
        // -----------------------------------------------------------------
        assertTrue("Integer → Integer (identity) should be a direct conversion",
                Converter.isDirectConversionSupported(Integer.class, Integer.class));

        // -----------------------------------------------------------------
        // 4. Array‑to‑array conversion where component conversion is supported
        //    (String[] → Integer[]) – should be true because both the array
        //    conversion and the component conversion are direct.
        // -----------------------------------------------------------------
        assertTrue("String[] → Integer[] should be a direct conversion (components supported)",
                Converter.isDirectConversionSupported(String[].class, Integer[].class));

        // -----------------------------------------------------------------
        // 5. Array‑to‑array conversion where component conversion is supported
        //    (String[] → Date[]) – should be true because String → Date is a
        //    direct conversion according to the current Converter implementation.
        // -----------------------------------------------------------------
        assertTrue("String[] → Date[] should be a direct conversion (components supported)",
                Converter.isDirectConversionSupported(String[].class, Date[].class));

        // -----------------------------------------------------------------
        // 6. Completely unrelated types (String → AtomicInteger) – should be false
        // -----------------------------------------------------------------
        assertFalse("String → AtomicInteger should NOT be a direct conversion",
                Converter.isDirectConversionSupported(String.class, AtomicInteger.class));
    }
}
