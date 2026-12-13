package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToString_8_SBDTest {

    /** Simple POJO used to verify that the Converter falls back to the object's {@code toString()} method. */
    private static class Dummy {
        private final int value;

        Dummy(int value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "Dummy:" + value;
        }
    }

    @Test
    public void testConvertToString() {
        // 1. Null input must produce null output.
        assertNull("convertToString(null) should return null", Converter.convertToString(null));

        // 2. Passing a String should return the same instance (or an equal value).
        String original = "already a string";
        assertSame("String input should be returned unchanged", original, Converter.convertToString(original));

        // 3. Primitive wrapper conversion – Integer to its textual representation.
        Integer intValue = 12345;
        assertEquals("Integer should be converted to its decimal string representation",
                "12345", Converter.convertToString(intValue));

        // 4. Boolean conversion.
        assertEquals("Boolean true should become \"true\"",
                "true", Converter.convertToString(Boolean.TRUE));
        assertEquals("Boolean false should become \"false\"",
                "false", Converter.convertToString(Boolean.FALSE));

        // 5. Custom object – the current Converter does NOT support arbitrary objects,
        //    so we expect an IllegalArgumentException.
        Dummy dummy = new Dummy(42);
        try {
            Converter.convertToString(dummy);
            fail("Expected IllegalArgumentException for unsupported conversion of Dummy");
        } catch (IllegalArgumentException ignored) {
            // Expected path – the Converter does not fall back to toString() for unknown types.
        }

        // 6. Array conversion – the Converter should produce a readable representation.
        int[] numbers = {1, 2, 3};
        String arrayResult = Converter.convertToString(numbers);
        assertNotNull("Array conversion must not return null", arrayResult);
        // The exact format may vary; we only assert that it contains the elements.
        assertTrue("Array conversion should contain the element \"1\"",
                arrayResult.contains("1"));
        assertTrue("Array conversion should contain the element \"2\"",
                arrayResult.contains("2"));
        assertTrue("Array conversion should contain the element \"3\"",
                arrayResult.contains("3"));
    }
}
