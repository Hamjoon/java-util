package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.time.Instant;
import java.time.ZoneId;
import java.util.*;

import static org.junit.Assert.*;

public class ConverterTest {

    /** Simple {@link ConverterOptions} implementation that supplies no overrides. */
    private static class SimpleOptions implements ConverterOptions {
        @Override public Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> getConverterOverrides() {
            return Collections.emptyMap();
        }
    }

    /** Helper to create a Converter instance with default (empty) options. */
    private static Converter newConverter() {
        return new Converter(new SimpleOptions());
    }

    /** -----------------------------------------------------------------------
     *  1. List of public methods (signatures) in {@link Converter}
     *  -----------------------------------------------------------------------
     *
     *  public Converter(ConverterOptions options)
     *  public ConverterOptions getOptions()
     *  public <T> T convert(Object from, Class<T> toType)
     *  public boolean isDirectConversionSupportedFor(Class<?> source, Class<?> target)
     *  public boolean isConversionSupportedFor(Class<?> source, Class<?> target)
     *  public Map<Class<?>, Set<Class<?>>> allSupportedConversions()
     *  public Map<String, Set<String>> getSupportedConversions()
     *  public Convert<?> addConversion(Class<?> source, Class<?> target, Convert<?> conversionFunction)
     *
     *  -----------------------------------------------------------------------
     */

    /** -----------------------------------------------------------------------
     *  2. Basic functionality tests for each public method
     *  -----------------------------------------------------------------------
     */

    @Test
    public void testGetOptionsReturnsSuppliedOptions() {
        SimpleOptions opts = new SimpleOptions();
        Converter conv = new Converter(opts);
        assertSame("getOptions should return the same instance supplied to the constructor",
                opts, conv.getOptions());
    }

    @Test
    public void testConvertStringToInteger() {
        Converter conv = newConverter();
        Integer result = conv.convert("12345", Integer.class);
        assertEquals(Integer.valueOf(12345), result);
    }

    @Test
    public void testConvertIntegerToString() {
        Converter conv = newConverter();
        String result = conv.convert(6789, String.class);
        assertEquals("6789", result);
    }

    @Test
    public void testConvertNullToObjectTargetReturnsNull() {
        Converter conv = newConverter();
        String result = conv.convert(null, String.class);
        assertNull(result);
    }

    @Test
    public void testConvertNullToPrimitiveTargetReturnsZero() {
        Converter conv = newConverter();
        int result = conv.convert(null, int.class);
        assertEquals(0, result);
    }

