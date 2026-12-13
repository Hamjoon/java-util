package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultConverterOptionsTest {

    private DefaultConverterOptions options;

    @Before
    public void setUp() {
        options = new DefaultConverterOptions();
    }

    /**
     * Helper to obtain the private {@code customOptions} field via reflection.
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> getCustomOptionsMap() throws Exception {
        Field f = DefaultConverterOptions.class.getDeclaredField("customOptions");
        f.setAccessible(true);
        return (Map<String, Object>) f.get(options);
    }

    /**
     * Helper to obtain the private {@code converterOverrides} field via reflection.
     */
    @SuppressWarnings("unchecked")
    private Map<Converter.ConversionPair, Convert<?>> getConverterOverridesMap() throws Exception {
        Field f = DefaultConverterOptions.class.getDeclaredField("converterOverrides");
        f.setAccessible(true);
        return (Map<Converter.ConversionPair, Convert<?>>) f.get(options);
    }

    // ----------------------------------------------------------------------
    // Basic tests for constructor initial state
    // ----------------------------------------------------------------------
    @Test
    public void testConstructorInitialState() throws Exception {
        // The internal maps should be instances of ConcurrentHashMap and be empty.
        Map<String, Object> customMap = getCustomOptionsMap();
        Map<Converter.ConversionPair, Convert<?>> overridesMap = getConverterOverridesMap();

        assertNotNull("customOptions map should be instantiated", customMap);
        assertTrue("customOptions map should be empty", customMap.isEmpty());

        assertNotNull("converterOverrides map should be instantiated", overridesMap);
        assertTrue("converterOverrides map should be empty", overridesMap.isEmpty());

        // Public getters must return the same instances.
        assertSame("getConverterOverrides should return the internal map", overridesMap, options.getConverterOverrides());
    }

    // ----------------------------------------------------------------------
    // Tests for getCustomOption
    // ----------------------------------------------------------------------
    @Test
    public void testGetCustomOptionReturnsNullWhenNotPresent() {
        assertNull("Getting a non‑existent option should return null", options.getCustomOption("unknownKey"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetCustomOptionWithNullNameThrowsNPE() {
        // ConcurrentHashMap does not allow null keys – expect NPE.
        options.getCustomOption(null);
    }

    @Test
    public void testGetCustomOptionAfterPuttingValueViaReflection() throws Exception {
        Map<String, Object> customMap = getCustomOptionsMap();
        customMap.put("myOption", 12345);

        Integer value = options.getCustomOption("myOption");
        assertNotNull("Value should be retrieved after insertion via reflection", value);
        assertEquals("Retrieved value should match the stored one", Integer.valueOf(12345), value);
    }

    // ----------------------------------------------------------------------
    // Tests for getConverterOverrides
    // ----------------------------------------------------------------------
    @Test
    public void testGetConverterOverridesIsMutableAndReflectsChanges() {
        Map<Converter.ConversionPair, Convert<?>> overrides = options.getConverterOverrides();
        assertNotNull("Overrides map must not be null", overrides);
        assertTrue("Overrides map should start empty", overrides.isEmpty());

        // Create dummy ConversionPair and Convert instances using Mockito.
        Converter.ConversionPair pair = Mockito.mock(Converter.ConversionPair.class);
        Convert<String> converter = Mockito.mock(Convert.class);

        overrides.put(pair, converter);
        assertEquals("Map should contain one entry after put", 1, overrides.size());
        assertSame("Stored converter should be the same instance", converter, overrides.get(pair));
    }

    @Test(expected = NullPointerException.class)
    public void testPutNullKeyIntoConverterOverridesThrowsNPE() {
        Map<Converter.ConversionPair, Convert<?>> overrides = options.getConverterOverrides();
        // ConcurrentHashMap does not permit null keys.
        overrides.put(null, Mockito.mock(Convert.class));
    }

    @Test(expected = NullPointerException.class)
    public void testPutNullValueIntoConverterOverridesThrowsNPE() {
        Map<Converter.ConversionPair, Convert<?>> overrides = options.getConverterOverrides();
        Converter.ConversionPair pair = Mockito.mock(Converter.ConversionPair.class);
        // ConcurrentHashMap does not permit null values.
        overrides.put(pair, null);
    }

    // ----------------------------------------------------------------------
    // Edge‑case: verify that the map returned is the exact internal instance
    // ----------------------------------------------------------------------
    @Test
    public void testGetConverterOverridesReturnsExactInternalMap() throws Exception {
        Map<Converter.ConversionPair, Convert<?>> internalMap = getConverterOverridesMap();
        Map<Converter.ConversionPair, Convert<?>> returnedMap = options.getConverterOverrides();
        assertSame("Returned map must be the exact internal map instance", internalMap, returnedMap);
    }
}
