package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convert_1_SDUTest {

    // Simple POJO used for custom conversion testing
    static class CustomType {
        private final String value;

        CustomType(String value) {
            this.value = value;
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
        // 1. Static conversion: String -> Long
        Long longResult = Converter.convert("35", Long.class);
        assertEquals(Long.valueOf(35L), longResult);

        // 2. Static conversion: Double -> int (primitive)
        int intResult = Converter.convert(45.0, int.class);
        assertEquals(45, intResult);

        // 3. Static conversion: null -> Integer (object) should be null
        Integer nullObj = Converter.convert(null, Integer.class);
        assertNull(nullObj);

        // 4. Static conversion: null -> int (primitive) should be default 0
        int nullPrim = Converter.convert(null, int.class);
        assertEquals(0, nullPrim);

        // 5. Instance conversion with a custom converter
        Converter instanceConverter = new Converter(new DefaultConverterOptions());
        instanceConverter.addConversion(String.class, CustomType.class,
                (Convert<String, CustomType>) (from, conv) -> new CustomType(from));

        CustomType customResult = instanceConverter.convert("customValue", CustomType.class);
        assertEquals(new CustomType("customValue"), customResult);
    }
}
