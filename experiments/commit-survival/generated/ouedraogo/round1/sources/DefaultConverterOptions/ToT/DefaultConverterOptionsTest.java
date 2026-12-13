package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.util.AbstractMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.Assert.*;

public class DefaultConverterOptionsTest {

    /**
     * Verify that a newly created DefaultConverterOptions contains empty
     * custom options and converter overrides maps.
     */
    @Test
    public void testConstructorCreatesEmptyMaps() {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // custom options map should be empty
        assertTrue("custom options map should be empty on construction",
                ((Map<?, ?>) getInternalCustomOptions(options)).isEmpty());

        // converter overrides map should be empty
        assertTrue("converter overrides map should be empty on construction",
                options.getConverterOverrides().isEmpty());
    }

    /**
     * Verify that getCustomOption returns the value that was previously
     * put into the internal map, and that the generic cast works for the
     * correct type.
     */
    @Test
    public void testGetCustomOptionReturnsStoredValue() {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // put a value directly into the internal map (allowed by test harness)
        String key = "myOption";
        Integer expected = 42;
        getInternalCustomOptions(options).put(key, expected);

        Integer actual = options.getCustomOption(key);
        assertEquals("Retrieved custom option should match the stored value", expected, actual);
    }

    /**
     * Verify that getCustomOption returns null when the key does not exist.
     */
    @Test
    public void testGetCustomOptionMissingKeyReturnsNull() {
        DefaultConverterOptions options = new DefaultConverterOptions();
        assertNull("Missing custom option should return null", options.getCustomOption("nonexistent"));
    }

    /**
     * Verify that a ClassCastException is thrown when the caller requests a
     * type that does not match the stored value (unchecked cast behavior).
     */
    @Test(expected = ClassCastException.class)
    public void testGetCustomOptionWrongTypeThrowsClassCastException() {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // store a String but request it as Integer
        getInternalCustomOptions(options).put("badOption", "not an integer");

        // This line should throw ClassCastException because of the unchecked cast
        options.getCustomOption("badOption");
    }

    /**
     * Verify that getConverterOverrides returns a mutable map that can be
     * populated and later read back.
     */
    @Test
    public void testGetConverterOverridesMutableAndReflectsChanges() {
        DefaultConverterOptions options = new DefaultConverterOptions();

        // Create a dummy Convert implementation
        Convert<String> dummyConvert = new Convert<String>() {
            @Override
            public String convert(Object from, Converter converter) {
                return from.toString();
            }
        };

        // Use a concrete Map.Entry as key
        Map.Entry<Class<?>, Class<?>> entry = new AbstractMap.SimpleEntry<>(Number.class, String.class);
        options.getConverterOverrides().put(entry, dummyConvert);

        // Retrieve and verify
        Convert<?> retrieved = options.getConverterOverrides().get(entry);
        assertNotNull("Converter should be present after put", retrieved);
        assertSame("Retrieved converter should be the same instance that was put", dummyConvert, retrieved);
    }

    /**
     * Verify that the map returned by getConverterOverrides is the same
     * instance used internally (i.e., modifications via the returned map are
     * visible to subsequent calls).
     */
    @Test
    public void testGetConverterOverridesReturnsSameInstance() {
        DefaultConverterOptions options = new DefaultConverterOptions();

        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> firstReference = options.getConverterOverrides();
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> secondReference = options.getConverterOverrides();

        assertSame("Multiple calls to getConverterOverrides should return the same map instance",
                firstReference, secondReference);
    }

    // ------------------------------------------------------------------------
    // Helper method to expose the private customOptions map for test setup.
    // This uses reflection to avoid violating the “no mocking/subclassing” rule
    // while still keeping the production code unchanged.
    // ------------------------------------------------------------------------
    @SuppressWarnings("unchecked")
    private Map<String, Object> getInternalCustomOptions(DefaultConverterOptions options) {
        try {
            java.lang.reflect.Field field = DefaultConverterOptions.class.getDeclaredField("customOptions");
            field.setAccessible(true);
            return (Map<String, Object>) field.get(options);
        } catch (Exception e) {
            throw new RuntimeException("Failed to access internal customOptions map", e);
        }
    }
}
