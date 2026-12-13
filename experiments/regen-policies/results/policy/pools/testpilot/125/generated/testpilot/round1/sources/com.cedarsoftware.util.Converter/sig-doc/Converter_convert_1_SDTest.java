package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convert(Object, Class)} covering standard conversions,
 * null handling and a custom conversion registration.
 */
public class Converter_convert_1_SDTest {

    /** Simple POJO used for a custom conversion test. */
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
            return value.equals(that.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return "CustomType{" + "value='" + value + '\'' + '}';
        }
    }

    @Test
    public void testConvert() {
        // Arrange – create a Converter with default options
        Converter converter = new Converter(new DefaultConverterOptions());

        // 1. Standard conversion: String -> Integer
        Integer intResult = converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        // 2. Null handling for a reference type (should return null)
        String nullString = null;
        String resultNull = converter.convert(nullString, String.class);
        assertNull(resultNull);

        // 3. Conversion of a numeric string to a Double
        Double doubleResult = converter.convert("45.67", Double.class);
        assertEquals(Double.valueOf(45.67), doubleResult);

        // 4. Register and use a custom conversion: String -> CustomType
        converter.addConversion(String.class, CustomType.class,
                (from, conv) -> new CustomType((String) from));

        CustomType custom = converter.convert("customValue", CustomType.class);
        assertEquals(new CustomType("customValue"), custom);
        assertThat(custom.getValue(), Matchers.equalTo("customValue"));

        // 5. Verify that converting an unsupported type throws IllegalArgumentException
        try {
            converter.convert(new Object(), java.time.LocalDate.class);
            fail("Expected IllegalArgumentException for unsupported conversion");
        } catch (IllegalArgumentException e) {
            // expected path
            assertThat(e.getMessage(), Matchers.containsString("unsupported"));
        }
    }
}
