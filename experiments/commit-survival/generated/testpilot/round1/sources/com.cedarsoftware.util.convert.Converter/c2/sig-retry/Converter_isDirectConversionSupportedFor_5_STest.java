package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;
import java.util.List;

public class Converter_isDirectConversionSupportedFor_5_STest {

    @Test
    public void testIsDirectConversionSupportedFor() {
        // The Converter class does not have a no‑arg constructor; it requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // Direct conversion should be supported when source and target are the same
        assertTrue("Same class conversion should be supported",
                converter.isDirectConversionSupportedFor(Integer.class, Integer.class));

        // Primitive wrapper to its primitive type should be supported
        assertTrue("int primitive to Integer wrapper should be supported",
                converter.isDirectConversionSupportedFor(int.class, Integer.class));

        // String to Integer (parsing) is a direct conversion
        assertTrue("String to Integer should be a direct conversion",
                converter.isDirectConversionSupportedFor(String.class, Integer.class));

        // Integer to String (toString) is a direct conversion
        assertTrue("Integer to String should be a direct conversion",
                converter.isDirectConversionSupportedFor(Integer.class, String.class));

        // Enum to String is a direct conversion
        assertTrue("Enum to String should be a direct conversion",
                converter.isDirectConversionSupportedFor(TestEnum.class, String.class));

        // String to Enum is a direct conversion
        assertTrue("String to Enum should be a direct conversion",
                converter.isDirectConversionSupportedFor(String.class, TestEnum.class));

        // Conversion between unrelated types should NOT be supported
        assertFalse("String to Date should NOT be a direct conversion",
                converter.isDirectConversionSupportedFor(String.class, Date.class));

        // Conversion from a collection to a non‑collection type should NOT be supported
        assertFalse("List to Integer should NOT be a direct conversion",
                converter.isDirectConversionSupportedFor(List.class, Integer.class));
    }

    // Simple enum used for testing enum‑related conversions
    private enum TestEnum {
        ONE, TWO
    }
}
