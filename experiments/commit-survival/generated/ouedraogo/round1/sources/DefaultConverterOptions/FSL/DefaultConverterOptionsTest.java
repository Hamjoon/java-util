package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.AbstractMap.SimpleEntry;

/**
 * Unit tests for {@link DefaultConverterOptions}.
 */
public class DefaultConverterOptionsTest {

    /**
     * Verify that the default constructor creates non‑null, empty maps of the expected types.
     */
    @Test
    public void testConstructorInitializesEmptyMaps() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // The custom options map must be a ConcurrentHashMap and initially empty.
        Field customField = DefaultConverterOptions.class.getDeclaredField("customOptions");
        customField.setAccessible(true);
        Object customMap = customField.get(opts);
        assertNotNull("customOptions map should not be null", customMap);
        assertTrue("customOptions should be a ConcurrentHashMap",
                customMap instanceof ConcurrentHashMap);
        assertTrue("customOptions map should be empty", ((Map<?, ?>) customMap).isEmpty());

        // The converter overrides map must also be a ConcurrentHashMap and initially empty.
        Field overridesField = DefaultConverterOptions.class.getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        Object overridesMap = overridesField.get(opts);
        assertNotNull("converterOverrides map should not be null", overridesMap);
        assertTrue("converterOverrides should be a ConcurrentHashMap",
                overridesMap instanceof ConcurrentHashMap);
        assertTrue("converterOverrides map should be empty", ((Map<?, ?>) overridesMap).isEmpty());
    }

    /**
     * Verify that {@link DefaultConverterOptions#getCustomOption(String)} returns null when the key is absent
     * or when the supplied name itself is null.
     */
    @Test
    public void testGetCustomOptionReturnsNullForMissingOrNullKey() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // Missing key
        assertNull("Missing key should return null", opts.getCustomOption("noSuchKey"));

        // Null key – ConcurrentHashMap permits null keys? Actually it does not, but the method simply forwards to get().
        // Since the map is empty, the result is null regardless of the key value.
        assertNull("Null key should return null", opts.getCustomOption(null));
    }

    /**
     * Verify that values placed into the internal customOptions map can be retrieved via the generic
     * {@code getCustomOption} method with the correct type.
     */
    @Test
    public void testGetCustomOptionReturnsCorrectValue() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // Insert a String value via reflection
        Field customField = DefaultConverterOptions.class.getDeclaredField("customOptions");
        customField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customField.get(opts);
        customMap.put("stringKey", "hello world");
        customMap.put("intKey", 42);
        customMap.put("booleanKey", Boolean.TRUE);

        // Retrieve with the appropriate generic type
        String str = opts.getCustomOption("stringKey");
        Integer i = opts.getCustomOption("intKey");
        Boolean b = opts.getCustomOption("booleanKey");

        assertEquals("hello world", str);
        assertEquals(Integer.valueOf(42), i);
        assertEquals(Boolean.TRUE, b);
    }

    /**
     * Verify that a {@link ClassCastException} is thrown when the caller expects a different type
     * than the one stored in the custom options map.
     */
    @Test(expected = ClassCastException.class)
    public void testGetCustomOptionTypeMismatchThrowsException() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // Put a String under a key
        Field customField = DefaultConverterOptions.class.getDeclaredField("customOptions");
        customField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customField.get(opts);
        customMap.put("mixedKey", "I am a string");

        // Attempt to retrieve it as an Integer – should cause a ClassCastException
        opts.getCustomOption("mixedKey"); // compile‑time generic inferred as Object, so force cast
        Integer bogus = opts.<Integer>getCustomOption("mixedKey");
        // The line above triggers the exception; the test will pass because of the expected exception.
    }

    /**
     * Verify that {@link DefaultConverterOptions#getConverterOverrides()} returns the internal map,
     * that the same instance is returned on repeated calls, and that entries can be added and retrieved.
     */
    @Test
    public void testConverterOverridesMapBehavior() {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides1 = opts.getConverterOverrides();
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides2 = opts.getConverterOverrides();

        // The two references must point to the same map instance.
        assertSame("Repeated calls should return the same map instance", overrides1, overrides2);
        assertTrue("Map should be initially empty", overrides1.isEmpty());

        // Create a dummy Convert implementation for testing.
        Convert<String> dummyConvert = new Convert<String>() {
            @Override
            public String convert(Object from, Converter converter) {
                return from == null ? null : from.toString();
            }
        };

        // Use a SimpleEntry as the map key.
        Map.Entry<Class<?>, Class<?>> key = new SimpleEntry<>(Object.class, String.class);
        overrides1.put(key, dummyConvert);

        // Verify that the entry is visible via the second reference.
        assertEquals("Map should contain the inserted entry", dummyConvert, overrides2.get(key));
        assertEquals("Map size should be 1 after insertion", 1, overrides1.size());

        // Verify that the stored Convert works as expected.
        String result = dummyConvert.convert(12345, null);
        assertEquals("12345", result);
    }

    /**
     * Verify that modifications to the {@code converterOverrides} map are reflected
     * in the object returned by {@code getConverterOverrides()} even after the map
     * has been cleared.
     */
    @Test
    public void testConverterOverridesCanBeClearedAndReused() {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides = opts.getConverterOverrides();

        // Insert an entry.
        Map.Entry<Class<?>, Class<?>> key = new SimpleEntry<>(Number.class, String.class);
        Convert<String> convert = (from, converter) -> from == null ? null : from.toString();
        overrides.put(key, convert);
        assertFalse("Map should not be empty after insertion", overrides.isEmpty());

        // Clear the map.
        overrides.clear();
        assertTrue("Map should be empty after clear()", overrides.isEmpty());

        // Re‑insert a different entry and verify it works.
        Map.Entry<Class<?>, Class<?>> newKey = new SimpleEntry<>(String.class, Integer.class);
        Convert<Integer> intConvert = (from, converter) -> from == null ? null : Integer.valueOf(from.toString());
        overrides.put(newKey, intConvert);
        assertEquals(intConvert, opts.getConverterOverrides().get(newKey));
    }
}
