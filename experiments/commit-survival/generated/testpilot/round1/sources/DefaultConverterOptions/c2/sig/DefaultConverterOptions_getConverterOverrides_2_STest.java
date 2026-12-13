package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultConverterOptions_getConverterOverrides_2_STest {

    @Test
    public void testGetConverterOverrides() {
        // Create the options object
        DefaultConverterOptions options = new DefaultConverterOptions();

        // Retrieve the overrides map – it should be non‑null and initially empty
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> firstMap = options.getConverterOverrides();
        assertNotNull("Overrides map must not be null", firstMap);
        assertTrue("Overrides map should be empty initially", firstMap.isEmpty());

        // Verify that repeated calls return the same map instance (no defensive copy)
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> secondMap = options.getConverterOverrides();
        assertSame("Subsequent calls must return the same map instance", firstMap, secondMap);

        // Prepare a dummy converter and a map entry key
        @SuppressWarnings("unchecked")
        Convert<Integer> dummyConverter = Mockito.mock(Convert.class);
        Map.Entry<Class<?>, Class<?>> key = new AbstractMap.SimpleEntry<>(String.class, Integer.class);

        // Add an entry directly to the map
        firstMap.put(key, dummyConverter);

        // The options object should now reflect the added entry
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> afterPut = options.getConverterOverrides();
        assertEquals("Overrides map should contain exactly one entry after put", 1, afterPut.size());
        assertTrue("Overrides map must contain the inserted key", afterPut.containsKey(key));
        assertSame("The stored converter must be the same instance that was put",
                dummyConverter, afterPut.get(key));
    }
}
