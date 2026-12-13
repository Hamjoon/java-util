package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.AbstractMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Unit tests for {@link DefaultConverterOptions}.
 */
public class DefaultConverterOptionsTest {

    /**
     * Helper method to obtain a private field via reflection.
     */
    private static Field getDeclaredField(Class<?> clazz, String name) throws NoSuchFieldException {
        Field f = clazz.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    @Test
    public void testConstructorCreatesEmptyMaps() throws Exception {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // Verify the internal customOptions map is empty
        Field customField = getDeclaredField(DefaultConverterOptions.class, "customOptions");
        Map<?, ?> customMap = (Map<?, ?>) customField.get(options);
        assertTrue("customOptions should be empty after construction", customMap.isEmpty());

        // Verify the internal converterOverrides map is empty
        Field overridesField = getDeclaredField(DefaultConverterOptions.class, "converterOverrides");
        Map<?, ?> overridesMap = (Map<?, ?>) overridesField.get(options);
        assertTrue("converterOverrides should be empty after construction", overridesMap.isEmpty());
    }

    @Test
    public void testGetCustomOptionReturnsStoredValue() throws Exception {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // Insert a value into the private customOptions map via reflection
        Field customField = getDeclaredField(DefaultConverterOptions.class, "customOptions");
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customField.get(options);
        customMap.put("answer", 42);

        // Retrieve the value using the public API
        Integer result = options.getCustomOption("answer");
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testGetCustomOptionGenericCasting() throws Exception {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // Store a String value
        Field customField = getDeclaredField(DefaultConverterOptions.class, "customOptions");
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customField.get(options);
        customMap.put("greeting", "hello");

        // Correct type retrieval succeeds
        String greeting = options.getCustomOption("greeting");
        assertEquals("hello", greeting);
    }

    @Test(expected = ClassCastException.class)
    public void testGetCustomOptionMismatchedTypeThrowsClassCastException() throws Exception {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // Store an Integer but request it as a String
        Field customField = getDeclaredField(DefaultConverterOptions.class, "customOptions");
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customField.get(options);
        customMap.put("number", 123);

        // This should throw ClassCastException due to generic cast inside getCustomOption
        options.getCustomOption("number"); // requesting as String (raw type inference)
    }

    @Test
    public void testGetConverterOverridesReturnsMutableMap() throws Exception {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // The map returned should be the same instance each time
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> firstCall = options.getConverterOverrides();
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> secondCall = options.getConverterOverrides();
        assertSame("getConverterOverrides should return the same map instance", firstCall, secondCall);

        // Initially empty
        assertTrue(firstCall.isEmpty());

        // Add a dummy Convert implementation
        Map.Entry<Class<?>, Class<?>> key = new AbstractMap.SimpleEntry<>(String.class, Integer.class);
        Convert<Integer> dummyConvert = new Convert<Integer>() {
            @Override
            public Integer convert(Object from, Converter converter) {
                return Integer.valueOf(from.toString());
            }
        };
        firstCall.put(key, dummyConvert);

        // Verify that the internal map reflects the addition
        Field overridesField = getDeclaredField(DefaultConverterOptions.class, "converterOverrides");
        @SuppressWarnings("unchecked")
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> internalMap =
                (Map<Map.Entry<Class<?>, Class<?>>, Convert<?>>) overridesField.get(options);
        assertEquals(1, internalMap.size());
        assertTrue(internalMap.containsKey(key));
        assertSame(dummyConvert, internalMap.get(key));
    }

    @Test
    public void testConverterOverridesMapThreadSafetyIsProvidedByConcurrentHashMap() throws Exception {
        // This test does not attempt to provoke concurrency issues but verifies the concrete type.
        DefaultConverterOptions options = new DefaultConverterOptions();
        Map<?, ?> map = options.getConverterOverrides();
        assertTrue("Internal map should be a ConcurrentHashMap", map instanceof ConcurrentHashMap);
    }

    @Test
    public void testCustomOptionsMapThreadSafetyIsProvidedByConcurrentHashMap() throws Exception {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // Use reflection to obtain the map and verify its concrete type
        Field customField = getDeclaredField(DefaultConverterOptions.class, "customOptions");
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customField.get(options);
        assertTrue("customOptions should be a ConcurrentHashMap", customMap instanceof ConcurrentHashMap);
    }
}
