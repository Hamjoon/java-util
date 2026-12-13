package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_initMap_46_STest {

    // Simple bean used for the conversion test
    public static class TestBean {
        private final String name;
        private final int age;

        public TestBean(String name, int age) {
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
        // -----------------------------------------------------------------
        // 1) When the source object is already a Map, initMap should return it
        // -----------------------------------------------------------------
        Map<String, Integer> sourceMap = new HashMap<>();
        sourceMap.put("x", 10);
        sourceMap.put("y", 20);

        Map<String, ?> resultFromMap = MapConversions.initMap(sourceMap, null);
        // The same instance should be returned (no copy)
        assertSame("initMap should return the original map when the source is a Map", sourceMap, resultFromMap);

        // -----------------------------------------------------------------
        // 2) When the source object is a bean, initMap should create a map of its
        //    readable properties and run each value through the supplied Converter.
        // -----------------------------------------------------------------
        TestBean bean = new TestBean("Alice", 25);

        // Mock a Converter that prefixes every value with "converted:"
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Object.class)))
                .thenAnswer(invocation -> "converted:" + invocation.getArgument(0));

        Map<String, ?> resultFromBean = MapConversions.initMap(bean, mockConverter);

        // Verify that the map contains the expected keys
        assertEquals("Bean conversion should produce exactly two entries", 2, resultFromBean.size());
        assertTrue("Resulting map should contain key 'name'", resultFromBean.containsKey("name"));
        assertTrue("Resulting map should contain key 'age'", resultFromBean.containsKey("age"));

        // Verify that the values have been passed through the mock converter
        assertEquals("converted:Alice", resultFromBean.get("name"));
        assertEquals("converted:25", resultFromBean.get("age"));
    }
}
