package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link Converter#isSimpleTypeConversionSupported(Class, Class)}.
 */
public class Converter_isSimpleTypeConversionSupported_6_SBUTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // -----------------------------------------------------------------
        // Positive cases – simple JDK types that the library knows how to convert
        // -----------------------------------------------------------------
        // String -> Integer (parses numeric string)
        assertTrue("String to Integer should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        // String -> Date (parses date string)
        assertTrue("String to Date should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Date.class));

        // String -> BigDecimal (numeric conversion)
        assertTrue("String to BigDecimal should be supported",
                converter.isSimpleTypeConversionSupported(String.class, BigDecimal.class));

        // AtomicInteger -> Integer (unwraps atomic)
        assertTrue("AtomicInteger to Integer should be supported",
                converter.isSimpleTypeConversionSupported(AtomicInteger.class, Integer.class));

        // -----------------------------------------------------------------
        // Special case – source is Number.class (delegates via Long)
        // -----------------------------------------------------------------
        // Number -> Integer should be supported because Long -> Integer is known
        assertTrue("Number to Integer should be supported via Long delegation",
                converter.isSimpleTypeConversionSupported(Number.class, Integer.class));

        // -----------------------------------------------------------------
        // Negative cases – collections, arrays, or unsupported types
        // -----------------------------------------------------------------
        // List (a collection) -> String should be false
        assertFalse("Collection source should not be supported",
                converter.isSimpleTypeConversionSupported(List.class, String.class));

        // String -> List (a collection target) should be false
        assertFalse("Collection target should not be supported",
                converter.isSimpleTypeConversionSupported(String.class, List.class));

        // int[] (array) -> String should be false
        assertFalse("Array source should not be supported",
                converter.isSimpleTypeConversionSupported(int[].class, String.class));

        // String -> int[] (array target) should be false
        assertFalse("Array target should not be supported",
                converter.isSimpleTypeConversionSupported(String.class, int[].class));

        // Unrelated custom types – should be false
        class Foo {}
        class Bar {}
        assertFalse("Unrelated custom types should not be supported",
                converter.isSimpleTypeConversionSupported(Foo.class, Bar.class));
    }
}
