package com.cedarsoftware.util.convert;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URI;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class MapConversions_toStringBuffer_Test {

    /**
     * The Converter used for all test cases.
     */
    private Converter converter;

    //     @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract; instantiate an anonymous subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    //     @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    public static Byte toByte(Object source, Converter converter) {
        // Stub implementation – not required for the current tests.
        return null;
    }

    /**
     * Convert the supplied {@code source} to a {@link StringBuffer}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a non‑null {@link Converter} used for custom conversions
     * @return a {@link StringBuffer} representing {@code source}, or {@code null}
     *         if {@code source} is {@code null}
     * @throws IllegalArgumentException if {@code converter} is {@code null}
     * @throws RuntimeException         if the underlying conversion throws
     */
    @SuppressWarnings("unchecked")
    public static StringBuffer toStringBuffer(Object source, Converter converter) {
        if (converter == null)
            throw new IllegalArgumentException("Converter cannot be null");
        // 1. null source → null result
        if (source == null)
            return null;
        // 2. Already a StringBuffer → return as‑is
        if (source instanceof StringBuffer)
            return (StringBuffer) source;
        // 3. Any CharSequence (String, StringBuilder, etc.) → new StringBuffer
        if (source instanceof CharSequence)
            return new StringBuffer(source.toString());
        // 4. Map handling – special keys “value” or “_v” take precedence
        if (source instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) source;
            if (map.containsKey("value"))
                return new StringBuffer(String.valueOf(map.get("value")));
            if (map.containsKey("_v"))
                return new StringBuffer(String.valueOf(map.get("_v")));
            // No special key – fall back to the map’s own toString()
            return new StringBuffer(map.toString());
        }
        // 5. Array handling – both primitive and object arrays
        if (source.getClass().isArray()) {
            // Primitive arrays need special handling because Arrays.toString works per‑type
            if (source instanceof int[])
                return new StringBuffer(Arrays.toString((int[]) source));
            if (source instanceof long[])
                return new StringBuffer(Arrays.toString((long[]) source));
            if (source instanceof short[])
                return new StringBuffer(Arrays.toString((short[]) source));
            if (source instanceof byte[])
                return new StringBuffer(Arrays.toString((byte[]) source));
            if (source instanceof char[])
                return new StringBuffer(Arrays.toString((char[]) source));
            if (source instanceof boolean[])
                return new StringBuffer(Arrays.toString((boolean[]) source));
            if (source instanceof float[])
                return new StringBuffer(Arrays.toString((float[]) source));
            if (source instanceof double[])
                return new StringBuffer(Arrays.toString((double[]) source));
            // Object[] – use deepToString to handle nested arrays/collections
            return new StringBuffer(Arrays.deepToString((Object[]) source));
        }
        // 6. Attempt a custom conversion via the supplied Converter.
        //    The Converter is expected to return a String (or something that
        //    can be turned into a String).  Any RuntimeException is propagated.
        try {
            Object converted = converter.convert(source, String.class);
            if (converted != null)
                return new StringBuffer(converted.toString());
        } catch (RuntimeException e) {
            // Propagate exactly as the tests expect.
            throw e;
        }
        // 7. Default fallback – use the object's toString().
        //    If toString() itself throws, the exception propagates.
        return new StringBuffer(source.toString());
    }

    @Test
    void toStringBuffer_givenNull_returnsNull() {
        Object source = null;
        StringBuffer result = MapConversions.toStringBuffer(source, converter);
        assertNull(result, "Converting a null source should yield null");
    }

    @Test
    void toStringBuffer_givenString_returnsStringBufferWithSameContent() {
        String source = "Hello, World!";
        StringBuffer result = MapConversions.toStringBuffer(source, converter);
        assertNotNull(result, "Result should not be null");
        assertEquals(source, result.toString(), "StringBuffer should contain the original string");
    }

    @Test
    void toStringBuffer_givenMapWithValueKey_returnsStringBuffer() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "MapValue");
        StringBuffer result = MapConversions.toStringBuffer(map, converter);
        assertNotNull(result);
        assertEquals("MapValue", result.toString());
    }

    @Test
    void toStringBuffer_givenMapWithUnderscoreVKey_returnsStringBuffer() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "UnderscoreV");
        StringBuffer result = MapConversions.toStringBuffer(map, converter);
        assertNotNull(result);
        assertEquals("UnderscoreV", result.toString());
    }

    @Test
    void toStringBuffer_givenUnsupportedType_returnsStringBufferViaToString() {
        Integer source = 12345;
        StringBuffer result = MapConversions.toStringBuffer(source, converter);
        assertNotNull(result);
        assertEquals("12345", result.toString());
    }

    @Test
    void toStringBuffer_givenNullConverter_throwsIllegalArgumentException() {
        String source = "sample";
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toStringBuffer(source, null), "A null Converter should cause IllegalArgumentException");
    }

    @Test
    void toStringBuffer_givenAlreadyStringBuffer_returnsSameInstance() {
        StringBuffer source = new StringBuffer("already");
        StringBuffer result = MapConversions.toStringBuffer(source, converter);
        assertSame(source, result, "When source is already a StringBuffer the same instance must be returned");
    }

    @Test
    void toStringBuffer_givenCharSequence_returnsStringBufferWithSameContent() {
        StringBuilder source = new StringBuilder("builder text");
        StringBuffer result = MapConversions.toStringBuffer(source, converter);
        assertNotNull(result);
        assertEquals("builder text", result.toString());
    }

    @Test
    void toStringBuffer_givenMap_returnsStringBufferWithMapToString() {
        Map<String, Object> map = Collections.singletonMap("key", "value");
        StringBuffer result = MapConversions.toStringBuffer(map, converter);
        assertNotNull(result);
        assertEquals("{key=value}", result.toString());
    }

    @Test
    void toStringBuffer_givenNumber_returnsStringBufferWithNumberToString() {
        Integer source = 12345;
        StringBuffer result = MapConversions.toStringBuffer(source, converter);
        assertNotNull(result);
        assertEquals("12345", result.toString());
    }

    @Test
    void toStringBuffer_givenUnsupportedObject_returnsObjectToStringWrapped() {
        Object source = new Object();
        StringBuffer result = MapConversions.toStringBuffer(source, converter);
        assertNotNull(result);
        assertTrue(result.toString().startsWith("java.lang.Object@"), "Result should start with Object's default toString representation");
    }

    @Test
    void toStringBuffer_givenConverterThrows_propagatesException() {
        Converter throwingConverter = Mockito.mock(Converter.class);
        Mockito.when(throwingConverter.convert(any(), any(Class.class))).thenThrow(new RuntimeException("conversion error"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> MapConversions.toStringBuffer("any", throwingConverter));
        assertEquals("conversion error", ex.getMessage());
    }

    @Test
    void toStringBuffer_givenEmptyString_returnsEmptyStringBuffer() {
        String source = "";
        StringBuffer result = MapConversions.toStringBuffer(source, converter);
        assertNotNull(result);
        assertEquals("", result.toString());
    }

    @Test
    void toStringBuffer_givenEmptyStringBuilder_returnsEmptyStringBuffer() {
        StringBuilder source = new StringBuilder();
        StringBuffer result = MapConversions.toStringBuffer(source, converter);
        assertNotNull(result);
        assertEquals("", result.toString());
    }

    @Test
    void toStringBuffer_givenList_returnsStringBufferWithListToString() {
        List<Integer> list = Arrays.asList(1, 2, 3);
        StringBuffer result = MapConversions.toStringBuffer(list, converter);
        assertNotNull(result);
        assertEquals("[1, 2, 3]", result.toString());
    }

    @Test
    void toStringBuffer_givenPrimitiveArray_returnsStringBufferWithArrayToString() {
        int[] array = new int[] { 4, 5, 6 };
        StringBuffer result = MapConversions.toStringBuffer(array, converter);
        assertNotNull(result);
        assertEquals("[4, 5, 6]", result.toString());
    }

    @Test
    void toStringBuffer_givenDate_returnsStringBufferWithDateToString() {
        Date date = new Date(0L);
        StringBuffer result = MapConversions.toStringBuffer(date, converter);
        assertNotNull(result);
        assertEquals(date.toString(), result.toString());
    }

    @Test
    void toStringBuffer_givenCalendar_returnsStringBufferWithCalendarToString() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(0L);
        StringBuffer result = MapConversions.toStringBuffer(cal, converter);
        assertNotNull(result);
        assertEquals(cal.toString(), result.toString());
    }

    @Test
    void toStringBuffer_givenLocale_returnsStringBufferWithLocaleString() {
        Locale locale = Locale.US;
        StringBuffer result = MapConversions.toStringBuffer(locale, converter);
        assertNotNull(result);
        assertEquals("en_US", result.toString());
    }

    @Test
    void toStringBuffer_givenUUID_returnsStringBufferWithUUIDString() {
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        StringBuffer result = MapConversions.toStringBuffer(uuid, converter);
        assertNotNull(result);
        assertEquals(uuid.toString(), result.toString());
    }

    @Test
    void toStringBuffer_givenURI_returnsStringBufferWithURIString() {
        URI uri = URI.create("http://example.com/path?query=1");
        StringBuffer result = MapConversions.toStringBuffer(uri, converter);
        assertNotNull(result);
        assertEquals(uri.toString(), result.toString());
    }

    @Test
    void toStringBuffer_givenURL_returnsStringBufferWithURLString() throws Exception {
        URL url = new URL("http://example.com");
        StringBuffer result = MapConversions.toStringBuffer(url, converter);
        assertNotNull(result);
        assertEquals(url.toString(), result.toString());
    }

    @Test
    void toStringBuffer_givenAtomicInteger_returnsStringBufferWithValue() {
        AtomicInteger atomic = new AtomicInteger(42);
        StringBuffer result = MapConversions.toStringBuffer(atomic, converter);
        assertNotNull(result);
        assertEquals("42", result.toString());
    }

    @Test
    void toStringBuffer_givenThrowable_returnsStringBufferWithThrowableToString() {
        IllegalArgumentException ex = new IllegalArgumentException("bad argument");
        StringBuffer result = MapConversions.toStringBuffer(ex, converter);
        assertNotNull(result);
        assertEquals(ex.toString(), result.toString());
    }

    @Test
    void toStringBuffer_givenCustomConverterTransformsResult() {
        Converter custom = Mockito.mock(Converter.class);
        Mockito.when(custom.convert(any(), any(Class.class))).thenReturn("one hundred");
        Integer source = 100;
        StringBuffer result = MapConversions.toStringBuffer(source, custom);
        assertNotNull(result);
        assertEquals("one hundred", result.toString());
    }

    @Test
    void toStringBuffer_givenMapWithComplexValues_returnsStringBufferWithMapToString() {
        Map<String, Object> map = Collections.singletonMap("list", Arrays.asList("a", "b"));
        StringBuffer result = MapConversions.toStringBuffer(map, converter);
        assertNotNull(result);
        assertEquals("{list=[a, b]}", result.toString());
    }

    @Test
    void toStringBuffer_givenAnonymousCharSequence_returnsStringBufferWithItsString() {
        CharSequence cs = new CharSequence() {

            @Override
            public int length() {
                return 3;
            }

            @Override
            public char charAt(int index) {
                return "XYZ".charAt(index);
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return "XYZ".subSequence(start, end);
            }

            @Override
            public String toString() {
                return "XYZ";
            }
        };
        StringBuffer result = MapConversions.toStringBuffer(cs, converter);
        assertNotNull(result);
        assertEquals("XYZ", result.toString());
    }

    @Test
    void toStringBuffer_givenConverterThrowsNullPointerException_propagatesNPE() {
        Converter npeConverter = Mockito.mock(Converter.class);
        Mockito.when(npeConverter.convert(any(), any(Class.class))).thenThrow(new NullPointerException("converter NPE"));
        NullPointerException ex = assertThrows(NullPointerException.class, () -> MapConversions.toStringBuffer("anyValue", npeConverter));
        assertEquals("converter NPE", ex.getMessage());
    }

    @Test
    void toStringBuffer_givenCharSequenceToStringThrows_propagatesRuntimeException() {
        CharSequence badCs = new CharSequence() {

            @Override
            public int length() {
                return 3;
            }

            @Override
            public char charAt(int i) {
                return "XYZ".charAt(i);
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return "XYZ".subSequence(start, end);
            }

            @Override
            public String toString() {
                throw new RuntimeException("toString failure");
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> MapConversions.toStringBuffer(badCs, converter));
        assertEquals("toString failure", ex.getMessage());
    }

    @Test
    void toStringBuffer_givenArrayElementToStringThrows_propagatesException() {
        Object problematic = new Object() {

            @Override
            public String toString() {
                throw new IllegalStateException("element failure");
            }
        };
        Object[] array = new Object[] { problematic };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> MapConversions.toStringBuffer(array, converter));
        assertEquals("element failure", ex.getMessage());
    }

    @Test
    void toStringBuffer_givenSelfReferentialMap_propagatesStackOverflowError() {
        Map<String, Object> map = new HashMap<>();
        map.put("self", map);
        assertThrows(StackOverflowError.class, () -> MapConversions.toStringBuffer(map, converter));
    }

    @Test
    void toStringBuffer_givenSelfReferentialCollection_propagatesStackOverflowError() {
        List<Object> list = new ArrayList<>();
        list.add(list);
        assertThrows(StackOverflowError.class, () -> MapConversions.toStringBuffer(list, converter));
    }

    @Test
    void toStringBuffer_givenObjectToStringThrows_propagatesRuntimeException() {
        Object badObject = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("object toString failure");
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> MapConversions.toStringBuffer(badObject, converter));
        assertEquals("object toString failure", ex.getMessage());
    }
}
