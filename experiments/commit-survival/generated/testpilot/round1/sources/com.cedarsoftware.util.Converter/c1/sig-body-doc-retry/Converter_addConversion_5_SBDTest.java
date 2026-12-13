package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_addConversion_5_SBDTest {

    @Test
    public void testAddConversion() {
        // Create a Converter instance – addConversion is an instance method.
        Converter converter = new Converter();

        // --- 1. Add a first conversion (String -> Integer) -----------------
        // Define a simple conversion that always returns 123
        Convert<Integer> firstConversion = (source, options) -> 123;

        // The addConversion method should return the previous conversion (null the first time)
        Convert<?> priorFirst = converter.addConversion(String.class, Integer.class, firstConversion);
        assertNull("There should be no prior conversion the first time we add one.", priorFirst);

        // Verify that the newly added conversion is actually used by the Converter
        Integer firstResult = converter.convert("any string", Integer.class);
        assertEquals("The conversion should return the value supplied by firstConversion.",
                Integer.valueOf(123), firstResult);

        // --- 2. Add a second conversion for the same source/target ------------
        // Define a different conversion that always returns 456
        Convert<Integer> secondConversion = (source, options) -> 456;

        // Adding the second conversion should return the previously registered conversion (firstConversion)
        Convert<?> priorSecond = converter.addConversion(String.class, Integer.class, secondConversion);
        assertNotNull("A prior conversion should be returned when we replace an existing one.", priorSecond);
        assertSame("The prior conversion returned should be the firstConversion instance.", firstConversion, priorSecond);

        // Verify that the new conversion is now in effect
        Integer secondResult = converter.convert("another string", Integer.class);
        assertEquals("The conversion should now return the value supplied by secondConversion.",
                Integer.valueOf(456), secondResult);
    }
}
