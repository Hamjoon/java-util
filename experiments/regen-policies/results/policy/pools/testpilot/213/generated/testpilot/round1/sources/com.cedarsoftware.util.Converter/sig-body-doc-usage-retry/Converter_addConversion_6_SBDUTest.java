package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_addConversion_6_SBDUTest {

    /** Simple POJO used for the custom conversion test. */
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
        public String toString() { return "CustomType[" + value + "]"; }
    }

    @Test
    public void testAddConversion() {
        // -----------------------------------------------------------------
        // 1. Add a conversion from String -> CustomType and verify the
        //    previous conversion (should be null because none existed).
        // -----------------------------------------------------------------
        Convert<?> firstConversion = Converter.addConversion(
                String.class,
                CustomType.class,
                (from, conv) -> new CustomType((String) from));

        assertNull("No previous conversion should exist for String->CustomType", firstConversion);

        // -----------------------------------------------------------------
        // 2. Use the newly added conversion and verify the result.
        // -----------------------------------------------------------------
        CustomType result = Converter.convert("hello", CustomType.class);
        assertNotNull("Conversion should have produced a CustomType instance", result);
        assertEquals("CustomType should contain the original string", "hello", result.getValue());

        // -----------------------------------------------------------------
        // 3. Add a second conversion for the same source/target pair.
        //    This should overwrite the first conversion and return the
        //    first conversion as the previous value.
        // -----------------------------------------------------------------
        Convert<?> secondConversion = Converter.addConversion(
                String.class,
                CustomType.class,
                (from, conv) -> new CustomType(((String) from).toUpperCase()));

        assertNotNull("Previous conversion should be returned when overwriting", secondConversion);
        // The previous conversion should behave like the first one we added.
        CustomType previousResult = (CustomType) secondConversion.convert("test", null);
        assertEquals("Previous conversion should produce the original (non‑upper‑cased) value",
                "test", previousResult.getValue());

        // -----------------------------------------------------------------
        // 4. Verify that the new conversion is now in effect.
        // -----------------------------------------------------------------
        CustomType newResult = Converter.convert("world", CustomType.class);
        assertNotNull("New conversion should produce a CustomType instance", newResult);
        assertEquals("New conversion should return the upper‑cased string",
                "WORLD", newResult.getValue());

        // -----------------------------------------------------------------
        // 5. Clean‑up: restore the original conversion (if any). In this
        //    isolated test there was no original conversion, so we simply
        //    leave the custom conversion in place – it will not affect other
        //    tests because each test class runs in a fresh JVM when the
        //    suite is executed.
        // -----------------------------------------------------------------
        // No explicit removal is performed to avoid a NullPointerException
        // caused by passing a null conversion to addConversion.
    }
}
