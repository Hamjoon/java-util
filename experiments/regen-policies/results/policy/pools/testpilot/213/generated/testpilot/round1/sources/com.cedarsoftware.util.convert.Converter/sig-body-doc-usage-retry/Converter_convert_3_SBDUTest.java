package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convert_3_SBDUTest {

    /** Simple POJO used for a custom conversion test. */
    public static class CustomType {
        private final String value;
        public CustomType(String value) { this.value = value; }
        public String getValue() { return value; }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CustomType)) return false;
            CustomType that = (CustomType) o;
            return value.equals(that.value);
        }
        @Override
        public int hashCode() { return value.hashCode(); }
        @Override
        public String toString() { return "CustomType{" + "value='" + value + '\'' + '}'; }
    }

    @Test
    public void testConvert() {
        // -----------------------------------------------------------------
        // 1. Basic built‑in conversions
        // -----------------------------------------------------------------
        Converter converter = new Converter(new DefaultConverterOptions());

        Integer intResult = converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        Boolean boolResult = converter.convert("true", Boolean.class);
        assertTrue(boolResult);

        // Null handling for reference types – should return null
        String nullString = converter.convert(null, String.class);
        assertNull(nullString);

        // Null handling for primitive types – should return default value (0 for int)
        int nullInt = converter.convert(null, int.class);
        assertEquals(0, nullInt);

        // -----------------------------------------------------------------
        // 2. Custom conversion registration and usage
        // -----------------------------------------------------------------
        // Register a conversion from String to CustomType
        converter.addConversion(String.class, CustomType.class,
                (from, conv) -> new CustomType((String) from));

        // Also register a conversion from CharSequence to CustomType.
        // This allows the converter to handle StringBuilder, StringBuffer, etc.,
        // by converting the CharSequence to a String first.
        converter.addConversion(CharSequence.class, CustomType.class,
                (from, conv) -> new CustomType(from.toString()));

        CustomType custom = converter.convert("hello", CustomType.class);
        assertNotNull(custom);
        assertEquals("hello", custom.getValue());

        // Verify that the same custom conversion works when the source is a CharSequence subclass
        // (e.g., StringBuilder) – the converter should still use the registered CharSequence->CustomType
        // conversion after converting the CharSequence to String internally.
        StringBuilder sb = new StringBuilder("world");
        CustomType customFromSB = converter.convert(sb, CustomType.class);
        assertEquals(new CustomType("world"), customFromSB);
    }
}
