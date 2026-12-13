package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_initMap_46_SBTest {

    /** Simple bean used to verify that property introspection works. */
    public static class SimpleBean {
        private final String name;
        private final int age;

        public SimpleBean(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }
    }

    @Test
    public void testInitMap() {
        // -------------------------------------------------
        // 1) Verify conversion of a regular Java bean into a map
        // -------------------------------------------------
        SimpleBean bean = new SimpleBean("Alice", 30);
        Converter mockConverter = Mockito.mock(Converter.class);

        Map<String, ?> beanMap = MapConversions.initMap(bean, mockConverter);
        assertNotNull("Resulting map must not be null", beanMap);
        // The map should contain the bean's readable properties
        assertEquals("Map should contain exactly two entries", 2, beanMap.size());
        assertEquals("Property 'name' should be mapped correctly", "Alice", beanMap.get("name"));
        assertEquals("Property 'age' should be mapped correctly", 30, beanMap.get("age"));

        // -------------------------------------------------
        // 2) Verify that an existing Map is returned (or at least
        //    contains the same entries) unchanged.
        // -------------------------------------------------
        Map<String, Object> original = new LinkedHashMap<>();
        original.put("key1", "value1");
        original.put("key2", 123);

        Map<String, ?> mapResult = MapConversions.initMap(original, mockConverter);
        assertNotNull("Resulting map from a Map source must not be null", mapResult);
        // The returned map must contain the same key/value pairs as the original
        assertEquals("Returned map should have the same size as the original", original.size(), mapResult.size());
        assertEquals("Returned map should contain the same entries as the original", original, mapResult);
    }
}
