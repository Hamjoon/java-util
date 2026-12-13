package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultConverterOptions_getConverterOverrides_2_SBTest {

    @Test
    public void testGetConverterOverrides() throws Exception {
        // Arrange: create the options instance
        DefaultConverterOptions options = new DefaultConverterOptions();

        // Build a map with a known entry
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> expectedMap = new HashMap<>();

        // key: (String.class, Integer.class)
        Map.Entry<Class<?>, Class<?>> key = new AbstractMap.SimpleEntry<>(String.class, Integer.class);
        // value: a mock Convert implementation
        @SuppressWarnings("unchecked")
        Convert<Object> mockConvert = (Convert<Object>) Mockito.mock(Convert.class);
        expectedMap.put(key, mockConvert);

        // Use reflection to inject the map into the private field "converterOverrides"
        Field field = DefaultConverterOptions.class.getDeclaredField("converterOverrides");
        field.setAccessible(true);
        field.set(options, expectedMap);

        // Act: retrieve the map via the public getter
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> actualMap = options.getConverterOverrides();

        // Assert: the returned map is the same instance we injected
        assertSame("The returned map should be the same instance that was set via reflection", expectedMap, actualMap);
        // And it contains the expected entry
        assertTrue("The map should contain the key we added", actualMap.containsKey(key));
        assertEquals("The value associated with the key should be the mock Convert", mockConvert, actualMap.get(key));
    }
}
