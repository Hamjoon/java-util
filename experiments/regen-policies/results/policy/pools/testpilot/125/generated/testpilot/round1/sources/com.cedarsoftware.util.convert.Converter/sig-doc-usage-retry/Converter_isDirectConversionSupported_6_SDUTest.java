package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_isDirectConversionSupported_6_SDUTest {

    @Test
    public void testIsDirectConversionSupported() {
        // The Converter class requires a ConverterOptions instance; use the default options.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Simple direct conversion (String → Integer) – should be supported
        assertTrue("String → Integer should be a direct conversion",
                converter.isDirectConversionSupported(String.class, Integer.class));

        // 2. Direct array conversion where component conversion is also supported
        //    (String[] → Integer[]) – both the array conversion and the component conversion must be true
        assertTrue("String[] → Integer[] should be a direct conversion",
                converter.isDirectConversionSupported(String[].class, Integer[].class));

        // 3. Array conversion where the component conversion is NOT supported
        //    (String[] → java.util.Date[]) – should be false because String → Date is not a direct conversion
        assertFalse("String[] → Date[] should NOT be a direct conversion",
                converter.isDirectConversionSupported(String[].class, java.util.Date[].class));

        // 4. Non‑array conversion that would require inheritance lookup (Timestamp → Date)
        //    – isDirectConversionSupported must ignore inheritance, therefore it should be false
        assertFalse("Timestamp → Date should NOT be a direct conversion (inheritance only)",
                converter.isDirectConversionSupported(java.sql.Timestamp.class, java.util.Date.class));

        // 5. Identity conversion (Integer → Integer) – trivially supported
        assertTrue("Identity conversion should be considered direct",
                converter.isDirectConversionSupported(Integer.class, Integer.class));
    }
}
