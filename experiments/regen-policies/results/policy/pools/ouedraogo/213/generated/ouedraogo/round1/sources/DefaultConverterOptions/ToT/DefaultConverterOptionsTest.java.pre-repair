package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.time.ZoneId;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultConverterOptions}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Construction – internal maps are instantiated and empty.</li>
 *   <li>{@code getCustomOption(String)} – normal retrieval, null handling,
 *       type‑safety and ClassCastException on mismatched casts.</li>
 *   <li>{@code getConverterOverrides()} – map identity, mutability, and
 *       interaction with {@link Converter.ConversionPair} and {@link Convert}.</li>
 *   <li>Default methods inherited from {@link ConverterOptions} – they should
 *       return {@code null} (the interface supplies default implementations).</li>
 * </ul>
 *
 * <p>No mocking frameworks are used; all objects are real instances created
 * via public constructors or reflective access to the private fields required
 * for test setup.
 */
public class DefaultConverterOptionsTest {

    private DefaultConverterOptions options;

    // reflective handles to the private maps – used to seed data for the tests
    private Field customOptionsField;
    private Field converterOverridesField;

    @Before
    public void setUp() throws Exception {
        options = new DefaultConverterOptions();

        // obtain private fields once
        customOptionsField = DefaultConverterOptions.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);

        converterOverridesField = DefaultConverterOptions.class.getDeclaredField("converterOverrides");
        converterOverridesField.setAccessible(true);
    }

    /*** ----------  Constructor / internal state ---------- ***/

    @Test
    public void constructor_initializesEmptyMaps() throws Exception {
        Map<?, ?> customMap = (Map<?, ?>) customOptionsField.get(options);
        Map<?, ?> overridesMap = (Map<?, ?>) converterOverridesField.get(options);

        assertNotNull("customOptions map must be instantiated", customMap);
        assertNotNull("converterOverrides map must be instantiated", overridesMap);
        assertTrue("customOptions map must be empty initially", customMap.isEmpty());
        assertTrue("converterOverrides map must be empty initially", overridesMap.isEmpty());
    }

    /*** ----------  getCustomOption(String) ---------- ***/

    @Test
    public void getCustomOption_returnsStoredValue() throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customOptionsField.get(options);
        customMap.put("answer", Integer.valueOf(42));

        Integer result = options.getCustomOption("answer");
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void getCustomOption_unknownName_returnsNull() {
        // No entry was added for this key
        assertNull(options.getCustomOption("nonexistent"));
    }

    @Test
    public void getCustomOption_nullName_returnsNull() {
        // ConcurrentHashMap does not allow null keys – we cannot put one.
        // The method should simply return null when asked for a null name.
        assertNull(options.getCustomOption(null));
    }

    @Test(expected = ClassCastException.class)
    public void getCustomOption_wrongCast_throwsClassCastException() throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) customOptionsField.get(options);
        customMap.put("text", "hello world");

        // The stored value is a String; requesting it as Integer forces a ClassCastException.
        @SuppressWarnings("unused")
        Integer bogus = options.getCustomOption("text");
    }

    /*** ----------  getConverterOverrides() ---------- ***/

    @Test
    public void getConverterOverrides_returnsSameMapInstance() {
        Map<Converter.ConversionPair, Convert<?>> mapFromGetter = options.getConverterOverrides();
        assertNotNull(mapFromGetter);
        // The map returned must be the exact internal map – modifications should be reflected.
        assertSame("Returned map must be the internal map", mapFromGetter,
                getInternalOverridesMap());
    }

    @Test
    public void getConverterOverrides_isMutable_andAcceptsValidEntries() {
        Map<Converter.ConversionPair, Convert<?>> overrides = options.getConverterOverrides();

        // Build a legitimate ConversionPair – the public API supplies a constructor with source/target.
        Converter.ConversionPair pair = new Converter.ConversionPair(String.class, Integer.class);

        // Simple Convert implementation that parses an Integer from a String.
        Convert<Integer> stringToInt = new Convert<Integer>() {
            @Override
            public Integer convert(Object from, Converter converter) {
                return Integer.valueOf((String) from);
            }
        };

        // Insert the entry
        overrides.put(pair, stringToInt);

        // Verify that the internal map now contains the entry
        Map<Converter.ConversionPair, Convert<?>> internal = getInternalOverridesMap();
        assertEquals(1, internal.size());
        assertTrue(internal.containsKey(pair));
        assertSame(stringToInt, internal.get(pair));
    }

    /*** ----------  Default methods from ConverterOptions ---------- ***/

    @Test
    public void defaultMethods_returnNull() {
        // All default methods defined in the interface return null unless overridden.
        assertNull(options.getZoneId());
        assertNull(options.getLocale());
        assertNull(options.getCharset());
        assertNull(options.getClassLoader());
        assertNull(options.getTimeZone());
        assertNull(options.trueChar());
        assertNull(options.falseChar());
    }

    /*** ----------  Helper --------------------------------------------------- ***/

    /**
     * Retrieves the internal {@code converterOverrides} map via reflection.
     * Used to verify that the map returned by {@link #getConverterOverrides()}
     * is the same instance.
     */
    @SuppressWarnings("unchecked")
    private Map<Converter.ConversionPair, Convert<?>> getInternalOverridesMap() {
        try {
            return (Map<Converter.ConversionPair, Convert<?>>) converterOverridesField.get(options);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}
