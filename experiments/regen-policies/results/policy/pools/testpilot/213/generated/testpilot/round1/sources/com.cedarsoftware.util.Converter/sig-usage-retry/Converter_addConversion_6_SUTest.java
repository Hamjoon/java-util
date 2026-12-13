package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_addConversion_6_SUTest {

    /** Simple target type used for the custom conversion. */
    public static class CustomType {
        private final String value;

        public CustomType(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CustomType)) return false;
            CustomType that = (CustomType) o;
            return value != null ? value.equals(that.value) : that.value == null;
        }

        @Override
        public int hashCode() {
            return value != null ? value.hashCode() : 0;
        }
    }

    @Test
    public void testAddConversion() {
        // Arrange – create a fresh Converter instance using the no‑arg constructor.
        Converter converter = new Converter();

        // Act – add a custom conversion from String to CustomType.
        Convert<CustomType> stringToCustom = (from, conv) -> new CustomType((String) from);
        Convert<?> returned = converter.addConversion(String.class, CustomType.class, stringToCustom);

        // Assert – the addConversion method should return the same Convert instance we supplied.
        assertSame("addConversion should return the supplied Convert instance", stringToCustom, returned);

        // Use the newly‑registered conversion.
        String source = "test-value";
        CustomType result = converter.convert(source, CustomType.class);

        // Verify that the conversion was applied correctly.
        assertNotNull("Result of conversion should not be null", result);
        assertEquals("Converted value should match the source string", source, result.getValue());

        // Additional sanity check – ensure that a conversion that was not registered still fails
        // (Converter throws an IllegalArgumentException when it cannot find a conversion).
        try {
            converter.convert(123, CustomType.class);
            fail("Expected IllegalArgumentException for missing conversion");
        } catch (IllegalArgumentException ignored) {
            // expected path
        }
    }
}
