package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class Converter_convertToString_9_STest {

    @Test
    public void testConvertToString() {
        // null handling
        assertNull("convertToString(null) should return null", Converter.convertToString(null));

        // primitive wrappers and simple types
        assertEquals("123", Converter.convertToString(Integer.valueOf(123)));
        assertEquals("true", Converter.convertToString(Boolean.TRUE));
        assertEquals("3.14", Converter.convertToString(Double.valueOf(3.14)));

        // arrays – primitive array is not supported, expect IllegalArgumentException
        try {
            Converter.convertToString(new int[]{1, 2, 3});
            fail("Expected IllegalArgumentException for primitive int[] conversion");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // object array – supported
        assertEquals("[a, b, c]", Converter.convertToString(new String[]{"a", "b", "c"}));

        // collections
        List<Integer> list = Arrays.asList(4, 5, 6);
        assertEquals("[4, 5, 6]", Converter.convertToString(list));

        // maps – order is predictable with LinkedHashMap
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("{one=1, two=2}", Converter.convertToString(map));

        // custom object – should fall back to its toString()
        class Dummy {
            @Override
            public String toString() {
                return "DummyObject";
            }
        }
        Dummy dummy = new Dummy();
        assertEquals("DummyObject", Converter.convertToString(dummy));
    }
}
