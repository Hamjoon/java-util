package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter.ConversionPair;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class DefaultConverterOptionsTest {

    /**
     * Helper that uses reflection to expose the private {@code customOptions} map.
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> getCustomOptionsMap(DefaultConverterOptions options) throws Exception {
        Field f = DefaultConverterOptions.class.getDeclaredField("customOptions");
        f.setAccessible(true);
        return (Map<String, Object>) f.get(options);
    }

    /**
     * Helper that uses reflection to expose the private {@code converterOverrides} map.
     */
    @SuppressWarnings("unchecked")
    private Map<ConversionPair, Convert<?>> getConverterOverridesMap(DefaultConverterOptions options) throws Exception {
        Field f = DefaultConverterOptions.class.getDeclaredField("converterOverrides");
        f.setAccessible(true);
        return (Map<ConversionPair, Convert<?>>) f.get(options);
    }

    @Test
    public void testConstructorInitializesMaps() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        Map<String, Object> customMap = getCustomOptionsMap(opts);
        Map<ConversionPair, Convert<?>> overridesMap = getConverterOverridesMap(opts);

        assertNotNull("customOptions map must be non‑null", customMap);
        assertNotNull("converterOverrides map must be non‑null", overridesMap);

        // Both maps are expected to be ConcurrentHashMap instances (implementation detail)
        assertTrue(customMap instanceof ConcurrentHashMap);
        assertTrue(overridesMap instanceof ConcurrentHashMap);
    }

    @Test
    public void testGetCustomOptionReturnsStoredValue() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<String, Object> customMap = getCustomOptionsMap(opts);

        // Store a few different typed values
        customMap.put("stringKey", "hello");
        customMap.put("intKey", 42);
        customMap.put("booleanKey", Boolean.TRUE);

        // Retrieval via the public API should return the correct type and value
        String s = opts.getCustomOption("stringKey");
        Integer i = opts.getCustomOption("intKey");
        Boolean b = opts.getCustomOption("booleanKey");

        assertEquals("hello", s);
        assertEquals(Integer.valueOf(42), i);
        assertTrue(b);
    }

    @Test
    public void testGetCustomOptionReturnsNullWhenMissing() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        // No entry has been added for this key
        Object result = opts.getCustomOption("nonExistingKey");
        assertNull("Missing key should return null", result);
    }

    @Test
    public void testGetConverterOverridesReturnsLiveMap() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // The map returned by the API should be the same instance used internally
        Map<ConversionPair, Convert<?>> apiMap = opts.getConverterOverrides();
        Map<ConversionPair, Convert<?>> internalMap = getConverterOverridesMap(opts);
        assertSame("API map must be the internal map instance", internalMap, apiMap);

        // Prepare a dummy Convert implementation
        Convert<String> dummyConvert = (from, converter) -> "converted:" + from;

        // Create a ConversionPair for String -> Integer (arbitrary choice)
        ConversionPair pair = new ConversionPair(String.class, Integer.class);

        // Add entry via the API map
        apiMap.put(pair, dummyConvert);

        // Verify that the internal map sees the entry
        assertTrue("Internal map should contain the newly added pair", internalMap.containsKey(pair));
        assertSame("Stored Convert must be the same instance", dummyConvert, internalMap.get(pair));

        // Also test that a second insertion works and does not affect previous entry
        ConversionPair anotherPair = new ConversionPair(Integer.class, String.class);
        Convert<Integer> anotherConvert = (from, converter) -> (Integer) from + 1;
        internalMap.put(anotherPair, anotherConvert);

        assertEquals("Both entries should be present", 2, apiMap.size());
        assertSame(anotherConvert, apiMap.get(anotherPair));
    }

    @Test
    public void testConverterOverridesMapIsMutableAndThreadSafe() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();

        // Populate the map concurrently from two threads
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                ConversionPair p = new ConversionPair(String.class, String.class);
                overrides.put(p, (from, c) -> from);
            }
        });

        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                ConversionPair p = new ConversionPair(Integer.class, Integer.class);
                overrides.put(p, (from, c) -> from);
            }
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        // After both threads finish, the map should contain at least the two distinct keys
        assertTrue("Map must contain String->String pair", overrides.keySet().stream()
                .anyMatch(p -> p.getSource() == String.class && p.getTarget() == String.class));
        assertTrue("Map must contain Integer->Integer pair", overrides.keySet().stream()
                .anyMatch(p -> p.getSource() == Integer.class && p.getTarget() == Integer.class));
    }

    @Test
    public void testConversionPairEqualityAndHashCodeAffectMapBehavior() {
        ConversionPair pair1 = new ConversionPair(String.class, Integer.class);
        ConversionPair pair2 = new ConversionPair(String.class, Integer.class);
        ConversionPair pair3 = new ConversionPair(Integer.class, String.class);

        // Equality
        assertEquals("Pairs with same source/target must be equal", pair1, pair2);
        assertNotEquals("Pairs with different source/target must not be equal", pair1, pair3);

        // Hash code consistency
        assertEquals(pair1.hashCode(), pair2.hashCode());
        // Not required that different pairs have different hash codes, but they usually do
        // We'll just ensure the map treats them as distinct keys
        Map<ConversionPair, String> map = new ConcurrentHashMap<>();
        map.put(pair1, "first");
        map.put(pair3, "second");

        assertEquals("first", map.get(pair2)); // pair2 resolves to same entry as pair1
        assertEquals("second", map.get(pair3));
    }
}
