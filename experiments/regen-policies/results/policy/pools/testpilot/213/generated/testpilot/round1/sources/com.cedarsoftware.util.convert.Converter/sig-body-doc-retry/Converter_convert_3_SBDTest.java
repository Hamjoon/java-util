package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert_3_SBDTest {

    /** Simple custom type used for a custom conversion test. */
    static class MyCustom {
        final String value;
        MyCustom(String value) { this.value = value; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyCustom)) return false;
            MyCustom other = (MyCustom) o;
            return value.equals(other.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return "MyCustom{" + "value='" + value + '\'' + '}';
        }
    }

    @Test
    public void testConvert() {
        // Basic built‑in conversion: String → Integer
        Converter converter = new Converter(new ConverterOptions());
        Integer intResult = converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        // Null handling for reference types – should return null
        assertNull(converter.convert(null, Integer.class));

        // Null handling for primitive types – should return the default primitive value (0 for int)
        int primitiveInt = converter.convert(null, int.class);
        assertEquals(0, primitiveInt);

        // Register a custom conversion and verify it works
        converter.addConversion(String.class, MyCustom.class,
                (from, conv) -> new MyCustom((String) from));

        MyCustom customResult = converter.convert("hello", MyCustom.class);
        assertEquals(new MyCustom("hello"), customResult);
    }
}
