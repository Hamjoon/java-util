package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Map;

/**
 * Tests for {@link DefaultConverterOptions#getConverterOverrides()}.
 */
public class DefaultConverterOptions_getConverterOverrides_2_STest {

    @Test
    public void testGetConverterOverrides() throws Exception {
        // Create a fresh options instance – it should start with no overrides.
        DefaultConverterOptions options = new DefaultConverterOptions();
        assertTrue("Overrides map should be empty initially", options.getConverterOverrides().isEmpty());

        // --------------------------------------------------------------------
        // Build a ConversionPair via reflection because its constructor is
        // not public. This mirrors the way the library creates pairs internally.
        // --------------------------------------------------------------------
        Constructor<Converter.ConversionPair> ctor =
                Converter.ConversionPair.class.getDeclaredConstructor(Class.class, Class.class);
        ctor.setAccessible(true);
        Converter.ConversionPair pair = ctor.newInstance(String.class, Integer.class);

        // Mock a Convert implementation – we don't need the real type, just a placeholder.
        Object mockConvert = Mockito.mock(Object.class);

        // Register the mock conversion directly into the mutable overrides map.
        @SuppressWarnings("unchecked")
        Map<Converter.ConversionPair, Object> overrides = (Map) options.getConverterOverrides();
        overrides.put(pair, mockConvert);

        // Retrieve the overrides map and verify its contents.
        assertEquals("Overrides map should contain exactly one entry", 1, overrides.size());
        assertThat("Overrides map should contain the registered pair and converter",
                overrides, Matchers.hasEntry(pair, mockConvert));
    }
}
