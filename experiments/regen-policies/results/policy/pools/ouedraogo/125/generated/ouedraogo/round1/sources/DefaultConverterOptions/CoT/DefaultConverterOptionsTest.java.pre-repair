package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter.ConversionPair;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultConverterOptionsTest {

    /**
     * Public methods of {@link DefaultConverterOptions}
     * ------------------------------------------------
     * 1. {@code public DefaultConverterOptions()}
     * 2. {@code public <T> T getCustomOption(String name)}
     * 3. {@code public Map<ConversionPair, Convert<?>> getConverterOverrides()}
     */

    /* ---------------------------------------------------------------------- */
    /* Basic functionality tests                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructor_InitialState() {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // No custom options have been set – getCustomOption should return null
        assertNull("Custom option for unknown key must be null", opts.getCustomOption("anyKey"));

        // The overrides map must be empty right after construction
        Map<ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();
        assertNotNull("Overrides map must not be null", overrides);
        assertTrue("Overrides map must be empty initially", overrides.isEmpty());

        // The returned map should be a ConcurrentHashMap (the implementation used internally)
        assertThat(overrides, instanceOf(ConcurrentHashMap.class));
    }

    @Test
    public void testGetCustomOption_ReturnsStoredValue() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // Inject a value into the private customOptions map via reflection
        Field customField = DefaultConverterOptions.class.getDeclaredField("customOptions");
        customField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customField.get(opts);
        customMap.put("myKey", 42);

        // Retrieve the value using the public API – generic cast should work
        Integer retrieved = opts.getCustomOption("myKey");
        assertEquals(Integer.valueOf(42), retrieved);
    }

    @Test
    public void testGetCustomOption_TypeSafety() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // Put an Integer value
        Field customField = DefaultConverterOptions.class.getDeclaredField("customOptions");
        customField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customField.get(opts);
        customMap.put("num", 100);

        // Correct type retrieval works
        Integer correct = opts.getCustomOption("num");
        assertEquals(Integer.valueOf(100), correct);

        // Incorrect type retrieval should throw ClassCastException
        try {
            String wrong = opts.getCustomOption("num"); // expects String, but stored Integer
            fail("Expected ClassCastException when casting to wrong type, got: " + wrong);
        } catch (ClassCastException expected) {
            // expected path
        }
    }

    @Test(expected = NullPointerException.class)
    public void testGetCustomOption_NullKeyThrows() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        // ConcurrentHashMap does not allow null keys – the method should propagate NPE
        opts.getCustomOption(null);
    }

    @Test
    public void testGetConverterOverrides_InitialEmptyAndMutable() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();

        // Initially empty
        assertTrue(overrides.isEmpty());

        // Create a simple Convert implementation
        Convert<String> stringConvert = new Convert<String>() {
            @Override
            public String convert(Object from, Converter converter) {
                return from.toString();
            }
        };

        // Add an entry via the returned map
        ConversionPair pair = new ConversionPair(Integer.class, String.class);
        overrides.put(pair, stringConvert);

        // Verify that the map now contains the entry
        assertEquals(1, overrides.size());
        assertTrue(overrides.containsKey(pair));
        assertSame(stringConvert, overrides.get(pair));
    }

    @Test(expected = NullPointerException.class)
    public void testGetConverterOverrides_NullKeyThrows() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();

        // ConcurrentHashMap does not allow null keys
        overrides.put(null, new Convert<Object>() {
            @Override
            public Object convert(Object from, Converter converter) {
                return from;
            }
        });
    }

    @Test(expected = NullPointerException.class)
    public void testGetConverterOverrides_NullValueThrows() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();

        // ConcurrentHashMap does not allow null values
        overrides.put(new ConversionPair(String.class, Integer.class), null);
    }

    /* ---------------------------------------------------------------------- */
    /* Edge‑case / exception handling tests                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetCustomOption_KeyNotPresentReturnsNull() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        assertNull("Non‑existent key must return null", opts.getCustomOption("missing"));
    }

    @Test
    public void testGetConverterOverrides_ReturnsLiveReference() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // Obtain the map reference
        Map<ConversionPair, Convert<?>> map1 = opts.getConverterOverrides();

        // Modify it directly
        ConversionPair pair = new ConversionPair(Long.class, String.class);
        Convert<String> conv = (from, converter) -> String.valueOf(from);
        map1.put(pair, conv);

        // Retrieve the map again and ensure the change is visible
        Map<ConversionPair, Convert<?>> map2 = opts.getConverterOverrides();
        assertSame("Both calls must return the same live map instance", map1, map2);
        assertTrue("Inserted entry must be visible through subsequent calls", map2.containsKey(pair));
    }
}
