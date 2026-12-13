package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;

public class Converter_isSimpleTypeConversionSupported_3_SDTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Simple scalar conversion – should be supported
        assertTrue("String → Integer should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        // Identity conversion – always supported for simple types
        assertTrue("ZonedDateTime → ZonedDateTime should be supported",
                Converter.isSimpleTypeConversionSupported(ZonedDateTime.class, ZonedDateTime.class));

        // Array conversion – should be rejected
        assertFalse("String[] → Integer[] should NOT be supported",
                Converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));

        // Collection conversion – should be rejected
        assertFalse("List → Set should NOT be supported",
                Converter.isSimpleTypeConversionSupported(List.class, Set.class));

        // Supported scalar conversion – String → java.util.Date is supported
        assertTrue("String → java.util.Date should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, java.util.Date.class));
    }
}
