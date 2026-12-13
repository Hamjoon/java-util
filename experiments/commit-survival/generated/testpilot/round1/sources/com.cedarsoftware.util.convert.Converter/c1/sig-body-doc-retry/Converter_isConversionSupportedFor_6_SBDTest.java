package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Converter_isConversionSupportedFor_6_SBDTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // Direct conversion: String -> Integer (default converter exists)
        assertTrue("String to Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // Primitive handling: int (primitive) -> Integer (wrapper) should be supported
        assertTrue("int primitive to Integer wrapper should be supported",
                converter.isConversionSupportedFor(int.class, Integer.class));

        // Inheritance conversion: ArrayList (subclass) -> List (superinterface) should be supported
        assertTrue("ArrayList to List should be supported via inheritance",
                converter.isConversionSupportedFor(ArrayList.class, List.class));

        // Unsupported conversion: String -> Date (no default converter)
        assertFalse("String to Date should NOT be supported",
                converter.isConversionSupportedFor(String.class, Date.class));
    }
}
