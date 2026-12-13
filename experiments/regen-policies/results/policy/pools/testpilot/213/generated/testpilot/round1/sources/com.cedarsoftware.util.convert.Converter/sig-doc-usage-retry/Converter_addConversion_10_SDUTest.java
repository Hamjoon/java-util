package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterFunction;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_addConversion_10_SDUTest {

    /** Simple POJO used as the conversion target in the test. */
    public static class CustomType {
        final String value;
        CustomType(String value) { this.value = value; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CustomType)) return false;
            return value.equals(((CustomType) o).value);
        }
        @Override public int hashCode() { return value.hashCode(); }
        @Override public String toString() { return "CustomType[" + value + "]"; }
    }

    @Test
    public void testAddConversion() {
        // Arrange – create a fresh Converter instance with default options
        Converter converter = new Converter(new ConverterOptions());

        // Act – add a conversion from String → CustomType
        ConverterFunction firstConversion = converter.addConversion(
                String.class,
                CustomType.class,
                (from, conv) -> new CustomType((String) from));

        // Assert – there was no previous conversion
        assertNull("First addConversion should return null because no prior conversion existed", firstConversion);

        // Use the newly‑added conversion
        CustomType result = converter.convert("hello", CustomType.class);
        assertNotNull("Conversion result must not be null", result);
        assertEquals("Converted value must match source string", new CustomType("hello"), result);

        // Act – add a second conversion for the same source/target pair (overwrites the first)
        ConverterFunction previous = converter.addConversion(
                String.class,
                CustomType.class,
                (from, conv) -> new CustomType("overridden:" + from));

        // Assert – the method returns the previous conversion (non‑null)
        assertNotNull("Second addConversion should return the previous conversion", previous);

        // Verify that the new conversion is now in effect
        CustomType overridden = converter.convert("world", CustomType.class);
        assertNotNull("Overridden conversion result must not be null", overridden);
        assertEquals("Overridden conversion should prepend the expected text",
                new CustomType("overridden:world"), overridden);
    }
}
