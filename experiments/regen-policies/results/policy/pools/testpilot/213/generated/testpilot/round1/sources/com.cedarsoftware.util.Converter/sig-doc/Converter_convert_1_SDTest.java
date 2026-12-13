package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convert(Object, Class)} covering standard conversions,
 * null handling, primitive defaults and custom conversion registration.
 */
public class Converter_convert_1_SDTest {

    /** Simple POJO used for a custom conversion test. */
    static class CustomType {
        final String value;
        CustomType(String value) { this.value = value; }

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
    public void testConvert() {
        // -----------------------------------------------------------------
        // 1. Standard conversion: String -> Integer
        // -----------------------------------------------------------------
        Converter converter = new Converter(new DefaultConverterOptions());
        Integer intResult = converter.convert("123", Integer.class);
        assertEquals("String \"123\" should convert to Integer 123", Integer.valueOf(123), intResult);

        // -----------------------------------------------------------------
        // 2. Null handling for reference and primitive types
        // -----------------------------------------------------------------
        String nullString = converter.convert(null, String.class);
        assertNull("Converting null to a reference type should yield null", nullString);

        int nullInt = converter.convert(null, int.class);
        assertEquals("Converting null to primitive int should yield default 0", 0, nullInt);

        boolean nullBool = converter.convert(null, boolean.class);
        assertEquals("Converting null to primitive boolean should yield default false", false, nullBool);

        // -----------------------------------------------------------------
        // 3. Custom conversion registration and usage
        // -----------------------------------------------------------------
        // Register a conversion from String to CustomType
        converter.addConversion(String.class, CustomType.class,
                (Convert<String, CustomType>) (src, conv) -> new CustomType(src));

        CustomType custom = converter.convert("customValue", CustomType.class);
        assertThat("Custom conversion should produce expected CustomType instance",
                custom, Matchers.equalTo(new CustomType("customValue")));

        // -----------------------------------------------------------------
        // 4. Collection conversion: array of Strings -> java.util.List
        // -----------------------------------------------------------------
        String[] array = {"a", "b", "c"};
        @SuppressWarnings("unchecked")
        java.util.List<String> list = (java.util.List<String>) converter.convert(array, java.util.List.class);
        assertThat("Array should be converted to a List with same elements",
                list, Matchers.contains("a", "b", "c"));

        // -----------------------------------------------------------------
        // 5. Enum conversion: String -> java.time.DayOfWeek (example enum)
        // -----------------------------------------------------------------
        java.time.DayOfWeek day = converter.convert("MONDAY", java.time.DayOfWeek.class);
        assertEquals("String \"MONDAY\" should convert to DayOfWeek.MONDAY", java.time.DayOfWeek.MONDAY, day);
    }
}
