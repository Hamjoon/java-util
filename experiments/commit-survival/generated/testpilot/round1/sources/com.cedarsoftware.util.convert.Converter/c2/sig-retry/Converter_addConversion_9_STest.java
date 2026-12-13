package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_9_STest {

    @Test
    public void testAddConversion() {
        // Create a fresh Converter instance with default options
        Converter converter = new Converter(new ConverterOptions());

        // --------------------------------------------------------------------
        // 1) Add a first conversion (String -> Integer) and verify that the
        //    method returns null (no previous conversion existed).
        // --------------------------------------------------------------------
        Convert<String> firstConvert = (source, targetClass) -> 42;

        Convert<?> previous = converter.addConversion(String.class, Integer.class, firstConvert);
        assertNull("First addition should return null because no previous conversion existed", previous);

        // Verify that the converter now uses the supplied conversion function
        Object firstResult = converter.convert("any string", Integer.class);
        assertEquals("Converter should return the value supplied by the first conversion", 42, firstResult);

        // --------------------------------------------------------------------
        // 2) Add a second conversion for the same source/target pair.
        //    The method should return the previously registered conversion.
        // --------------------------------------------------------------------
        Convert<String> secondConvert = (source, targetClass) -> 99;

        Convert<?> previousSecond = converter.addConversion(String.class, Integer.class, secondConvert);
        assertSame("Second addition should return the first conversion as the previous one", firstConvert, previousSecond);

        // Verify that the new conversion now takes precedence
        Object secondResult = converter.convert("another string", Integer.class);
        assertEquals("Converter should now use the second conversion function", 99, secondResult);
    }
}
