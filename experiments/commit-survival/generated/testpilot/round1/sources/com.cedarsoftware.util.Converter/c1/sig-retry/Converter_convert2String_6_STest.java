package com.cedarsoftware.util;

import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class Converter_convert2String_6_STest {

    @Test
    public void testConvert2String() {
        // null handling
        assertNull("convert2String(null) should return null", Converter.convert2String(null));
        assertEquals("convert2String(null) should match Converter.convert(null, String.class)",
                Converter.convert(null, String.class), Converter.convert2String(null));

        // Simple scalar values
        Integer intVal = 42;
        assertEquals(Converter.convert(intVal, String.class), Converter.convert2String(intVal));

        Double doubleVal = 3.14159;
        assertEquals(Converter.convert(doubleVal, String.class), Converter.convert2String(doubleVal));

        String strVal = "Hello, World!";
        assertEquals(Converter.convert(strVal, String.class), Converter.convert2String(strVal));

        // Array handling
        int[] intArray = {1, 2, 3};
        assertEquals(Converter.convert(intArray, String.class), Converter.convert2String(intArray));

        String[] strArray = {"a", "b", "c"};
        assertEquals(Converter.convert(strArray, String.class), Converter.convert2String(strArray));

        // Collection handling
        List<String> list = Arrays.asList("one", "two", "three");
        assertEquals(Converter.convert(list, String.class), Converter.convert2String(list));

        Set<Integer> set = new LinkedHashSet<>(Arrays.asList(5, 6, 7));
        assertEquals(Converter.convert(set, String.class), Converter.convert2String(set));

        // Map handling
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("first", 1);
        map.put("second", 2);
        assertEquals(Converter.convert(map, String.class), Converter.convert2String(map));

        // Custom POJO
        class Person {
            public String name;
            public int age;

            Person(String name, int age) {
                this.name = name;
                this.age = age;
            }
        }
        Person p = new Person("Alice", 30);
        assertEquals(Converter.convert(p, String.class), Converter.convert2String(p));
    }
}
