package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

public class Converter_isConversionSupportedFor_7_SBDUTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Direct conversion that is known to be supported (String -> Integer)
        assertTrue("String to Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // 2. Direct conversion that is not supported (String -> Thread)
        assertFalse("String to Thread should NOT be supported",
                converter.isConversionSupportedFor(String.class, Thread.class));

        // 3. Array‑to‑array conversion where component conversion is supported
        //    (String[] -> Integer[])
        assertTrue("String[] to Integer[] should be supported",
                converter.isConversionSupportedFor(String[].class, Integer[].class));

        // 4. Array‑to‑array conversion where component conversion is NOT supported
        //    (String[] -> Thread[])
        assertFalse("String[] to Thread[] should NOT be supported",
                converter.isConversionSupportedFor(String[].class, Thread[].class));

        // 5. Inheritance‑based conversion (ArrayList -> List)
        assertTrue("ArrayList to List should be supported via inheritance",
                converter.isConversionSupportedFor(ArrayList.class, List.class));
    }
}