    @Test
    public void testConvertNullToBooleanPrimitiveReturnsFalse() {
        Converter conv = newConverter();
        boolean result = conv.convert(null, boolean.class);
        assertFalse(result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertWithNullTargetTypeThrowsException() {
        Converter conv = newConverter();
        conv.convert("anything", null);
    }

    @Test
    public void testIsDirectConversionSupportedForPositive() {
        Converter conv = newConverter();
        assertTrue(conv.isDirectConversionSupportedFor(String.class, Integer.class));
        assertTrue(conv.isDirectConversionSupportedFor(Integer.class, String.class));
    }

    @Test
    public void testIsDirectConversionSupportedForNegative() {
        Converter conv = newConverter();
        assertFalse(conv.isDirectConversionSupportedFor(String.class, Thread.class));
    }

    @Test
    public void testIsConversionSupportedForPositiveViaInheritance() {
        // String -> CharSequence is not a direct conversion but inheritance should make it supported
        Converter conv = newConverter();
        assertTrue(conv.isConversionSupportedFor(String.class, CharSequence.class));
    }

    @Test
    public void testIsConversionSupportedForNegative() {
        Converter conv = newConverter();
        assertFalse(conv.isConversionSupportedFor(String.class, Thread.class));
    }

    @Test
    public void testAllSupportedConversionsContainsKnownPair() {
        Converter conv = newConverter();
        Map<Class<?>, Set<Class<?>>> map = conv.allSupportedConversions();
        assertTrue(map.containsKey(String.class));
        assertTrue(map.get(String.class).contains(Integer.class));
    }

    @Test
    public void testGetSupportedConversionsContainsKnownNames() {
        Converter conv = newConverter();
        Map<String, Set<String>> map = conv.getSupportedConversions();
        assertTrue(map.containsKey("String"));
        assertTrue(map.get("String").contains("Integer"));
    }

    @Test
    public void testAddConversionOverridesExisting() {
        Converter conv = newConverter();
        // Original conversion: String -> Integer parses the number.
        Integer original = conv.convert("10", Integer.class);
        assertEquals(Integer.valueOf(10), original);

        // Override with custom conversion that always returns 99.
        Convert<Integer> custom = (from, c) -> 99;
        conv.addConversion(String.class, Integer.class, custom);

        Integer overridden = conv.convert("10", Integer.class);
        assertEquals(Integer.valueOf(99), overridden);
    }

    @Test
    public void testAddConversionMakesDirectConversionSupported() {
        Converter conv = newConverter();
        assertFalse(conv.isDirectConversionSupportedFor(String.class, URI.class));

        Convert<URI> custom = (from, c) -> URI.create("http://example.com");
        conv.addConversion(String.class, URI.class, custom);

        assertTrue(conv.isDirectConversionSupportedFor(String.class, URI.class));
        URI uri = conv.convert("ignored", URI.class);
        assertEquals("http://example.com", uri.toString());
    }

    @Test
    public void testAllSupportedConversionsReflectAddedConversion() {
        Converter conv = newConverter();
        Convert<BigDecimal> custom = (from, c) -> new BigDecimal("123.45");
        conv.addConversion(String.class, BigDecimal.class, custom);

        Map<Class<?>, Set<Class<?>>> map = conv.allSupportedConversions();
        assertTrue(map.get(String.class).contains(BigDecimal.class));
    }

    @Test
    public void testGetSupportedConversionsReflectAddedConversion() {
        Converter conv = newConverter();
        Convert<BigInteger> custom = (from, c) -> new BigInteger("999");
        conv.addConversion(String.class, BigInteger.class, custom);

        Map<String, Set<String>> map = conv.getSupportedConversions();
        assertTrue(map.get("String").contains("BigInteger"));
    }

    /** -----------------------------------------------------------------------
     *  3. Edge cases and exception handling scenarios
     *  -----------------------------------------------------------------------
     */

    @Test
    public void testConvertUnsupportedSourceThrowsException() {
        Converter conv = newConverter();
        try {
            conv.convert(new Object(), String.class);
            fail("Expected IllegalArgumentException for unsupported conversion");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unsupported conversion"));
            assertTrue(e.getMessage().contains("Object"));
        }
    }

    @Test
    public void testConvertUnsupportedTargetThrowsException() {
        Converter conv = newConverter();
        try {
            conv.convert("test", Thread.class);
            fail("Expected IllegalArgumentException for unsupported target type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unsupported conversion"));
            assertTrue(e.getMessage().contains("Thread"));
        }
    }

    @Test
    public void testConvertWithUserDefinedUnsupportedFunction() {
        Converter conv = newConverter();
        // Add a conversion that returns UNSUPPORTED (null) – the framework should treat it as unsupported.
        Convert<Object> unsupported = (from, c) -> null;
        conv.addConversion(String.class, URL.class, unsupported);

        try {
            conv.convert("http://example.com", URL.class);
            fail("Expected IllegalArgumentException because conversion function returns null (unsupported)");
        } catch (IllegalArgumentException e) {
            // Expected
        }
    }

    @Test
    public void testConvertMapWithValueKey() {
        Converter conv = newConverter();
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "555");
        Integer result = conv.convert(map, Integer.class);
        assertEquals(Integer.valueOf(555), result);
    }

