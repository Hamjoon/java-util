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
        // The Converter class requires a ConverterOptions instance.
        // Using a default‑constructed ConverterOptions gives the standard behaviour.
//         converter = new Converter(new ConverterOptions());
        // reuse the same instance for the test data providers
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
        // Create a mock Converter that returns null for any conversion request
        Converter stub = mock(Converter.class);
        when(stub.convert(any(), eq(CharBuffer.class))).thenReturn(null);
        // Date is not directly handled by toCharBuffer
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
        // Mock that throws IllegalArgumentException for any conversion attempt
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
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals("hello world", result.toString(), "CharBuffer content should match the map value");
    }

    @Test
    void toCharBuffer_FromMapWithValueKey() {
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.VALUE, "test123");
        CharBuffer result = MapConversions.toCharBuffer(source, converter);
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals("test123", result.toString(), "CharBuffer content should match the map value");
    }

    @Test
    void toCharBuffer_FromCharBufferIsReturnedUnchanged() {
        CharBuffer original = CharBuffer.wrap("already a CharBuffer");
        CharBuffer result = MapConversions.toCharBuffer(original, converter);
        assertNotNull(result, "Resulting CharBuffer should not be null");
        // The conversion should effectively be a no‑op; the content must be identical
        assertEquals(original.toString(), result.toString(), "When the source is already a CharBuffer, the returned buffer should contain the same data");
    }

    @Test
    void toCharBuffer_NullSourceReturnsNull() {
        CharBuffer result = MapConversions.toCharBuffer(null, converter);
        assertNull(result, "Converting a null source should yield a null CharBuffer");
    }

    @ParameterizedTest(name = "[{index}] Direct CharBuffer input")
    @MethodSource("provideDirectCharBuffer")
    void toCharBuffer_DirectCharBuffer(Object from, Converter converter, CharBuffer expected) {
        CharBuffer result = MapConversions.toCharBuffer(from, converter);
        assertSame(expected, result, "When the source is already a CharBuffer, the same instance must be returned");
    }

    @ParameterizedTest(name = "[{index}] String input")
    @MethodSource("provideStringInput")
    void toCharBuffer_StringInput(Object from, Converter converter, CharBuffer expected) {
        CharBuffer result = MapConversions.toCharBuffer(from, converter);
        assertNotNull(result);
        assertEquals(expected.toString(), result.toString());
    }

    @ParameterizedTest(name = "[{index}] char[] input")
    @MethodSource("provideCharArrayInput")
    void toCharBuffer_CharArrayInput(Object from, Converter converter, CharBuffer expected) {
        CharBuffer result = MapConversions.toCharBuffer(from, converter);
        assertNotNull(result);
        assertEquals(expected.toString(), result.toString());
    }

    @ParameterizedTest(name = "[{index}] StringBuilder input")
    @MethodSource("provideStringBuilderInput")
    void toCharBuffer_StringBuilderInput(Object from, Converter converter, CharBuffer expected) {
        CharBuffer result = MapConversions.toCharBuffer(from, converter);
        assertNotNull(result);
        assertEquals(expected.toString(), result.toString());
    }

    @ParameterizedTest(name = "[{index}] StringBuffer input")
    @MethodSource("provideStringBufferInput")
    void toCharBuffer_StringBufferInput(Object from, Converter converter, CharBuffer expected) {
        CharBuffer result = MapConversions.toCharBuffer(from, converter);
        assertNotNull(result);
        assertEquals(expected.toString(), result.toString());
    }

    @ParameterizedTest(name = "[{index}] Map with key \"value\"")
    @MethodSource("provideMapValueKey")
    void toCharBuffer_MapValueKey(Object from, Converter converter, CharBuffer expected) {
        CharBuffer result = MapConversions.toCharBuffer(from, converter);
        assertNotNull(result);
        assertEquals(expected.toString(), result.toString());
    }

    @ParameterizedTest(name = "[{index}] Map with key \"_v\"")
    @MethodSource("provideMapUnderscoreVKey")
    void toCharBuffer_MapUnderscoreVKey(Object from, Converter converter, CharBuffer expected) {
        CharBuffer result = MapConversions.toCharBuffer(from, converter);
        assertNotNull(result);
        assertEquals(expected.toString(), result.toString());
    }

    @ParameterizedTest(name = "[{index}] Map with existing CharBuffer")
    @MethodSource("provideMapValueKeyWithCharBuffer")
    void toCharBuffer_MapValueKeyWithCharBuffer(Object from, Converter converter, CharBuffer expected) {
        CharBuffer result = MapConversions.toCharBuffer(from, converter);
        assertSame(expected, result, "Existing CharBuffer inside the map must be returned unchanged");
    }

    @ParameterizedTest(name = "[{index}] Null source")
    @MethodSource("provideNullSource")
    void toCharBuffer_NullSource(Object from, Converter converter, CharBuffer expected) {
        CharBuffer result = MapConversions.toCharBuffer(from, converter);
        assertNull(result, "Converting a null source should yield null");
    }

    @ParameterizedTest(name = "[{index}] Fallback via Converter")
    @MethodSource("provideFallbackViaConverter")
    void toCharBuffer_FallbackViaConverter(Object from, Converter converter, CharBuffer expected) {
        CharBuffer result = MapConversions.toCharBuffer(from, converter);
        assertNotNull(result);
        assertEquals(expected.toString(), result.toString(), "Fallback conversion should use the object's toString() value");
    }

    @ParameterizedTest(name = "[{index}] Null converter")
    @MethodSource("provideNullConverter")
    void toCharBuffer_NullConverter(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toCharBuffer(from, converter), "Passing a null Converter must raise NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] Unsupported source without fallback")
    @MethodSource("provideUnsupportedWithoutFallback")
    void toCharBuffer_UnsupportedWithoutFallback(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toCharBuffer(from, converter), "When the source type is unsupported and the Converter cannot produce a value, an IllegalArgumentException is expected");
    }

    @ParameterizedTest(name = "[{index}] Array of non‑char type")
    @MethodSource("provideArrayOfNonChar")
    void toCharBuffer_ArrayOfNonChar(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toCharBuffer(from, converter), "An int[] is not convertible to CharBuffer and should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] Map with failing converter")
    @MethodSource("provideMapWithFailingConverter")
    void toCharBuffer_MapWithFailingConverter(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toCharBuffer(from, converter), "A Converter that throws IllegalArgumentException must have that exception propagated");
    }
}