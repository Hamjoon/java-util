package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToString_9_SDTest {

    // Simple POJO to verify that Converter uses the object's toString() when no special conversion exists
    static class Dummy {
        @Override
        public String toString() {
            return "DummyString";
        }
    }

    @Test
    public void testConvertToString() {
        // 1. Null input should return null
        assertNull("convertToString(null) must return null", Converter.convertToString(null));

        // 2. Primitive wrapper conversion – should use the standard toString representation
        assertEquals("123", Converter.convertToString(Integer.valueOf(123)));
        assertEquals("true", Converter.convertToString(Boolean.TRUE));

        // 3. Array conversion – use an Object array (Integer[]) because the library does not handle primitive arrays directly
        Integer[] intArray = {1, 2, 3};
        assertEquals("[1, 2, 3]", Converter.convertToString(intArray));

        // 4. Collection conversion – should produce a readable list representation
        java.util.List<String> list = java.util.Arrays.asList("a", "b", "c");
        assertEquals("[a, b, c]", Converter.convertToString(list));

        // 5. Custom object – when no specific converter is registered, the object's toString() is used
        Dummy dummy = new Dummy();
        assertEquals("DummyString", Converter.convertToString(dummy));
    }
}
