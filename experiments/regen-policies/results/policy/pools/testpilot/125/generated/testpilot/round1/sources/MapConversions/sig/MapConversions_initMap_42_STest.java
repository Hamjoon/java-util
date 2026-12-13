package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_initMap_42_STest {

    // Simple POJO used for the bean‑to‑map conversion test
    public static class Person {
        private final String name;
        private final int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public String getName() { return name; }
        public int getAge() { return age; }
    }

    @Test
    public void testInitMap() {
        // Arrange – a bean instance and a mock Converter that simply returns the original value
        Person bean = new Person("Alice", 30);
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        Map<String, ?> result = MapConversions.initMap(bean, converter);

        // Assert – the result must be a map containing the bean's properties with the original values
        assertNotNull("Resulting map must not be null", result);
        // The implementation returns a CompactMap for bean conversion; verify the concrete type
        assertThat(result, instanceOf(CompactMap.class));

        assertEquals("Alice", result.get("name"));
        assertEquals(30, result.get("age"));

        // Verify that the converter was invoked for each property value
        Mockito.verify(converter, Mockito.times(2))
               .convert(Mockito.any(), Mockito.any());
    }
}
