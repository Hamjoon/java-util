package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.junit.Before;

import java.nio.charset.Charset;
import java.time.ZoneId;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import java.util.AbstractMap.SimpleEntry;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultConverterOptionsTest {

    private DefaultConverterOptions options;

    @Before
    public void setUp() {
        options = new DefaultConverterOptions();
    }

    /** -----------------------------------------------------------------------
     *  Public method list (extracted from the source)
     *  -----------------------------------------------------------------------
     *  1. <T> T getCustomOption(String name)
     *  2. Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> getConverterOverrides()
     *  (plus the default methods declared in ConverterOptions which are inherited)
     *  ----------------------------------------------------------------------- */

    // -----------------------------------------------------------------------
    //  Basic test cases
    // -----------------------------------------------------------------------

    @Test
    public void testGetCustomOptionReturnsNullWhenAbsent() {
        assertNull("Custom option that was never set should be null", options.getCustomOption("missing"));
    }

    @Test
    public void testGetCustomOptionWithValueAndCorrectCasting() throws Exception {
        // Use reflection to insert a value into the private customOptions map
        java.lang.reflect.Field field = DefaultConverterOptions.class.getDeclaredField("customOptions");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) field.get(options);
        map.put("answer", 42);

        Integer result = options.getCustomOption("answer");
        assertEquals(Integer.valueOf(42), result);
    }

    @Test(expected = ClassCastException.class)
    public void testGetCustomOptionWithWrongCastThrowsException() throws Exception {
        java.lang.reflect.Field field = DefaultConverterOptions.class.getDeclaredField("customOptions");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) field.get(options);
        map.put("stringVal", "hello");

        // This should throw ClassCastException because we ask for Integer
        options.getCustomOption("stringVal");
    }

    @Test
    public void testGetConverterOverridesInitiallyEmpty() {
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides = options.getConverterOverrides();
        assertNotNull("Overrides map should never be null", overrides);
        assertTrue("Overrides map should be empty initially", overrides.isEmpty());
    }

    @Test
    public void testGetConverterOverridesIsMutableAndReflectsChanges() {
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides = options.getConverterOverrides();

        // Create a simple Convert implementation for testing
        Convert<String> stringConvert = new Convert<String>() {
            @Override
            public String convert(Object from, Converter converter) {
                return from == null ? null : from.toString();
            }
        };

        Map.Entry<Class<?>, Class<?>> key = new SimpleEntry<>(Object.class, String.class);
        overrides.put(key, stringConvert);

        assertEquals("Overrides map should contain the inserted entry", 1, overrides.size());
        assertSame("The stored Convert instance should be the one we added", stringConvert,
                overrides.get(key));
    }

    @Test(expected = NullPointerException.class)
    public void testGetConverterOverridesRejectsNullKey() {
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> overrides = options.getConverterOverrides();
        overrides.put(null, null); // ConcurrentHashMap does not permit null keys or values
    }

    // -----------------------------------------------------------------------
    //  Tests for default methods inherited from ConverterOptions
    // -----------------------------------------------------------------------

    @Test
    public void testDefaultZoneIdIsNull() {
        assertNull("Default zoneId should be null", ((ConverterOptions) options).getZoneId());
    }

    @Test
    public void testDefaultLocaleIsNull() {
        assertNull("Default locale should be null", ((ConverterOptions) options).getLocale());
    }

    @Test
    public void testDefaultCharsetIsNull() {
        assertNull("Default charset should be null", ((ConverterOptions) options).getCharset());
    }

    @Test
    public void testDefaultClassLoaderIsNull() {
        assertNull("Default classLoader should be null", ((ConverterOptions) options).getClassLoader());
    }

    @Test
    public void testDefaultTimeZoneIsNull() {
        assertNull("Default time zone should be null", ((ConverterOptions) options).getTimeZone());
    }

    @Test
    public void testDefaultTrueCharIsNull() {
        assertNull("Default trueChar should be null", ((ConverterOptions) options).trueChar());
    }

    @Test
    public void testDefaultFalseCharIsNull() {
        assertNull("Default falseChar should be null", ((ConverterOptions) options).falseChar());
    }

    // -----------------------------------------------------------------------
    //  Edge‑case / exception handling tests for custom options map via reflection
    // -----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testPutNullKeyIntoCustomOptionsThrowsNPE() throws Exception {
        java.lang.reflect.Field field = DefaultConverterOptions.class.getDeclaredField("customOptions");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) field.get(options);
        map.put(null, "value");
    }

    @Test(expected = NullPointerException.class)
    public void testPutNullValueIntoCustomOptionsThrowsNPE() throws Exception {
        java.lang.reflect.Field field = DefaultConverterOptions.class.getDeclaredField("customOptions");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) field.get(options);
        map.put("key", null);
    }
}