    @Test
    public void testConvertFromByteArrayToString() {
        Converter conv = newConverter();
        byte[] data = "hello".getBytes();
        String result = conv.convert(data, String.class);
        assertEquals("hello", result);
    }

    @Test
    public void testConvertFromCharBufferToString() {
        Converter conv = newConverter();
        CharBuffer buf = CharBuffer.wrap("world");
        String result = conv.convert(buf, String.class);
        assertEquals("world", result);
    }

    @Test
    public void testConvertFromInstantToLong() {
        Converter conv = newConverter();
        Instant now = Instant.now();
        Long epochMilli = conv.convert(now, Long.class);
        assertEquals(Long.valueOf(now.toEpochMilli()), epochMilli);
    }

    @Test
    public void testConvertFromLongToInstant() {
        Converter conv = newConverter();
        long ts = System.currentTimeMillis();
        Instant instant = conv.convert(ts, Instant.class);
        assertEquals(Instant.ofEpochMilli(ts), instant);
    }

    @Test
    public void testConvertFromZoneIdToString() {
        Converter conv = newConverter();
        ZoneId zone = ZoneId.of("UTC");
        String result = conv.convert(zone, String.class);
        assertEquals("UTC", result);
    }

    @Test
    public void testConvertFromStringToURL() throws Exception {
        Converter conv = newConverter();
        String urlString = "http://www.example.com/";
        URL url = conv.convert(urlString, URL.class);
        assertEquals(new URL(urlString), url);
    }

    @Test
    public void testConvertFromURLToURI() throws Exception {
        Converter conv = newConverter();
        URL url = new URL("http://www.example.com/");
        URI uri = conv.convert(url, URI.class);
        assertEquals(url.toURI(), uri);
    }

    /** -----------------------------------------------------------------------
     *  4. Additional regression tests for internal behavior (inheritance lookup)
     *  -----------------------------------------------------------------------
     */

    @Test
    public void testInheritanceLookupFindsConversionFromNumberSuperclass() {
        // There is a conversion from Number (via Integer) to String. Verify that a subclass (Long) works via inheritance.
        Converter conv = newConverter();
        Long value = 42L;
        String result = conv.convert(value, String.class);
        assertEquals("42", result);
    }

    @Test
    public void testInheritanceLookupDoesNotFindNonexistentConversion() {
        Converter conv = newConverter();
        // No conversion from List to String directly or via inheritance
        List<Integer> list = Arrays.asList(1, 2, 3);
        try {
            conv.convert(list, String.class);
            fail("Expected IllegalArgumentException for unsupported List->String conversion");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /** -----------------------------------------------------------------------
     *  5. Verify that primitive wrapper handling works correctly
     *  -----------------------------------------------------------------------
     */

    @Test
    public void testPrimitiveWrapperPromotion() {
        Converter conv = newConverter();
        // Pass primitive int (autoboxed) to convert to double (primitive)
        double d = conv.convert(7, double.class);
        assertEquals(7.0, d, 0.00001);
    }

    @Test
    public void testPrimitiveToWrapperConversion() {
        Converter conv = newConverter();
        // Convert primitive boolean to Boolean (wrapper)
        Boolean b = conv.convert(true, Boolean.class);
        assertTrue(b);
    }

    /** -----------------------------------------------------------------------
     *  6. Verify that addConversion can replace an existing user conversion
     *  -----------------------------------------------------------------------
     */

    @Test
    public void testAddConversionReplacesPreviousUserConversion() {
        Converter conv = newConverter();
        Convert<Integer> first = (from, c) -> 1;
        Convert<Integer> second = (from, c) -> 2;
        conv.addConversion(String.class, Integer.class, first);
        assertEquals(Integer.valueOf(1), conv.convert("any", Integer.class));
        conv.addConversion(String.class, Integer.class, second);
        assertEquals(Integer.valueOf(2), conv.convert("any", Integer.class));
    }
}
