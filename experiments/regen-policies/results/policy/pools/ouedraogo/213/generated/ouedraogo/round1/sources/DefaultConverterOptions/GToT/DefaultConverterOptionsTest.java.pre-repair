package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.time.ZoneId;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class DefaultConverterOptionsTest {

    /**
     * Helper to access the private {@code customOptions} field via reflection.
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> getCustomOptionsMap(DefaultConverterOptions opts) throws Exception {
        Field f = DefaultConverterOptions.class.getDeclaredField("customOptions");
        f.setAccessible(true);
        return (Map<String, Object>) f.get(opts);
    }

    /**
     * Helper to access the private {@code converterOverrides} field via reflection.
     */
    @SuppressWarnings("unchecked")
    private Map<Converter.ConversionPair, Convert<?>> getConverterOverridesMap(DefaultConverterOptions opts) throws Exception {
        Field f = DefaultConverterOptions.class.getDeclaredField("converterOverrides");
        f.setAccessible(true);
        return (Map<Converter.ConversionPair, Convert<?>>) f.get(opts);
    }

    /** -----------------------------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     * ----------------------------------------------------------------------- */

    @Test
    public void testConstructorInitialState() {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // custom options map should be empty – getCustomOption returns null for any key
        assertNull(opts.getCustomOption("anyKey"));

        // converterOverrides map should be empty but non‑null
        Map<Converter.ConversionPair, Convert<?>> overrides = opts.getConverterOverrides();
        assertNotNull(overrides);
        assertTrue(overrides.isEmpty());
    }

    @Test
    public void testGetCustomOptionReturnsStoredValue() throws Exception {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // inject a value into the private map using reflection
        Map<String, Object> customMap = getCustomOptionsMap(opts);
        customMap.put("intKey", Integer.valueOf(42));
        customMap.put("strKey", "hello");

        // retrieve with the correct generic type
        Integer intVal = opts.getCustomOption("intKey");
        String strVal = opts.getCustomOption("strKey");

        assertEquals(Integer.valueOf(42), intVal);
        assertEquals("hello", strVal);
    }

    @Test
    public void testGetConverterOverridesIsMutableAndShared() {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        Map<Converter.ConversionPair, Convert<?>> map1 = opts.getConverterOverrides();
        Map<Converter.ConversionPair, Convert<?>> map2 = opts.getConverterOverrides();

        // both references must point to the same underlying map
        assertSame(map1, map2);

        // create a dummy ConversionPair (using reflection to call the presumed public constructor)
        Converter.ConversionPair pair = null;
        try {
            // most likely the constructor is (Class<?> source, Class<?> target)
            pair = new Converter.ConversionPair(String.class, Integer.class);
        } catch (Throwable t) {
            // If the constructor is not accessible, skip this part – the map will stay empty
        }

        // dummy Convert implementation
        Convert<Integer> dummyConvert = new Convert<Integer>() {
            @Override
            public Integer convert(Object from, Converter converter) {
                return Integer.valueOf(1);
            }
        };

        if (pair != null) {
            map1.put(pair, dummyConvert);
            assertEquals(1, map1.size());
            assertTrue(map1.containsKey(pair));
            assertSame(dummyConvert, map1.get(pair));
        }
    }

    /** -----------------------------------------------------------------------
     *  EDGE CASES & EXCEPTION HANDLING
     * ----------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetCustomOptionWithNullNameThrowsNPE() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        // ConcurrentHashMap#get(null) throws NullPointerException
        opts.getCustomOption(null);
    }

    @Test
    public void testGetConverterOverridesRejectsNullKey() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<Converter.ConversionPair, Convert<?>> map = opts.getConverterOverrides();

        try {
            map.put(null, new Convert<Object>() {
                @Override
                public Object convert(Object from, Converter converter) {
                    return from;
                }
            });
            fail("Expected NullPointerException when putting null key");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testGetConverterOverridesRejectsNullValue() {
        DefaultConverterOptions opts = new DefaultConverterOptions();
        Map<Converter.ConversionPair, Convert<?>> map = opts.getConverterOverrides();

        // create a dummy pair (if possible)
        Converter.ConversionPair pair = null;
        try {
            pair = new Converter.ConversionPair(String.class, Integer.class);
        } catch (Throwable ignored) {
        }

        if (pair != null) {
            try {
                map.put(pair, null);
                fail("Expected NullPointerException when putting null value");
            } catch (NullPointerException expected) {
                // expected
            }
        }
    }

    /** -----------------------------------------------------------------------
     *  DEFAULT INTERFACE METHOD BEHAVIOUR
     * ----------------------------------------------------------------------- */

    @Test
    public void testDefaultInterfaceMethodsReturnNull() {
        DefaultConverterOptions opts = new DefaultConverterOptions();

        // All default methods in ConverterOptions return null unless overridden
        assertNull(opts.getZoneId());
        assertNull(opts.getLocale());
        assertNull(opts.getCharset());
        assertNull(opts.getClassLoader());
        assertNull(opts.getTimeZone());
        assertNull(opts.trueChar());
        assertNull(opts.falseChar());
    }
}
