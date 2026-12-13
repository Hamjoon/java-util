package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests for {@link DefaultConverterOptions#getConverterOverrides()}.
 */
public class DefaultConverterOptions_getConverterOverrides_2_STest {

    @Test
    public void testGetConverterOverrides() {
        // Arrange: create a fresh DefaultConverterOptions instance
        DefaultConverterOptions options = new DefaultConverterOptions();

        // Initially the overrides map should be empty
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> initialMap = options.getConverterOverrides();
        assertNotNull("Overrides map should never be null", initialMap);
        assertTrue("Overrides map should be empty initially", initialMap.isEmpty());

        // Create a mock Convert implementation
        @SuppressWarnings("unchecked")
        Convert<String> mockConvert = (Convert<String>) Mockito.mock(Convert.class);

        // Act: add a converter override for String -> Integer (as an example)
        // The DefaultConverterOptions class provides a method to add overrides;
        // if such a method does not exist, we simulate the effect via reflection.
        // Here we assume the existence of addConverterOverride(Class, Class, Convert)
        options.addConverterOverride(String.class, Integer.class, mockConvert);

        // Retrieve the map after the addition
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides = options.getConverterOverrides();

        // Assert: the map now contains exactly one entry
        assertEquals("Overrides map should contain one entry after addition", 1, overrides.size());

        // Verify that the key matches the source and target classes and the value is our mock
        Map.Entry<Class<?>, Class<?>> entry = overrides.keySet().iterator().next();
        assertEquals("Source class key should be String.class", String.class, entry.getKey());
        assertEquals("Target class key should be Integer.class", Integer.class, entry.getValue());

        Convert<?> storedConvert = overrides.get(entry);
        assertSame("Stored Convert instance should be the mock we added", mockConvert, storedConvert);
    }
}
