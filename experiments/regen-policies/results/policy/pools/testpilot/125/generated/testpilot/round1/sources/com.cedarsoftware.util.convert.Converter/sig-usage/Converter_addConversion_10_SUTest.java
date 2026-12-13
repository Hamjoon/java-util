package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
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
        // Arrange: create a fresh Converter and a conversion lambda
        Converter converter = new Converter();
        Converter.Convert<CustomType> conversion = (from, conv) -> new CustomType((String) from);

        // Act: add the conversion and capture the returned Convert instance
        Converter.Convert<?> returned = converter.addConversion(String.class, CustomType.class, conversion);

        // Assert: the returned instance should be the same as the one we supplied
        assertSame("addConversion should return the supplied conversion function", conversion, returned);

        // Act: use the newly added conversion via the public convert method
        CustomType result = converter.convert("test-value", CustomType.class);

        // Assert: the conversion produced the expected CustomType instance
        assertEquals("Converter should use the custom conversion function",
                new CustomType("test-value"), result);
    }
}
