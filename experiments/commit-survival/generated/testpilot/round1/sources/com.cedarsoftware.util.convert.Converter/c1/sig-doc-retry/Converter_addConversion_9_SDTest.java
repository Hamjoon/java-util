package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_addConversion_9_SDTest {

    @Test
    public void testAddConversion() {
        // Arrange: create a fresh Converter instance with default options
        Converter converter = new Converter(new ConverterOptions());

        // First conversion: String -> Integer (parses the string)
        Convert<String, Integer> stringToInt = source -> Integer.valueOf(source);

        // Act: add the conversion
        Convert<?, ?> prior1 = converter.addConversion(String.class, Integer.class, stringToInt);

        // Assert: no prior conversion existed
        assertNull("First addition should return null as there was no prior conversion", prior1);

        // Verify that the conversion works
        Object result1 = converter.convert("123", Integer.class);
        assertEquals("Conversion should parse the string to integer", 123, result1);

        // Second conversion: String -> Integer (always returns 0)
        Convert<String, Integer> stringToZero = source -> 0;

        // Act: add a second conversion for the same source/target pair
        Convert<?, ?> prior2 = converter.addConversion(String.class, Integer.class, stringToZero);

        // Assert: the prior conversion returned should be the first one we added
        assertSame("Second addition should return the previously registered conversion", stringToInt, prior2);

        // Verify that the new conversion is now in effect
        Object result2 = converter.convert("456", Integer.class);
        assertEquals("After replacement, conversion should return the new constant value", 0, result2);
    }
}
