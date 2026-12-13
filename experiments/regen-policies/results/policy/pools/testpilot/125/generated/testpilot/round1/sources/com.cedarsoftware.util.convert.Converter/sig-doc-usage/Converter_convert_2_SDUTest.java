package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convert(Object, Class)} covering basic conversions,
 * null handling, primitive defaults and a custom conversion registration.
 */
public class Converter_convert_2_SDUTest {

    /** Simple POJO used for a custom conversion test. */
    public static final class CustomType {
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
        // -----------------------------------------------------------------
        // 1. Basic built‑in conversions
        // -----------------------------------------------------------------
        Converter converter = new Converter(new DefaultConverterOptions());

        // String → Long
        Long longResult = converter.convert("35", Long.class);
        assertEquals(Long.valueOf(35L), longResult);

        // Double → int (primitive)
        int intResult = converter.convert(45.0, int.class);
        assertEquals(45, intResult);

        // Null → Object type (should be null)
        Integer nullObj = converter.convert(null, Integer.class);
        assertNull(nullObj);

        // Null → primitive int (should be default 0)
        int nullPrim = converter.convert(null, int.class);
        assertEquals(0, nullPrim);

        // -----------------------------------------------------------------
        // 2. Custom conversion registration and usage
        // -----------------------------------------------------------------
        // Register a conversion from String to CustomType
        converter.addConversion(String.class, CustomType.class,
                (from, conv) -> new CustomType((String) from));

        // Verify the custom conversion works
        CustomType custom = converter.convert("customValue", CustomType.class);
        assertNotNull(custom);
        assertEquals(new CustomType("customValue"), custom);

        // -----------------------------------------------------------------
        // 3. Verify that the same Converter instance re‑uses cached converters
        //    (no explicit API to inspect the cache, but we can call again
        //    and expect the same result without exception)
        // -----------------------------------------------------------------
        Long cachedLong = converter.convert("35", Long.class);
        assertEquals(Long.valueOf(35L), cachedLong);
    }
}
