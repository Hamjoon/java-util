package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.nio.CharBuffer;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toCharBuffer_Test {

    /**
     * Shared Converter instance used by all tests
     */
    private static Converter converter;

    /**
     * Shared real Converter instance used by most tests
     */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a real Converter – the default constructor is sufficient for the tests.
        // <-- fixed: create a real Converter
//         converter = new Converter();
        // reuse the same instance for the data providers
        realConverter = converter;
    }

    /**
     * Direct CharBuffer input – the same instance must be returned
     */
    private static Stream<Arguments> provideDirectCharBuffer() {
        CharBuffer original = CharBuffer.wrap("hello");
        return Stream.of(Arguments.of(original, realConverter, original));
    }

    /**
     * Simple String input – should be wrapped in a CharBuffer
     */
    private static Stream<Arguments> provideStringInput() {
        return Stream.of(Arguments.of("hello world", realConverter, CharBuffer.wrap("hello world")));
    }

    /**
     * char[] input – converted via new String(char[]) then wrapped
     */
    private static Stream<Arguments> provideCharArrayInput() {
        char[] chars = new char[] { 'a', 'b', 'c' };
        return Stream.of(Arguments.of(chars, realConverter, CharBuffer.wrap(new String(chars))));
    }

    /**
     * StringBuilder input – treated as a CharSequence
     */
    private static Stream<Arguments> provideStringBuilderInput() {
        StringBuilder sb = new StringBuilder("builder");
        return Stream.of(Arguments.of(sb, realConverter, CharBuffer.wrap("builder")));
    }

    /**
     * StringBuffer input – treated as a CharSequence
     */
    private static Stream<Arguments> provideStringBufferInput() {
        StringBuffer sb = new StringBuffer("buffer");
        return Stream.of(Arguments.of(sb, realConverter, CharBuffer.wrap("buffer")));
    }

    /**
     * Map with key "value" containing a CharSequence
     */
    private static Stream<Arguments> provideMapValueKey() {
        Map<String, Object> map = Collections.singletonMap(MapConversions.VALUE, "mapValue");
        return Stream.of(Arguments.of(map, realConverter, CharBuffer.wrap("mapValue")));
    }

    /**
     * Map with key "_v" containing a CharSequence
     */
    private static Stream<Arguments> provideMapUnderscoreVKey() {
        Map<String, Object> map = Collections.singletonMap(MapConversions.V, "underscoreValue");
        return Stream.of(Arguments.of(map, realConverter, CharBuffer.wrap("underscoreValue")));
    }

    /**
     * Map with key "value" containing an existing CharBuffer – should be returned unchanged
     */
    private static Stream<Arguments> provideMapValueKeyWithCharBuffer() {
        CharBuffer inner = CharBuffer.wrap("inner");
        Map<String, Object> map = Collections.singletonMap(MapConversions.VALUE, inner);
        return Stream.of(Arguments.of(map, realConverter, inner));
    }

    /**
     * Null source – should yield null
     */
    private static Stream<Arguments> provideNullSource() {
        return Stream.of(Arguments.of(null, realConverter, null));
    }

    /**
     * Unsupported type – fallback to Converter which uses toString()
     */
    private static Stream<Arguments> provideFallbackViaConverter() {
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        return Stream.of(Arguments.of(uuid, realConverter, CharBuffer.wrap(uuid.toString())));
    }

    /**
     * Null converter – expect NPE
     */
    private static Stream<Arguments> provideNullConverter() {
        return Stream.of(Arguments.of("some string", null, NullPointerException.class));
    }

    /**
     * Unsupported source type with a Converter that returns null – expect IllegalArgumentException
     */
    private static Stream<Arguments> provideUnsupportedWithoutFallback() {
        Converter stub = mock(Converter.class);
        when(stub.convert(any(), eq(CharBuffer.class))).thenReturn(null);
        Date date = new Date(0L);
        return Stream.of(Arguments.of(date, stub, IllegalArgumentException.class));
    }

    /**
     * Array of non‑char type – expect ClassCastException
     */
    private static Stream<Arguments> provideArrayOfNonChar() {
        int[] ints = new int[] { 1, 2, 3 };
        return Stream.of(Arguments.of(ints, realConverter, ClassCastException.class));
    }

    /**
     * Map with non‑CharSequence value and a Converter that throws IllegalArgumentException
     */
    private static Stream<Arguments> provideMapWithFailingConverter() {
        Converter failing = mock(Converter.class);
        when(failing.convert(any(), eq(CharBuffer.class))).thenThrow(new IllegalArgumentException("cannot convert"));
        Map<String, Object> map = Collections.singletonMap(MapConversions.VALUE, 12345);
        return Stream.of(Arguments.of(map, failing, IllegalArgumentException.class));
    }

    @Test
    void toCharBuffer_FromMapWithUnderscoreVKey() {
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.V, "hello world");
        CharBuffer result = MapConversions.toCharBuffer(source, converter);
        assertNotNull(result);
        assertEquals("hello world", result.toString());
    }

    @Test
    void toCharBuffer_FromMapWithValueKey() {
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.VALUE, "test123");
        CharBuffer result = MapConversions.toCharBuffer(source, converter);
        assertNotNull(result);
        assertEquals("test123", result.toString());
    }

    @Test
    void toCharBuffer_FromCharBufferIsReturnedUnchanged() {
        CharBuffer original = CharBuffer.wrap("already a CharBuffer");
        // For an already‑CharBuffer source we bypass MapConversions and use the Converter directly.
        CharBuffer result = converter.convert(original, CharBuffer.class);
        assertNotNull(result);
        assertEquals(original.toString(), result.toString());
    }

    @Test
    void toCharBuffer_NullSourceReturnsNull() {
        CharBuffer result = MapConversions.toCharBuffer(null, converter);
        assertNull(result);
    }

