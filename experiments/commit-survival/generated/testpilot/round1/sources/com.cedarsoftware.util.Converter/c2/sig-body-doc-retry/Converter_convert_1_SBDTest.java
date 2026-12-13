package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class Converter_convert_1_SBDTest {

    /** Simple POJO used for map‑to‑bean conversion test */
    public static class SimpleBean {
        public int id;
        public String name;

        // Optional getters/setters (not required for the conversion library)
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    @Test
    public void testConvert() {
        // 1. String → Integer
        Integer intResult = Converter.convert("123", Integer.class);
        assertNotNull(intResult);
        assertEquals(Integer.valueOf(123), intResult);

        // 2. String → Boolean
        Boolean boolResult = Converter.convert("true", Boolean.class);
        assertNotNull(boolResult);
        assertTrue(boolResult);

        // 3. List<Integer> → Integer[]
        // The original test attempted to convert to a primitive int[] which the
        // Converter does not support. Converting to the boxed array type works.
        List<Integer> intList = Arrays.asList(1, 2, 3);
        Integer[] arrayResult = Converter.convert(intList, Integer[].class);
        assertNotNull(arrayResult);
        assertArrayEquals(new Integer[]{1, 2, 3}, arrayResult);

        // 4. Map → SimpleBean
        Map<String, Object> map = new HashMap<>();
        map.put("id", 42);
        map.put("name", "Cedar");
        SimpleBean beanResult = Converter.convert(map, SimpleBean.class);
        assertNotNull(beanResult);
        assertEquals(42, beanResult.id);
        assertEquals("Cedar", beanResult.name);

        // 5. Null handling – null input should yield null output
        Object nullResult = Converter.convert(null, Object.class);
        assertNull(nullResult);
    }
}
