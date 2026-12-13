package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_7_SBTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // Simple type conversion (Integer -> String) should be supported
        assertTrue("Integer to String conversion should be supported",
                converter.isConversionSupportedFor(Integer.class, String.class));

        // Collection conversion (ArrayList -> HashSet) should be supported
        assertTrue("ArrayList to HashSet conversion should be supported",
                converter.isConversionSupportedFor(java.util.ArrayList.class, java.util.HashSet.class));

        // Array conversion where target component type is Object (int[] -> Object[]) should be supported
        assertTrue("int[] to Object[] conversion should be supported",
                converter.isConversionSupportedFor(int[].class, Object[].class));

        // Array conversion where component types differ and no conversion exists (int[] -> String[]) should NOT be supported
        assertFalse("int[] to String[] conversion should NOT be supported",
                converter.isConversionSupportedFor(int[].class, String[].class));
    }
}