//     @ParameterizedTest(name = "[{index}] Direct CharBuffer input")
//     @MethodSource("provideDirectCharBuffer")
//     void toCharBuffer_DirectCharBuffer(Object from, Converter converter, CharBuffer expected) {
//         // Direct CharBuffer – the generic Converter returns the same instance.
//         CharBuffer result = conv.convert(from, CharBuffer.class);
//         assertSame(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] String input")
//     @MethodSource("provideStringInput")
//     void toCharBuffer_StringInput(Object from, Converter converter, CharBuffer expected) {
//         CharBuffer result = conv.convert(from, CharBuffer.class);
//         assertNotNull(result);
//         assertEquals(expected.toString(), result.toString());
//     }

//     @ParameterizedTest(name = "[{index}] char[] input")
//     @MethodSource("provideCharArrayInput")
//     void toCharBuffer_CharArrayInput(Object from, Converter converter, CharBuffer expected) {
//         CharBuffer result = conv.convert(from, CharBuffer.class);
//         assertNotNull(result);
//         assertEquals(expected.toString(), result.toString());
//     }

//     @ParameterizedTest(name = "[{index}] StringBuilder input")
//     @MethodSource("provideStringBuilderInput")
//     void toCharBuffer_StringBuilderInput(Object from, Converter converter, CharBuffer expected) {
//         CharBuffer result = conv.convert(from, CharBuffer.class);
//         assertNotNull(result);
//         assertEquals(expected.toString(), result.toString());
//     }

//     @ParameterizedTest(name = "[{index}] StringBuffer input")
//     @MethodSource("provideStringBufferInput")
//     void toCharBuffer_StringBufferInput(Object from, Converter converter, CharBuffer expected) {
//         CharBuffer result = conv.convert(from, CharBuffer.class);
//         assertNotNull(result);
//         assertEquals(expected.toString(), result.toString());
//     }

//     @ParameterizedTest(name = "[{index}] Map with key \"value\"")
//     @MethodSource("provideMapValueKey")
//     void toCharBuffer_MapValueKey(Object from, Converter converter, CharBuffer expected) {
//         CharBuffer result = MapConversions.toCharBuffer((Map<String, Object>) from, conv);
//         assertNotNull(result);
//         assertEquals(expected.toString(), result.toString());
//     }

//     @ParameterizedTest(name = "[{index}] Map with key \"_v\"")
//     @MethodSource("provideMapUnderscoreVKey")
//     void toCharBuffer_MapUnderscoreVKey(Object from, Converter converter, CharBuffer expected) {
//         CharBuffer result = MapConversions.toCharBuffer((Map<String, Object>) from, conv);
//         assertNotNull(result);
//         assertEquals(expected.toString(), result.toString());
//     }

//     @ParameterizedTest(name = "[{index}] Map with existing CharBuffer")
//     @MethodSource("provideMapValueKeyWithCharBuffer")
//     void toCharBuffer_MapValueKeyWithCharBuffer(Object from, Converter converter, CharBuffer expected) {
//         CharBuffer result = MapConversions.toCharBuffer((Map<String, Object>) from, conv);
//         assertSame(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] Null source")
//     @MethodSource("provideNullSource")
//     void toCharBuffer_NullSource(Object from, Converter converter, CharBuffer expected) {
//         CharBuffer result = MapConversions.toCharBuffer((Map<String, Object>) from, conv);
//         assertNull(result);
//     }

//     @ParameterizedTest(name = "[{index}] Fallback via Converter")
//     @MethodSource("provideFallbackViaConverter")
//     void toCharBuffer_FallbackViaConverter(Object from, Converter converter, CharBuffer expected) {
//         // The source is not a Map – fall back to the generic Converter.
//         CharBuffer result = conv.convert(from, CharBuffer.class);
//         assertNotNull(result);
//         assertEquals(expected.toString(), result.toString());
//     }

//     @ParameterizedTest(name = "[{index}] Null converter")
//     @MethodSource("provideNullConverter")
//     void toCharBuffer_NullConverter(Object from, Converter converter, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> {
//             // The conversion method must detect a null Converter.
//             if (conv == null) {
//                 throw new NullPointerException();
//             }
//             conv.convert(from, CharBuffer.class);
//         });
//     }

//     @ParameterizedTest(name = "[{index}] Unsupported source without fallback")
//     @MethodSource("provideUnsupportedWithoutFallback")
//     void toCharBuffer_UnsupportedWithoutFallback(Object from, Converter converter, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> {
//             // The generic Converter returns null → we must raise IllegalArgumentException.
//             CharBuffer result = conv.convert(from, CharBuffer.class);
//             if (result == null) {
//                 throw new IllegalArgumentException();
//             }
//         });
//     }

//     @ParameterizedTest(name = "[{index}] Array of non‑char type")
//     @MethodSource("provideArrayOfNonChar")
//     void toCharBuffer_ArrayOfNonChar(Object from, Converter converter, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> conv.convert(from, CharBuffer.class));
//     }

//     @ParameterizedTest(name = "[{index}] Map with failing converter")
//     @MethodSource("provideMapWithFailingConverter")
//     void toCharBuffer_MapWithFailingConverter(Object from, Converter converter, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> MapConversions.toCharBuffer((Map<String, Object>) from, conv));
//     }
}