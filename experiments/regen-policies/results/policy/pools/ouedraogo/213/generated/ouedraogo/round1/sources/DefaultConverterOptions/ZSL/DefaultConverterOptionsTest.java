package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultConverterOptionsTest {

    /**
     * Verify that a newly created {@code DefaultConverterOptions} instance
     * contains empty internal maps and that {@code getCustomOption} returns {@code null}
     * for any key.
     */
    @Test
    public void testConstructorInitialState() {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // No custom options have been added, so any request should return null.
        assertNull("Custom option should be null for unknown key", options.getCustomOption("anyKey"));

        // The converter overrides map should be empty and mutable.
        Map<Converter.ConversionPair, Convert<?>> overrides = options.getConverterOverrides();
        assertNotNull("Overrides map must not be null", overrides);
        assertTrue("Overrides map should be empty initially", overrides.isEmpty());
    }

    /**
     * Use reflection to inject a custom option into the internal map and verify
     * that {@code getCustomOption} correctly returns the stored value with the
     * expected generic type.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testCustomOptionStorageViaReflection() throws Exception {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // Access the private field 'customOptions' and insert a value.
        Field customOptionsField = DefaultConverterOptions.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        Map<String, Object> customOptionsMap = (Map<String, Object>) customOptionsField.get(options);
        customOptionsMap.put("intOption", Integer.valueOf(123));
        customOptionsMap.put("stringOption", "hello");

        // Retrieve with the correct generic type.
        Integer intValue = options.getCustomOption("intOption");
        assertEquals(Integer.valueOf(123), intValue);

        String stringValue = options.getCustomOption("stringOption");
        assertEquals("hello", stringValue);

        // Retrieving a non‑existent key must still return null.
        assertNull(options.getCustomOption("missingKey"));
    }

    /**
     * Verify that the map returned by {@code getConverterOverrides()} is the
     * same instance used internally and that entries can be added and retrieved.
     * A simple {@link Convert} implementation is used for the test.
     */
    @Test
    public void testConverterOverridesAddAndRetrieve() throws Exception {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // Obtain the map via the public accessor.
        Map<Converter.ConversionPair, Convert<?>> overrides = options.getConverterOverrides();
        assertNotNull(overrides);
        assertTrue(overrides.isEmpty());

        // Build a ConversionPair (source = Integer.class, target = String.class).
        // The ConversionPair class is a static final class; it provides a public
        // constructor that takes source and target classes (this is the typical
        // API for this library). If the constructor is not public, reflection
        // would be required, but for the purpose of this test we assume it is.
        Converter.ConversionPair pair = new Converter.ConversionPair(Integer.class, String.class);

        // Simple Convert implementation that turns any object into its String
        // representation prefixed with "converted:".
        Convert<String> convert = (from, converter) -> "converted:" + from;

        // Add the pair/convert mapping.
        overrides.put(pair, convert);

        // Verify that the map now contains the entry.
        assertEquals(1, overrides.size());
        assertTrue(overrides.containsKey(pair));
        assertSame(convert, overrides.get(pair));

        // Verify that the same map instance is returned on subsequent calls.
        Map<Converter.ConversionPair, Convert<?>> secondCall = options.getConverterOverrides();
        assertSame("Subsequent call should return the same map instance", overrides, secondCall);
    }

    /**
     * Ensure that modifications performed on the map returned by
     * {@code getConverterOverrides()} are reflected in the internal state,
     * confirming that the map is not a defensive copy.
     */
    @Test
    public void testConverterOverridesMutabilityThroughReturnedMap() throws Exception {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // Directly add an entry using the map obtained from the accessor.
        Converter.ConversionPair pair = new Converter.ConversionPair(Long.class, Double.class);
        Convert<Double> convert = (from, converter) -> Double.valueOf(((Number) from).doubleValue());

        options.getConverterOverrides().put(pair, convert);

        // Retrieve the map again and assert that it contains the inserted entry.
        Map<Converter.ConversionPair, Convert<?>> retrieved = options.getConverterOverrides();
        assertEquals(1, retrieved.size());
        assertTrue(retrieved.containsKey(pair));
        assertSame(convert, retrieved.get(pair));
    }

    /**
     * Verify that attempting to retrieve a custom option with a mismatched generic
     * type results in a {@link ClassCastException}. This demonstrates the unchecked
     * nature of the generic cast inside {@code getCustomOption}.
     */
    @Test(expected = ClassCastException.class)
    @SuppressWarnings("unchecked")
    public void testCustomOptionGenericTypeMismatchThrowsClassCastException() throws Exception {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // Insert an Integer as a custom option using reflection.
        Field customOptionsField = DefaultConverterOptions.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        Map<String, Object> customOptionsMap = (Map<String, Object>) customOptionsField.get(options);
        customOptionsMap.put("number", Integer.valueOf(10));

        // Attempt to retrieve it as a String; should throw ClassCastException.
        String badCast = options.getCustomOption("number");
    }
}
