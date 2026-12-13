package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_addConversion_10_SUTest {

    /** Simple target type used for the custom conversion test. */
    public static class CustomType {
        private final String value;

        public CustomType(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testAddConversion() {
        // Arrange: create a fresh Converter instance with default options
        ConverterOptions options = new ConverterOptions();   // uses the default constructor
        Converter converter = new Converter(options);

        // Define the conversion lambda (String -> CustomType)
        Convert<CustomType> stringToCustom = (from, conv) -> new CustomType((String) from);

        // Act: register the conversion
        Convert<?> returned = converter.addConversion(String.class, CustomType.class, stringToCustom);

        // Assert: the method returns the same Convert instance that was supplied
        assertSame("addConversion should return the supplied Convert instance", stringToCustom, returned);

        // Use the newly‑registered conversion
        CustomType result = converter.convert("test-value", CustomType.class);

        // Verify the conversion was applied correctly
        assertNotNull("Result of conversion should not be null", result);
        assertEquals("Converted value should match the original string", "test-value", result.getValue());
    }
}
