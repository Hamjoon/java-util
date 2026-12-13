package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link Converter#isConversionSupportedFor(Class, Class)}.
 */
public class Converter_isConversionSupportedFor_7_SDTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class does not have a no‑arg constructor; it requires a
        // ConverterOptions instance.  Using the default options is sufficient for
        // the checks performed in this test.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Direct conversion: String -> Integer (supported)
        assertTrue("String → Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // 2. Direct conversion not supported: Integer -> java.util.Date
        assertFalse("Integer → Date should NOT be supported",
                converter.isConversionSupportedFor(Integer.class, java.util.Date.class));

        // 3. Inherited conversion: ArrayList -> List (supported because List is a super‑type)
        assertTrue("ArrayList → List should be supported via inheritance",
                converter.isConversionSupportedFor(ArrayList.class, List.class));

        // 4. Array‑to‑array conversion where component conversion is supported:
        //    String[] -> Integer[] (both array conversion and component conversion are supported)
        assertTrue("String[] → Integer[] should be supported (array + component conversion)",
                converter.isConversionSupportedFor(String[].class, Integer[].class));

        // 5. Array‑to‑array conversion where component conversion is NOT supported:
        //    Integer[] -> java.util.Date[] (array conversion is possible but component conversion is not)
        assertFalse("Integer[] → Date[] should NOT be supported (component conversion missing)",
                converter.isConversionSupportedFor(Integer[].class, java.util.Date[].class));
    }
}
