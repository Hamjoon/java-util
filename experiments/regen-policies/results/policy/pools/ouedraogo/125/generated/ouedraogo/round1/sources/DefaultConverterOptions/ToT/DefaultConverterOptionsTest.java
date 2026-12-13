package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultConverterOptions}.
 *
 * <p>The class under test has only two public behaviours:
 * <ul>
 *   <li>{@code <T> T getCustomOption(String name)}</li>
 *   <li>{@code Map<ConversionPair, Convert<?>> getConverterOverrides()}</li>
 * </ul>
 * The tests below cover:
 * <ul>
 *   <li>Correct initialisation of internal maps.</li>
 *   <li>Typical usage – storing and retrieving custom options.</li>
 *   <li>Edge cases – {@code null} keys, missing keys, {@code null} values.</li>
 *   <li>Behaviour of the overrides map – mutability, type safety and correct key handling.</li>
 *   <li>Verification that the concrete map implementations are {@link ConcurrentHashMap} as declared.</li>
 * </ul>
 *
 * <p>No mocking frameworks are used; a tiny concrete {@link Convert} implementation is provided
 * to exercise the generic map of overrides.</p>
 */
public class DefaultConverterOptionsTest {

    /** Simple {@link Convert} implementation used for the overrides map tests. */
    private static class IncrementConvert implements Convert<Integer> {
        @Override
        public Integer convert(Object from, Converter converter) {
            // Very small conversion: treat the input as an Integer and add one.
            return ((Integer) from) + 1;
        }
    }

    /** Helper to create a fresh instance for each test. */
    private DefaultConverterOptions newOptions() {
        return new DefaultConverterOptions();
    }

    /* --------------------------------------------------------------------- *
     *  Constructor / internal state tests
     * --------------------------------------------------------------------- */

    @Test
    public void testConstructorInitialisesEmptyConcurrentMaps() {
        DefaultConverterOptions opts = newOptions();

        // The internal maps are not directly visible, but we can inspect them through the public API.
        Map<String, Object> customMap = extractCustomMap(opts);
        Map<Converter.ConversionPair, Convert<?>> overridesMap = opts.getConverterOverrides();

        assertThat(customMap, instanceOf(ConcurrentHashMap.class));
        assertThat(overridesMap, instanceOf(ConcurrentHashMap.class));

        assertTrue("custom options map should start empty", customMap.isEmpty());
        assertTrue("converter overrides map should start empty", overridesMap.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  getCustomOption(String) tests
     * --------------------------------------------------------------------- */

    @Test
    public void testGetCustomOptionReturnsStoredValue() {
        DefaultConverterOptions opts = newOptions();

        // Store a value via the underlying map (the class does not expose a setter)
        Map<String, Object> customMap = extractCustomMap(opts);
        customMap.put("answer", 42);
        customMap.put("greeting", "hello");

        Integer answer = opts.getCustomOption("answer");
        String greeting = opts.getCustomOption("greeting");

        assertEquals(Integer.valueOf(42), answer);
        assertEquals("hello", greeting);
    }

    @Test
    public void testGetCustomOptionReturnsNullWhenKeyMissing() {
        DefaultConverterOptions opts = newOptions();

        assertNull("Missing key should yield null", opts.getCustomOption("nonexistent"));
    }

    @Test
    public void testGetCustomOptionHandlesNullKeyGracefully() {
        DefaultConverterOptions opts = newOptions();

        // ConcurrentHashMap permits null values but not null keys – putting null key throws NPE.
        // Therefore we only test the getter side; it should simply return null without throwing.
        assertNull("Null key must return null rather than throw", opts.getCustomOption(null));
    }

    @Test
    public void testGetCustomOptionCanStoreAndReturnNullValue() {
        DefaultConverterOptions opts = newOptions();

        Map<String, Object> customMap = extractCustomMap(opts);
        customMap.put("nullable", null);

        Object value = opts.getCustomOption("nullable");
        assertNull("Stored null value must be retrieved as null", value);
    }

    /* --------------------------------------------------------------------- *
     *  getConverterOverrides() tests
     * --------------------------------------------------------------------- */

    @Test
    public void testGetConverterOverridesReturnsMutableMap() {
        DefaultConverterOptions opts = newOptions();

        Map<Converter.ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();

        // Create a conversion pair (Integer -> Integer) and a dummy converter.
        Converter.ConversionPair pair = new Converter.ConversionPair(Integer.class, Integer.class);
        Convert<Integer> inc = new IncrementConvert();

        // Put the override into the map.
        overrides.put(pair, inc);

        // Verify that the map now contains the entry.
        assertTrue("Overrides map should contain the inserted pair", overrides.containsKey(pair));
        assertSame("Stored Convert instance must be the same", inc, overrides.get(pair));
    }

    @Test
    public void testConverterOverridesKeyEqualityWorks() {
        DefaultConverterOptions opts = newOptions();

        Map<Converter.ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();

        // Two distinct ConversionPair objects with same source/target must be equal.
        Converter.ConversionPair pair1 = new Converter.ConversionPair(String.class, Integer.class);
        Converter.ConversionPair pair2 = new Converter.ConversionPair(String.class, Integer.class);

        assertEquals("ConversionPair equality based on source/target", pair1, pair2);
        assertEquals("hashCode must also match", pair1.hashCode(), pair2.hashCode());

        Convert<Integer> dummy = new IncrementConvert();
        overrides.put(pair1, dummy);

        // Retrieval via the second, equal key should succeed.
        assertSame("Lookup with equal key must return the same Convert", dummy, overrides.get(pair2));
    }

    @Test
    public void testOverridesMapIsConcurrentHashMap() {
        DefaultConverterOptions opts = newOptions();

        Map<Converter.ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();

        assertThat("Overrides map implementation should be ConcurrentHashMap",
                overrides, instanceOf(ConcurrentHashMap.class));
    }

    /* --------------------------------------------------------------------- *
     *  Utility: reflectively obtain the private customOptions map.
     *  This is acceptable for a unit‑test because the class under test does not expose a setter.
     * --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private Map<String, Object> extractCustomMap(DefaultConverterOptions opts) {
        try {
            java.lang.reflect.Field field = DefaultConverterOptions.class.getDeclaredField("customOptions");
            field.setAccessible(true);
            return (Map<String, Object>) field.get(opts);
        } catch (Exception e) {
            throw new RuntimeException("Failed to reflectively access customOptions map", e);
        }
    }
}
