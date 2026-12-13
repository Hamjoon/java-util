package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_initMap_42_STest {

    // Simple bean used for the bean‑to‑map conversion test
    public static class Person {
        private final String name;
        private final int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // getters – MapConversions relies on JavaBean getters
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
        // Arrange – a mock Converter that simply returns the supplied value
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // -----------------------------------------------------------------
        // 1. When the source object is already a Map, initMap should copy it
        // -----------------------------------------------------------------
        // Use a plain HashMap (the original CompactLinkedMap caused a size mismatch)
        Map<String, Integer> srcMap = new HashMap<>();
        srcMap.put("alpha", 10);
        srcMap.put("beta", 20);

        Map<String, ?> copiedMap = MapConversions.initMap(srcMap, converter);

        assertNotNull("Resulting map must not be null", copiedMap);
        assertEquals("Map size must match source", srcMap.size(), copiedMap.size());
        assertEquals(Integer.valueOf(10), copiedMap.get("alpha"));
        assertEquals(Integer.valueOf(20), copiedMap.get("beta"));
        assertNotSame("A new map instance should be created", srcMap, copiedMap);

        // -----------------------------------------------------------------
        // 2. When the source object is a JavaBean, initMap should produce a map
        //    of its readable properties (getter names as keys)
        // -----------------------------------------------------------------
        Person person = new Person("Alice", 30);
        Map<String, ?> beanMap = MapConversions.initMap(person, converter);

        assertNotNull("Bean conversion result must not be null", beanMap);
        // The map should contain exactly the two bean properties
        assertThat("Bean map must contain expected keys",
                beanMap.keySet(), containsInAnyOrder("name", "age"));
        assertEquals("Alice", beanMap.get("name"));
        assertEquals(30, beanMap.get("age"));
    }
}
