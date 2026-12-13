package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class DefaultConverterOptionsTest {

    /**
     * Verify that a freshly created DefaultConverterOptions instance has non‑null,
     * empty internal maps and that getCustomOption returns {@code null} for any name.
     */
    @Test
    public void testInitialState() {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // The converter‑overrides map should be non‑null and empty
        Map<Converter.ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();
        assertNotNull("converterOverrides map must not be null", overrides);
        assertTrue("converterOverrides map must be empty initially", overrides.isEmpty());

        // No custom options have been added yet
        assertNull("getCustomOption should return null for unknown key", opts.getCustomOption("any"));
    }

    /**
     * Use reflection to inject entries into the private {@code customOptions} map
     * and verify that {@code getCustomOption} returns the stored values with the
     * correct generic type. Also confirm that an inappropriate cast results in
     * {@link ClassCastException}.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testCustomOptionStorageAndRetrieval() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // Obtain the private field 'customOptions'
        Field customOptionsField = DefaultConverterOptions.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        Map<String, Object> customOptions = (Map<String, Object>) customOptionsField.get(opts);
        assertNotNull(customOptions);

        // Populate with different typed values
        customOptions.put("intKey", 42);
        customOptions.put("strKey", "hello");

        // Correct generic retrieval
        Integer intValue = opts.getCustomOption("intKey");
        assertEquals(Integer.valueOf(42), intValue);

        String strValue = opts.getCustomOption("strKey");
        assertEquals("hello", strValue);

        // Retrieval with wrong generic type should throw ClassCastException
        try {
            // Attempt to retrieve the integer as a String
            opts.getCustomOption("intKey");
            // The above line returns Integer, but we force a wrong cast manually
            String bogus = (String) opts.getCustomOption("intKey");
            fail("Expected ClassCastException when casting Integer to String");
        } catch (ClassCastException expected) {
            // expected path
        }

        // Verify that a missing key returns null (no exception)
        assertNull(opts.getCustomOption("missingKey"));
    }

    /**
     * Verify that the map returned by {@code getConverterOverrides} is the same
     * internal map, i.e., modifications to the returned map are reflected in the
     * object’s state.
     */
    @Test
    public void testConverterOverridesMutability() {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        Map<Converter.ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();
        assertNotNull(overrides);
        assertTrue(overrides.isEmpty());

        // Build a ConversionPair key
        Converter.ConversionPair pair = new Converter.ConversionPair(String.class, Integer.class);
        // Simple Convert implementation that parses an Integer from a String
        Convert<Integer> stringToInt = new Convert<Integer>() {
            @Override
            public Integer convert(Object from, Converter converter) {
                return Integer.valueOf((String) from);
            }
        };

        // Put the entry into the map obtained from the object
        overrides.put(pair, stringToInt);
        assertEquals(1, overrides.size());

        // Retrieve the same map again and verify the entry is still present
        Map<Converter.ConversionPair, Convert<?>> overridesAgain = opts.getConverterOverrides();
        assertSame("Returned map instances should be identical", overrides, overridesAgain);
        assertTrue(overridesAgain.containsKey(pair));

        // Verify that the stored Convert works as expected
        Convert<?> retrieved = overridesAgain.get(pair);
        Converter dummyConverter = null; // not used by our Convert implementation
        Object result = retrieved.convert("123", dummyConverter);
        assertEquals(Integer.valueOf(123), result);
    }

    /**
     * Ensure that {@link Converter.ConversionPair} implements proper {@code equals}
     * and {@code hashCode} semantics, which is critical for its use as a map key.
     */
    @Test
    public void testConversionPairEquality() {
        Converter.ConversionPair pair1 = new Converter.ConversionPair(Number.class, String.class);
        Converter.ConversionPair pair2 = new Converter.ConversionPair(Number.class, String.class);
        Converter.ConversionPair pair3 = new Converter.ConversionPair(Integer.class, String.class);

        // Equality based on source and target classes
        assertEquals(pair1, pair2);
        assertEquals(pair1.hashCode(), pair2.hashCode());

        // Different source class => not equal
        assertNotEquals(pair1, pair3);
        // Different target class => not equal
        Converter.ConversionPair pair4 = new Converter.ConversionPair(Number.class, Integer.class);
        assertNotEquals(pair1, pair4);
    }

    /**
     * Verify that {@code getCustomOption(null)} behaves gracefully (returns {@code null})
     * and does not throw an exception, mirroring the behaviour of {@code Map#get(null)}
     * for {@link ConcurrentHashMap} which disallows null keys.
     */
    @Test
    public void testGetCustomOptionWithNullKey() {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // ConcurrentHashMap does not permit null keys; attempting to put null would throw NPE.
        // Therefore we only test the getter side, which should simply return null.
        assertNull("Calling getCustomOption with null should return null", opts.getCustomOption(null));
    }

    /**
     * Confirm that the internal {@code converterOverrides} map does not accept {@code null}
     * keys or values (ConcurrentHashMap contract). The test expects a {@code NullPointerException}
     * when such an attempt is made.
     */
    @Test(expected = NullPointerException.class)
    public void testConverterOverridesRejectNullKey() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<Converter.ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();

        // Attempt to insert a null key – should throw NPE
        overrides.put(null, new Convert<Object>() {
            @Override
            public Object convert(Object from, Converter converter) {
                return from;
            }
        });
    }

    /**
     * Confirm that the internal {@code converterOverrides} map rejects {@code null} values.
     */
    @Test(expected = NullPointerException.class)
    public void testConverterOverridesRejectNullValue() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<Converter.ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();

        Converter.ConversionPair pair = new Converter.ConversionPair(Object.class, Object.class);
        // Attempt to insert a null value – should throw NPE
        overrides.put(pair, null);
    }
}
