package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultConverterOptions_getCustomOption_1_SBTest {

    @Test
    public void testGetCustomOption() {
        // Arrange – create an options instance and populate it with known values
        DefaultConverterOptions options = new DefaultConverterOptions();
        options.setCustomOption("intOption", Integer.valueOf(42));
        options.setCustomOption("stringOption", "hello");

        // Act & Assert – correct type retrieval
        Integer intVal = options.getCustomOption("intOption");
        assertEquals(Integer.valueOf(42), intVal);

        String strVal = options.getCustomOption("stringOption");
        assertEquals("hello", strVal);

        // Act & Assert – missing key returns null
        assertNull(options.getCustomOption("missingOption"));

        // Act & Assert – requesting a value with an incompatible generic type
        try {
            // This should attempt to cast the Integer (42) to a String and fail
            String wrongType = options.getCustomOption("intOption");
            fail("Expected ClassCastException when casting an Integer to String, but got: " + wrongType);
        } catch (ClassCastException expected) {
            // Expected path – nothing to do
        }
    }
}
