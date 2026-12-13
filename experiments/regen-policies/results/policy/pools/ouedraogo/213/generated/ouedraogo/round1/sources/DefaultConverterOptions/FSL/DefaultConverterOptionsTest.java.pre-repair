package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class DefaultConverterOptionsTest {

    /**
     * Simple {@link Convert} implementation that converts an {@link Object}
     * to its {@link Integer} representation via {@link Integer#valueOf(String)}.
     */
    private static class ToIntegerConvert implements Convert<Integer> {
        @Override
        public Integer convert(Object from, Converter converter) {
            return Integer.valueOf(String.valueOf(from));
        }
    }

    /**
     * Helper to create a {@link Converter.ConversionPair}. The library
     * provides a public constructor that accepts source and target classes.
     */
    private static Converter.ConversionPair pair(Class<?> source, Class<?> target) {
        return new Converter.ConversionPair(source, target);
    }

    @Test
    public void testGetCustomOptionStoresAndRetrievesValue() {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // store a String value
        String key = "myString";
        String value = "hello";
        // The internal map is not exposed, so we use reflection to put a value.
        // This is acceptable in a unit‑test because we want to verify the public API.
        try {
            java.lang.reflect.Field field = DefaultConverterOptions.class.getDeclaredField("customOptions");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) field.get(options);
            map.put(key, value);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // retrieve via the generic getter
        String retrieved = options.getCustomOption(key);
        assertEquals("The retrieved value should match the stored one", value, retrieved);
    }

    @Test
    public void testGetCustomOptionReturnsNullWhenAbsent() {
        DefaultConverterOptions options = new DefaultConverterOptions();
        assertNull("Non‑existent key should return null", options.getCustomOption("doesNotExist"));
    }

    @Test(expected = ClassCastException.class)
    public void testGetCustomOptionTypeSafety() {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // Store an Integer under a key
        try {
            java.lang.reflect.Field field = DefaultConverterOptions.class.getDeclaredField("customOptions");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) field.get(options);
            map.put("number", Integer.valueOf(42));
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // Attempt to retrieve it as a String – should throw ClassCastException
        @SuppressWarnings("unused")
        String bogus = options.getCustomOption("number");
    }

    @Test
    public void testGetConverterOverridesIsMutableAndReflectsAdditions() {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // The map returned should be the internal mutable map.
        Map<Converter.ConversionPair, Convert<?>> overrides = options.getConverterOverrides();
        assertTrue("The overrides map should be a ConcurrentHashMap",
                overrides instanceof ConcurrentHashMap);

        // Add a conversion override
        Converter.ConversionPair cp = pair(String.class, Integer.class);
        Convert<Integer> conv = new ToIntegerConvert();
        overrides.put(cp, conv);

        // Verify that the entry is present via the same map reference
        assertTrue("Overrides should contain the newly added pair", overrides.containsKey(cp));
        assertEquals("The stored Convert instance should be the same", conv, overrides.get(cp));
    }

    @Test(expected = NullPointerException.class)
    public void testConverterOverridesRejectsNullKey() {
        DefaultConverterOptions options = new DefaultConverterOptions();
        Map<Converter.ConversionPair, Convert<?>> overrides = options.getConverterOverrides();
        // ConcurrentHashMap does not allow null keys; this should throw NPE.
        overrides.put(null, new ToIntegerConvert());
    }

    @Test(expected = NullPointerException.class)
    public void testConverterOverridesRejectsNullValue() {
        DefaultConverterOptions options = new DefaultConverterOptions();
        Map<Converter.ConversionPair, Convert<?>> overrides = options.getConverterOverrides();
        // ConcurrentHashMap does not allow null values; this should throw NPE.
        overrides.put(pair(String.class, Integer.class), null);
    }

    @Test
    public void testMultipleOverridesDoNot interfere() {
        DefaultConverterOptions options = new DefaultConverterOptions();
        Map<Converter.ConversionPair, Convert<?>> overrides = options.getConverterOverrides();

        Converter.ConversionPair cp1 = pair(String.class, Integer.class);
        Converter.ConversionPair cp2 = pair(Integer.class, String.class);

        Convert<Integer> toInt = new ToIntegerConvert();
        Convert<String> toString = (from, converter) -> String.valueOf(from);

        overrides.put(cp1, toInt);
        overrides.put(cp2, toString);

        assertEquals("toInt should be stored for cp1", toInt, overrides.get(cp1));
        assertEquals("toString should be stored for cp2", toString, overrides.get(cp2));
        assertNotEquals("Different keys should map to different converters", overrides.get(cp1), overrides.get(cp2));
    }
}
