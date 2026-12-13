package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * Tests for the static method MapConversions#initMap(Object, Converter).
 */
public class MapConversions_initMap_42_STest {

    // Simple bean used for testing conversion of POJOs to maps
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
        // Arrange – a mock Converter that mimics bean‑to‑map conversion
        // -----------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> {
                   Object source = invocation.getArgument(0);
                   Class<?> target = invocation.getArgument(1);
                   // If the target type is Map and the source is a TestBean,
                   // return a map containing the bean's properties.
                   if (Map.class.isAssignableFrom(target) && source instanceof TestBean) {
                       TestBean bean = (TestBean) source;
                       Map<String, Object> map = new LinkedHashMap<>();
                       map.put("name", bean.getName());
                       map.put("age", bean.getAge());
                       return map;
                   }
                   // For all other cases (e.g., source already a Map) just return the source.
                   return source;
               });

        // -----------------------------------------------------------------
        // Act & Assert – POJO conversion
        // -----------------------------------------------------------------
        TestBean bean = new TestBean("Alice", 25);
        Map<String, ?> beanMap = MapConversions.initMap(bean, converter);
        assertNotNull("Resulting map from bean must not be null", beanMap);
        // The implementation uses a CompactLinkedMap; verify type if possible
        assertTrue("Resulting map should be a CompactLinkedMap",
                beanMap instanceof CompactLinkedMap);
        assertEquals("Bean map should contain exactly two entries", 2, beanMap.size());
        assertEquals("Name property should be present", "Alice", beanMap.get("name"));
        assertEquals("Age property should be present", 25, beanMap.get("age"));

        // -----------------------------------------------------------------
        // Act & Assert – Map conversion (input already a map)
        // -----------------------------------------------------------------
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("x", 10);
        sourceMap.put("y", "hello");
        Map<String, ?> mapFromMap = MapConversions.initMap(sourceMap, converter);
        assertNotNull("Resulting map from existing map must not be null", mapFromMap);
        assertTrue("Resulting map should be a CompactLinkedMap",
                mapFromMap instanceof CompactLinkedMap);
        assertEquals("Map conversion should preserve entry count", 2, mapFromMap.size());
        assertEquals("Value for key 'x' should be preserved", 10, mapFromMap.get("x"));
        assertEquals("Value for key 'y' should be preserved", "hello", mapFromMap.get("y"));

        // -----------------------------------------------------------------
        // Act & Assert – Null input handling
        // -----------------------------------------------------------------
        Map<String, ?> mapFromNull = MapConversions.initMap(null, converter);
        assertNotNull("Resulting map from null must not be null", mapFromNull);
        assertTrue("Resulting map from null should be empty", mapFromNull.isEmpty());
    }
}
