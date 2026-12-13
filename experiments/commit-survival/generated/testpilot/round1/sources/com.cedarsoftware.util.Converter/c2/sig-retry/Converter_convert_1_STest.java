package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link Converter#convert(Object, Class)}.
 */
public class Converter_convert_1_STest {

    /** Simple bean used for map‑to‑bean conversion tests. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for reflection‑based conversion
        public Person() {}
    }

    @Test
    public void testConvert() {
        // 1. String → Integer
        Integer intResult = Converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        // 2. Integer → String
        String strResult = Converter.convert(456, String.class);
        assertEquals("456", strResult);

        // 3. String → Boolean
        Boolean boolResult = Converter.convert("true", Boolean.class);
        assertTrue(boolResult);

        // 4. Null handling – should return null for any target type
        String nullResult = Converter.convert(null, String.class);
        assertNull(nullResult);

        // 5. Map → Custom bean (Person)
        Map<String, Object> map = new HashMap<>();
        map.put("name", "Bob");
        map.put("age", 25);
        // Use the overload that permits map‑to‑bean conversion
        Person personResult = Converter.convert(map, Person.class, true);
        assertNotNull(personResult);
        assertEquals("Bob", personResult.name);
        assertEquals(25, personResult.age);
    }
}
