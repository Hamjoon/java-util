package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Converter#addConversion(Class, Class, java.util.function.BiFunction)}.
 */
public class Converter_addConversion_10_SUTest {

    /** Simple target type used for the custom conversion. */
    public static class CustomType {
        private final String value;

        public CustomType(String value) {
            this.value = value;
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
        // Arrange: create a fresh Converter with default options and a conversion lambda
        Converter converter = new Converter(new ConverterOptions());

        // Act: add the conversion (the method now returns void, so we just invoke it)
        converter.addConversion(String.class, CustomType.class,
                (from, conv) -> new CustomType((String) from));

        // Act: use the newly added conversion via the public convert method
        CustomType result = converter.convert("test-value", CustomType.class);

        // Assert: the conversion produced the expected CustomType instance
        assertEquals("Converter should use the custom conversion function",
                new CustomType("test-value"), result);
    }
}
