package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converter_addConversion_10_SDUTest {

    /** Simple POJO used for conversion testing. */
    public static class CustomType {
        private final String value;
        public CustomType(String value) { this.value = value; }
        public String getValue() { return value; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CustomType)) return false;
            CustomType that = (CustomType) o;
            return value.equals(that.value);
        }
        @Override public int hashCode() { return value.hashCode(); }
        @Override public String toString() { return "CustomType[" + value + "]"; }
    }

    @Test
    public void testAddConversion() {
        // Arrange – create a fresh Converter instance with default options
        ConverterOptions options = new ConverterOptions();   // default options
        Converter converter = new Converter(options);

        // Act – add a conversion from String → CustomType
        Convert<String, CustomType> firstConversion = (from, conv) -> new CustomType(from);
        Convert<?, ?> previous = converter.addConversion(String.class, CustomType.class, firstConversion);

        // Assert – no previous conversion should exist
        assertNull("First addition should return null", previous);

        // Verify that the conversion works
        CustomType result = converter.convert("hello", CustomType.class);
        assertEquals("Conversion should produce expected CustomType",
                     new CustomType("hello"), result);

        // Act – add a second conversion for the same source/target that modifies the value
        Convert<String, CustomType> secondConversion = (from, conv) -> new CustomType(from.toUpperCase());
        Convert<?, ?> returnedPrevious = converter.addConversion(String.class, CustomType.class, secondConversion);

        // Assert – the method should return the first conversion we added earlier
        assertNotNull("Second addition should return the previous conversion", returnedPrevious);
        @SuppressWarnings("unchecked")
        Convert<String, CustomType> previousConversion = (Convert<String, CustomType>) returnedPrevious;
        CustomType previousResult = previousConversion.convert("test", converter);
        assertEquals("Previous conversion should still produce lower‑case value",
                     new CustomType("test"), previousResult);

        // Verify that the new conversion is now in effect
        CustomType newResult = converter.convert("world", CustomType.class);
        assertEquals("New conversion should produce upper‑case value",
                     new CustomType("WORLD"), newResult);

        // Additional check – primitive handling: add conversion from int (primitive) to String
        Convert<Integer, String> intToString = (from, conv) -> "int:" + from;
        converter.addConversion(int.class, String.class, intToString);

        // Convert using an Integer (auto‑boxed) and verify the primitive‑wrapper mapping works
        String intResult = converter.convert(42, String.class);
        assertThat(intResult, is("int:42"));
    }
}
