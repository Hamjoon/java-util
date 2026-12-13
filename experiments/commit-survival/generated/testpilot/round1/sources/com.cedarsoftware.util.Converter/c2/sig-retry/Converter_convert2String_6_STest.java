package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class Converter_convert2String_6_STest {

    @Test
    public void testConvert2String() {
        // null → empty string (the current Converter implementation returns an empty string for null)
        assertEquals("", Converter.convert2String(null));

        // simple String → quoted JSON string
        assertEquals("\"hello world\"", Converter.convert2String("hello world"));

        // primitive wrapper types
        assertEquals("123", Converter.convert2String(Integer.valueOf(123)));
        assertEquals("45.67", Converter.convert2String(Double.valueOf(45.67)));
        assertEquals("true", Converter.convert2String(Boolean.TRUE));

        // primitive array
        int[] intArray = new int[]{1, 2, 3};
        assertEquals("[1,2,3]", Converter.convert2String(intArray));

        // Object array
        String[] strArray = new String[]{"a", "b", "c"};
        assertEquals("[\"a\",\"b\",\"c\"]", Converter.convert2String(strArray));

        // List
        List<String> list = Arrays.asList("x", "y");
        assertEquals("[\"x\",\"y\"]", Converter.convert2String(list));

        // Map with a single entry (order is deterministic for a single entry)
        Map<String, Integer> map = new HashMap<>();
        map.put("age", 30);
        assertEquals("{\"age\":30}", Converter.convert2String(map));

        // Nested structures
        Map<String, Object> complex = new LinkedHashMap<>();
        complex.put("name", "Bob");
        complex.put("scores", new int[]{10, 20});
        complex.put("active", true);
        String expected = "{\"name\":\"Bob\",\"scores\":[10,20],\"active\":true}";
        assertEquals(expected, Converter.convert2String(complex));
    }
}
