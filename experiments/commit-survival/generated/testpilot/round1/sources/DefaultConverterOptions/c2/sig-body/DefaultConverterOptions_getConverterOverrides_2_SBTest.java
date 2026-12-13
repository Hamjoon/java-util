package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultConverterOptions_getConverterOverrides_2_SBTest {

    @Test
    public void testGetConverterOverrides() {
        // Create the options object
        DefaultConverterOptions options = new DefaultConverterOptions();

        // Retrieve the overrides map – it should be non‑null and initially empty
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides = options.getConverterOverrides();
        assertNotNull("Overrides map should not be null", overrides);
        assertTrue("Overrides map should be empty initially", overrides.isEmpty());

        // Create a dummy entry and a mock Convert implementation
        Map.Entry<Class<?>, Class<?>> entry = new AbstractMap.SimpleEntry<>(String.class, Integer.class);
        @SuppressWarnings("unchecked")
        Convert<Integer> mockConvert = (Convert<Integer>) Mockito.mock(Convert.class);

        // Put the entry into the map via the returned reference
        overrides.put(entry, mockConvert);

        // Verify that the map now contains the entry
        assertEquals("Overrides map should contain one entry", 1, overrides.size());
        assertSame("The stored converter should be the mock we added", mockConvert, overrides.get(entry));

        // Verify that subsequent calls return the same map instance
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overridesAgain = options.getConverterOverrides();
        assertSame("Subsequent calls should return the same map instance", overrides, overridesAgain);
    }
}
