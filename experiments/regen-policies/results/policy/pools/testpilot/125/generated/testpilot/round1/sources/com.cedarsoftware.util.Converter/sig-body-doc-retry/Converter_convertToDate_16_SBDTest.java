package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class Converter_convertToDate_16_SBDTest {

    @Test
    public void testConvertToDate() {
        // 1. Null input should return null
        assertNull("convertToDate(null) should return null", Converter.convertToDate(null));

        // 2. Passing a Date instance should return an equal Date (the implementation creates a new instance)
        Date now = new Date();
        assertEquals("convertToDate(Date) should return an equal Date instance", now, Converter.convertToDate(now));

        // 3. Passing a Long (epoch milliseconds) should be converted to the correct Date
        Date epoch = new Date(0L);
        assertEquals("convertToDate(Long) should produce epoch Date", epoch, Converter.convertToDate(0L));
    }
}
