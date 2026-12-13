package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultConverterOptions_getCustomOption_1_STest {

    @Test
    public void testGetCustomOption() {
        // Arrange: create a DefaultConverterOptions instance and add a couple of custom options
        DefaultConverterOptions options = new DefaultConverterOptions();
        options.setCustomOption("intOption", 123);
        options.setCustomOption("stringOption", "hello");

        // Act & Assert: retrieve the options using the generic getCustomOption method
        Integer intResult = options.getCustomOption("intOption");
        assertNotNull("The integer option should not be null", intResult);
        assertEquals("The integer option should match the value set", Integer.valueOf(123), intResult);

        String stringResult = options.getCustomOption("stringOption");
        assertNotNull("The string option should not be null", stringResult);
        assertEquals("The string option should match the value set", "hello", stringResult);

        // Act & Assert: request a non‑existent option – the contract is to return null
        Object missing = options.getCustomOption("missingOption");
        assertNull("A missing custom option should return null", missing);
    }
}
