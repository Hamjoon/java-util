package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.util.Map;
import java.util.AbstractMap;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.Assert.*;

public class DefaultConverterOptionsTest {

    /**
     * List of public methods in DefaultConverterOptions (including inherited default methods):
     *
     * 1. <T> T getCustomOption(String name)
     * 2. Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> getConverterOverrides()
     *
     * The class also provides a public no‑arg constructor.
     */

    /**
     * Basic test that the constructor creates non‑null internal maps.
     */
    @Test
    public void testConstructorInitializesMaps() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // Use reflection to access the private fields and verify they are instantiated
        java.lang.reflect.Field customField = DefaultConverterOptions.class.getDeclaredField("customOptions");
        customField.setAccessible(true);
        Object customMap = customField.get(opts);
        assertNotNull("customOptions map should be non‑null after construction", customMap);
        assertTrue(customMap instanceof ConcurrentHashMap);

        java.lang.reflect.Field overridesField = DefaultConverterOptions.class.getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        Object overridesMap = overridesField.get(opts);
        assertNotNull("converterOverrides map should be non‑null after construction", overridesMap);
        assertTrue(overridesMap instanceof ConcurrentHashMap);
    }

    /**
     * Verify that getCustomOption returns the value that was stored in the internal map.
     */
    @Test
    public void testGetCustomOptionReturnsStoredValue() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // Insert a value via reflection (no public setter exists)
        java.lang.reflect.Field field = DefaultConverterOptions.class.getDeclaredField("customOptions");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) field.get(opts);
        map.put("answer", 42);

        Integer result = opts.getCustomOption("answer");
        assertEquals(Integer.valueOf(42), result);
    }

    /**
     * Verify that a missing option returns null.
     */
    @Test
    public void testGetCustomOptionReturnsNullWhenAbsent() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        String result = opts.getCustomOption("nonexistent");
        assertNull(result);
    }

    /**
     * Passing null as the option name should simply return null (Map#get accepts null keys).
     */
    @Test
    public void testGetCustomOptionWithNullNameReturnsNull() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Object result = opts.getCustomOption(null);
        assertNull(result);
    }

    /**
     * The method performs an unchecked cast; if the stored value type does not match the
     * expected generic type, a ClassCastException is thrown at runtime.
     */
    @Test(expected = ClassCastException.class)
    public void testGetCustomOptionClassCastException() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // Store an Integer but later request it as a String
        java.lang.reflect.Field field = DefaultConverterOptions.class.getDeclaredField("customOptions");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) field.get(opts);
        map.put("mismatch", 123);

        // This line should throw ClassCastException
        opts.getCustomOption("mismatch"); // generic type inferred as Object, need explicit cast
        // Force a cast to String to trigger the exception
        String bogus = opts.<String>getCustomOption("mismatch");
    }

    /**
     * Ensure that the converterOverrides map is initially empty.
     */
    @Test
    public void testGetConverterOverridesInitiallyEmpty() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides = opts.getConverterOverrides();
        assertNotNull(overrides);
        assertTrue("Overrides map should be empty after construction", overrides.isEmpty());
    }

    /**
     * Verify that the map returned by getConverterOverrides is mutable and reflects changes.
     */
    @Test
    public void testGetConverterOverridesIsMutable() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides = opts.getConverterOverrides();

        // Create a dummy Convert implementation
        Convert<String> dummyConvert = new Convert<String>() {
            @Override
            public String convert(Object from, Converter converter) {
                return from == null ? null : from.toString();
            }
        };

        // Use AbstractMap.SimpleEntry as the key
        Map.Entry<Class<?>, Class<?>> key = new AbstractMap.SimpleEntry<>(Integer.class, String.class);
        overrides.put(key, dummyConvert);

        assertEquals(1, overrides.size());
        assertSame(dummyConvert, overrides.get(key));
    }

    /**
     * Edge case: adding a null key or null value to the overrides map.
     * ConcurrentHashMap does not allow null keys or values; attempting to do so should
     * result in a NullPointerException.
     */
    @Test(expected = NullPointerException.class)
    public void testGetConverterOverridesRejectsNullKey() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides = opts.getConverterOverrides();
        overrides.put(null, null); // should throw NPE
    }
}
