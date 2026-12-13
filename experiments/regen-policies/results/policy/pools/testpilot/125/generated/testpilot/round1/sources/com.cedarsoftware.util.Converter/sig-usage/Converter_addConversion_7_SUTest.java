package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_addConversion_7_SUTest {

    /** Simple target type used for the conversion test. */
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

        @Override
        public String toString() {
            return "CustomType{" + "value='" + value + '\'' + '}';
        }
    }

    @Test
    public void testAddConversion() {
        // Arrange: create a conversion lambda that turns a String into a CustomType
        Convert<CustomType> conversion = (from, conv) -> new CustomType((String) from);

        // Act: register the conversion using the static addConversion method
        Convert<?> returned = Converter.addConversion(String.class, CustomType.class, conversion);

        // Assert: the method should return the same Convert instance that was supplied
        assertSame("addConversion should return the supplied Convert instance", conversion, returned);

        // Use a fresh Converter instance to verify that the conversion is now usable
        Converter converter = new Converter();

        // Act: convert a String to CustomType
        CustomType result = converter.convert("test-value", CustomType.class);

        // Assert: the result should be a CustomType containing the original string
        assertEquals("Converted value should match the source string",
                new CustomType("test-value"), result);
    }
}
