package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_addConversion_6_SBDTest {

    @Test
    public void testAddConversion() {
        // -----------------------------------------------------------------
        // 1. Register a conversion from String -> Integer that parses the text.
        // -----------------------------------------------------------------
        // Convert<T> expects a single generic argument (the target type). The
        // source object is supplied as an Object and must be cast to the
        // appropriate type inside the lambda.
        Convert<Integer> parseConversion = src -> Integer.valueOf((String) src);
        // The first registration should return null because no conversion existed yet.
        Convert<Integer> previous = Converter.addConversion(String.class, Integer.class, parseConversion);
        assertNull("First registration should return null", previous);

        // Verify that the conversion is actually used by the Converter.
        Integer parsed = Converter.convert("123", Integer.class);
        assertEquals("Parsed value should be 123", Integer.valueOf(123), parsed);

        // -----------------------------------------------------------------
        // 2. Register a second conversion for the same source/target pair.
        //    This conversion returns the length of the string.
        // -----------------------------------------------------------------
        Convert<Integer> lengthConversion = src -> ((String) src).length();
        Convert<Integer> previous2 = Converter.addConversion(String.class, Integer.class, lengthConversion);
        // The previous conversion should be the one we added first.
        assertSame("Second registration should return the first conversion", parseConversion, previous2);

        // Verify that the new conversion is now in effect.
        Integer length = Converter.convert("hello", Integer.class);
        assertEquals("Length conversion should return 5", Integer.valueOf(5), length);

        // -----------------------------------------------------------------
        // 3. Ensure that the old conversion is no longer used.
        // -----------------------------------------------------------------
        Integer stillParsed = Converter.convert("456", Integer.class);
        // Because the new conversion returns the string length, the result must be 3,
        // not the parsed integer 456.
        assertEquals("Old conversion should be overwritten; result should be string length",
                     Integer.valueOf(3), stillParsed);
    }
}
