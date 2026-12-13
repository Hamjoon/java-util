package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Unit tests for {@link DefaultConverterOptions}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API surface (constructor, {@code getCustomOption}, {@code getConverterOverrides}).</li>
 *   <li>Typical usage scenarios.</li>
 *   <li>Edge‑case handling such as {@code null} arguments and type mismatches.</li>
 *   <li>Exception paths triggered by the underlying {@link ConcurrentHashMap} (e.g. null keys/values).</li>
 * </ul>
 */
public class DefaultConverterOptionsTest {

    @Test
    public void testConstructorInitialState() {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // No custom options have been stored – any lookup should return null
        assertNull("Custom option for unknown key should be null", opts.getCustomOption("anyKey"));

        // The converter‑overrides map must be non‑null and initially empty
        Map<Converter.ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();
        assertNotNull("Overrides map must not be null", overrides);
        assertTrue("Overrides map should be empty after construction", overrides.isEmpty());
    }

    @Test
    public void testGetCustomOptionReturnsStoredValue() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // Use reflection to insert entries into the private customOptions map
        Field field = DefaultConverterOptions.class.getDeclaredField("customOptions");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) field.get(opts);
        customMap.put("stringKey", "stringValue");
        customMap.put("intKey", Integer.valueOf(123));

        // Retrieve with matching generic type
        String s = opts.getCustomOption("stringKey");
        assertEquals("stringValue", s);

        Integer i = opts.getCustomOption("intKey");
        assertEquals(Integer.valueOf(123), i);
    }

    @Test
    public void testGetCustomOptionWithNullName() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        // ConcurrentHashMap permits a null key lookup – it simply returns null
        assertNull("Getting a custom option with a null name should return null", opts.getCustomOption(null));
    }

    @Test(expected = ClassCastException.class)
    public void testGetCustomOptionMismatchedTypeThrows() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // Insert an Integer but later request it as a String
        Field field = DefaultConverterOptions.class.getDeclaredField("customOptions");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) field.get(opts);
        customMap.put("number", Integer.valueOf(7));

        // The generic cast performed inside getCustomOption will cause a ClassCastException
        opts.getCustomOption("number"); // inferred as String, cast fails
    }

    @Test
    public void testGetConverterOverridesIsEmptyInitially() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<Converter.ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();
        assertNotNull("Overrides map must not be null", overrides);
        assertTrue("Overrides map should be empty initially", overrides.isEmpty());
    }

    @Test
    public void testGetConverterOverridesAddAndRetrieveEntry() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<Converter.ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();

        // Create a conversion pair and a simple Convert implementation
        Converter.ConversionPair pair = new Converter.ConversionPair(String.class, Integer.class);
        Convert<Integer> convert = new Convert<Integer>() {
            @Override
            public Integer convert(Object from, Converter converter) {
                return Integer.valueOf(from.toString());
            }
        };

        // Put the entry into the map and verify it is stored correctly
        overrides.put(pair, convert);
        assertEquals("Overrides map should contain exactly one entry", 1, overrides.size());
        assertTrue("Overrides map must contain the inserted pair", overrides.containsKey(pair));
        assertSame("Stored Convert instance should be the same as the one added", convert, overrides.get(pair));
    }

    @Test
    public void testGetConverterOverridesSameInstanceReturned() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<Converter.ConversionPair, Convert<?>> first = opts.getConverterOverrides();
        Map<Converter.ConversionPair, Convert<?>> second = opts.getConverterOverrides();
        assertSame("Multiple calls to getConverterOverrides() must return the same map instance", first, second);
    }

    @Test(expected = NullPointerException.class)
    public void testGetConverterOverridesNullKeyThrows() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<Converter.ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();

        // ConcurrentHashMap does not allow null keys – should throw NPE
        overrides.put(null, new Convert<Object>() {
            @Override
            public Object convert(Object from, Converter converter) {
                return from;
            }
        });
    }

    @Test(expected = NullPointerException.class)
    public void testGetConverterOverridesNullValueThrows() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<Converter.ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();

        // ConcurrentHashMap does not allow null values – should throw NPE
        Converter.ConversionPair pair = new Converter.ConversionPair(Object.class, Object.class);
        overrides.put(pair, null);
    }
}
