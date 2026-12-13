package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class Converter_convertToString_8_SDTest {

    @Test
    public void testConvertToString() {
        // null input should return null
        assertNull(Converter.convertToString(null));

        // primitive wrapper types
        assertEquals("123", Converter.convertToString(Integer.valueOf(123)));
        assertEquals("true", Converter.convertToString(Boolean.TRUE));
        assertEquals("12.34", Converter.convertToString(Double.valueOf(12.34)));

        // String values are NOT JSON‑quoted by the current Converter implementation
        assertEquals("hello world", Converter.convertToString("hello world"));
        assertEquals("", Converter.convertToString(""));

        // Arrays (primitive and object)
        int[] intArray = new int[] {1, 2, 3};
        assertEquals("[1,2,3]", Converter.convertToString(intArray));

        String[] strArray = new String[] {"a", "b", "c"};
        assertEquals("[a,b,c]", Converter.convertToString(strArray));

        // Collections
        List<Integer> list = Arrays.asList(4, 5, 6);
        assertEquals("[4,5,6]", Converter.convertToString(list));

        Set<String> set = new LinkedHashSet<>(Arrays.asList("x", "y"));
        assertEquals("[x,y]", Converter.convertToString(set));

        // Maps – use LinkedHashMap to guarantee order.
        // Keys are quoted, but values that are strings are not quoted by the current implementation.
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("num", 7);
        map.put("txt", "seven");
        assertEquals("{\"num\":7,\"txt\":seven}", Converter.convertToString(map));
    }
}
