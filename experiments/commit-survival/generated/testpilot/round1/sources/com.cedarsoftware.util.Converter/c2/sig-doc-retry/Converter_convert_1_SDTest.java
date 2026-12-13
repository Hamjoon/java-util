package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link Converter#convert(Object, Class)} and {@link Convert#convert(Object, Class)}.
 */
public class Converter_convert_1_SDTest {

    /** Simple POJO used for map‑to‑object conversion tests. */
    public static class Person {
        private String name;
        private int age;

        public Person() { }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
    }

    @Test
    public void testConvert() {
        // ----- Simple scalar conversions -------------------------------------------------
        // String → Integer
        Integer intFromString = Converter.convert("456", Integer.class);
        assertEquals(Integer.valueOf(456), intFromString);

        // Integer → String
        String stringFromInt = Converter.convert(789, String.class);
        assertEquals("789", stringFromInt);

        // ----- Map → POJO conversion ------------------------------------------------------
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("name", "Alice");
        sourceMap.put("age", 30);

        // Use Convert.convert for map‑to‑bean conversion (Converter.convert does not support this directly)
        Person person = Convert.convert(sourceMap, Person.class);
        assertNotNull("Conversion should produce a non‑null Person instance", person);
        assertEquals("Alice", person.getName());
        assertEquals(30, person.getAge());

        // ----- Null handling --------------------------------------------------------------
        // Converting a null source should return null for reference types
        Object nullResult = Converter.convert(null, Object.class);
        assertNull("Converting null should yield null", nullResult);
    }
}
