package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert_3_SDUTest {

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
        public String toString() { return "CustomType{" + value + '}'; }
    }

    @Test
    public void testConvert() {
        // Create a Converter instance (uses default options)
        Converter instance = new Converter(new DefaultConverterOptions());

        // ----- static conversion tests (now using the instance) -----
        // String → Integer (object type)
        Integer intObj = instance.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), intObj);

        // String → int (primitive type)
        int intPrim = instance.convert("7", int.class);
        assertEquals(7, intPrim);

        // null → String (object type) should yield null
        String nullString = instance.convert(null, String.class);
        assertNull(nullString);

        // null → int (primitive) should yield default 0
        int nullInt = instance.convert(null, int.class);
        assertEquals(0, nullInt);

        // ----- instance‑based custom conversion test -----
        // Register a custom conversion from String to CustomType
        instance.addConversion(String.class, CustomType.class,
                (from, conv) -> new CustomType((String) from));

        // Perform the custom conversion
        CustomType custom = instance.convert("testValue", CustomType.class);
        assertNotNull(custom);
        assertEquals("testValue", custom.getValue());
    }
}
