package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.URI;
import java.net.URL;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class MapConversions_toStringBuilder_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    /**
     * A very small {@link Converter} implementation that simply returns the source
     * object unchanged.  This mirrors the behaviour of the real {@code SimpleConverter}
     * used by the original library.
     */
//     private static class SimpleConverter extends Converter {

        SimpleConverter(ConverterOptions options) {
            super(options);
        }

//         @Override
//         public Object convert(Object src, Class<?> target) {
//             // For the purposes of these tests we do not need any sophisticated conversion.
//             // The {@code dispatch} method inside {@code MapConversions} will handle the
//             // conversion to {@link StringBuilder} based on the target type.
//             return src;
//         }
    }

    /**
     * Creates a fresh {@link Converter} instance before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        converter = defaultConverter();
    }

    /**
     * No special cleanup required after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    /**
     * Null handling – source is {@code null}.
     */
    private static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(Arguments.of(null, defaultConverter(), "null"));
    }

    /**
     * Primitive types (Integer, Boolean, Double).
     */
    private static Stream<Arguments> primitiveTypesProvider() {
        return Stream.of(Arguments.of(42, defaultConverter(), "42"), Arguments.of(Boolean.TRUE, defaultConverter(), "true"), Arguments.of(3.14, defaultConverter(), "3.14"));
    }

    /**
     * String input (plain and empty).
     */
    private static Stream<Arguments> stringInputProvider() {
        return Stream.of(Arguments.of("Hello, World!", defaultConverter(), "Hello, World!"), Arguments.of("", defaultConverter(), ""));
    }

    /**
     * Array handling – int[] and empty int[].
     */
    private static Stream<Arguments> arrayHandlingProvider() {
        return Stream.of(Arguments.of(new int[] { 1, 2, 3 }, defaultConverter(), "[1, 2, 3]"), Arguments.of(new int[] {}, defaultConverter(), "[]"));
    }

    /**
     * Collection handling – List<String> and empty List.
     */
    private static Stream<Arguments> collectionHandlingProvider() {
        return Stream.of(Arguments.of(Arrays.asList("a", "b", "c"), defaultConverter(), "[a, b, c]"), Arguments.of(Collections.emptyList(), defaultConverter(), "[]"));
    }

    /**
     * Map with a recognised value key (“value” or “_v”).
     */
    private static Stream<Arguments> mapWithValueKeyProvider() {
        Map<String, Object> map1 = new HashMap<>();
        map1.put("value", "payload");
        Map<String, Object> map2 = new HashMap<>();
        map2.put("_v", 99);
        return Stream.of(Arguments.of(map1, defaultConverter(), "payload"), Arguments.of(map2, defaultConverter(), "99"));
    }

    /**
     * Map without a recognised value key – regular map rendering.
     */
    private static Stream<Arguments> mapWithoutValueKeyProvider() {
        Map<String, Object> map1 = new LinkedHashMap<>();
        map1.put("name", "Alice");
        map1.put("age", 30);
        Map<String, Object> empty = new LinkedHashMap<>();
        return Stream.of(Arguments.of(map1, defaultConverter(), "{age=30, name=Alice}"), Arguments.of(empty, defaultConverter(), "{}"));
    }

    /**
     * Date and time types.
     */
    private static Stream<Arguments> dateTimeProvider() {
        return Stream.of(Arguments.of(LocalDate.of(2023, 5, 17), defaultConverter(), "2023-05-17"), Arguments.of(LocalDateTime.of(2023, 5, 17, 14, 30, 15), defaultConverter(), "2023-05-17T14:30:15"), Arguments.of(Instant.ofEpochMilli(0), defaultConverter(), "1970-01-01T00:00:00Z"));
    }

    /**
     * Special objects – UUID, URI, URL.
     */
    private static Stream<Arguments> specialObjectsProvider() throws Exception {
        return Stream.of(Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), defaultConverter(), "123e4567-e89b-12d3-a456-426614174000"), Arguments.of(URI.create("https://example.com/path"), defaultConverter(), "https://example.com/path"), Arguments.of(new URL("http://example.org"), defaultConverter(), "http://example.org"));
    }

    /**
     * Custom converter behaviour – upper‑casing strings and multiplying numbers.
     */
    private static Stream<Arguments> customConverterProvider() {
        // Upper‑casing converter
        Converter upperCaseConverter = Mockito.mock(Converter.class);
        Mockito.when(upperCaseConverter.convert(Mockito.any(), Mockito.any())).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            return (src instanceof String) ? ((String) src).toUpperCase() : src;
        });
        // Multiplication converter
        Converter multiplyConverter = Mockito.mock(Converter.class);
        Mockito.when(multiplyConverter.convert(Mockito.any(), Mockito.any())).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            return (src instanceof Number) ? ((Number) src).intValue() * 10 : src;
        });
        Map<String, Object> map = new HashMap<>();
        map.put("value", "original");
        return Stream.of(Arguments.of(map, upperCaseConverter, "ORIGINAL"), Arguments.of(7, multiplyConverter, "70"));
    }

    /**
     * Edge cases – null value in map, empty string value, case‑sensitive key.
     */
    private static Stream<Arguments> edgeCasesProvider() {
        Map<String, Object> mapNull = new HashMap<>();
        mapNull.put("value", null);
        Map<String, Object> mapEmpty = new HashMap<>();
        mapEmpty.put("value", "");
        Map<String, Object> mapCase = new HashMap<>();
        mapCase.put("VALUE", "caseSensitive");
        return Stream.of(Arguments.of(mapNull, defaultConverter(), "null"), Arguments.of(mapEmpty, defaultConverter(), ""), Arguments.of(mapCase, defaultConverter(), "{VALUE=caseSensitive}"));
    }

    /**
     * Null converter – expecting NPE.
     */
    private static Stream<Arguments> nullConverterProvider() {
        return Stream.of(Arguments.of("42", null, NullPointerException.class));
    }

    /**
     * Converter that throws exceptions – RuntimeException and IllegalArgumentException.
     */
    private static Stream<Arguments> converterThrowsProvider() {
        Converter runtimeThrower = Mockito.mock(Converter.class);
        Mockito.when(runtimeThrower.convert(Mockito.any(), Mockito.any())).thenThrow(new RuntimeException("boom"));
        Converter illegalArgThrower = Mockito.mock(Converter.class);
        Mockito.when(illegalArgThrower.convert(Mockito.any(), Mockito.any())).thenThrow(new IllegalArgumentException("bad"));
        return Stream.of(Arguments.of("trigger", runtimeThrower, RuntimeException.class, "boom"), Arguments.of(Collections.singletonMap("value", "test"), illegalArgThrower, IllegalArgumentException.class, "bad"));
    }

    /**
     * Unsupported source types – Thread and plain Object.
     */
    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of(new Thread(), defaultConverter(), UnsupportedOperationException.class), Arguments.of(new Object(), defaultConverter(), UnsupportedOperationException.class));
    }

    /**
     * Maps with non‑String keys – expecting ClassCastException or NPE.
     */
    private static Stream<Arguments> nonStringKeyMapProvider() {
        Map<Integer, String> intKeyMap = new HashMap<>();
        intKeyMap.put(1, "one");
        intKeyMap.put(2, "two");
        Map<String, String> nullKeyMap = new HashMap<>();
        nullKeyMap.put(null, "nullKey");
        return Stream.of(Arguments.of(intKeyMap, defaultConverter(), ClassCastException.class), Arguments.of(nullKeyMap, defaultConverter(), NullPointerException.class));
    }

    /**
     * Circular reference – map that contains itself as a value.
     */
    private static Stream<Arguments> circularReferenceProvider() {
        Map<String, Object> selfMap = new HashMap<>();
        selfMap.put("self", selfMap);
        return Stream.of(Arguments.of(selfMap, defaultConverter(), StackOverflowError.class));
    }

    /**
     * Helper that creates a minimal {@link ConverterOptions} instance.
     * The concrete class is abstract in this version of the library, so we
     * instantiate an anonymous subclass.
     */
    private static ConverterOptions options() {
        return new ConverterOptions() {
        };
    }

    /**
     * Helper that creates a {@link Converter} which returns its source argument unchanged.
     */
    private static Converter defaultConverter() {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(Mockito.any(), Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));
        return mock;
    }

    /**
     * Verifies that a map containing the {@code "value"} key is correctly turned into a
     * {@link StringBuilder} whose content matches the associated value.
     */
    @Test
    void shouldConvertMapWithValueKeyToStringBuilder() {
        Map<String, Object> source = new HashMap<>();
        source.put("value", "Hello World");
        StringBuilder result = MapConversions.toStringBuilder(source, converter);
        assertNotNull(result);
        assertEquals("Hello World", result.toString());
    }

    /**
     * Verifies that a map containing the {@code "_v"} key (the alternate key) is correctly
     * converted to a {@link StringBuilder}.
     */
    @Test
    void shouldConvertMapWithUnderscoreVKeyToStringBuilder() {
        Map<String, Object> source = new HashMap<>();
        source.put("_v", 12345);
        StringBuilder result = MapConversions.toStringBuilder(source, converter);
        assertNotNull(result);
        assertEquals("12345", result.toString());
    }

    /**
     * Verifies that a non‑map source (e.g., an {@link Integer}) is converted to a
     * {@link StringBuilder} using its {@code toString()} value.
     */
    @Test
    void shouldConvertNonMapObjectToStringBuilder() {
        Integer source = 42;
        StringBuilder result = MapConversions.toStringBuilder(source, converter);
        assertNotNull(result);
        assertEquals("42", result.toString());
    }

    /**
     * Verifies that passing {@code null} as the source returns {@code null}
     * (the behaviour of {@code dispatch} for a null source).
     */
    @Test
    void shouldReturnNullWhenSourceIsNull() {
        Object source = null;
        StringBuilder result = MapConversions.toStringBuilder(source, converter);
        assertNull(result);
    }

    @ParameterizedTest(name = "[{index}] null source")
    @MethodSource("nullHandlingProvider")
    void shouldHandleNullSource(Object from, Converter conv, String expectedContent) {
        StringBuilder sb = MapConversions.toStringBuilder(from, conv);
        assertNotNull(sb);
        assertEquals(expectedContent, sb.toString());
    }

    @ParameterizedTest(name = "[{index}] primitive {0}")
    @MethodSource("primitiveTypesProvider")
    void shouldConvertPrimitiveTypes(Object from, Converter conv, String expected) {
        StringBuilder sb = MapConversions.toStringBuilder(from, conv);
        assertNotNull(sb);
        assertEquals(expected, sb.toString());
    }

    @ParameterizedTest(name = "[{index}] string \"{0}\"")
    @MethodSource("stringInputProvider")
    void shouldConvertStringInput(Object from, Converter conv, String expected) {
        StringBuilder sb = MapConversions.toStringBuilder(from, conv);
        assertNotNull(sb);
        assertEquals(expected, sb.toString());
    }

    @ParameterizedTest(name = "[{index}] array {0}")
    @MethodSource("arrayHandlingProvider")
    void shouldConvertArray(Object from, Converter conv, String expected) {
        StringBuilder sb = MapConversions.toStringBuilder(from, conv);
        assertNotNull(sb);
        assertEquals(expected, sb.toString());
    }

    @ParameterizedTest(name = "[{index}] collection {0}")
    @MethodSource("collectionHandlingProvider")
    void shouldConvertCollection(Object from, Converter conv, String expected) {
        StringBuilder sb = MapConversions.toStringBuilder(from, conv);
        assertNotNull(sb);
        assertEquals(expected, sb.toString());
    }

    @ParameterizedTest(name = "[{index}] map with value key")
    @MethodSource("mapWithValueKeyProvider")
    void shouldExtractValueFromMap(Object from, Converter conv, String expected) {
        StringBuilder sb = MapConversions.toStringBuilder(from, conv);
        assertNotNull(sb);
        assertEquals(expected, sb.toString());
    }

    @ParameterizedTest(name = "[{index}] map without value key")
    @MethodSource("mapWithoutValueKeyProvider")
    void shouldRenderRegularMap(Object from, Converter conv, String expected) {
        StringBuilder sb = MapConversions.toStringBuilder(from, conv);
        assertNotNull(sb);
        String normalized = sb.toString().replaceAll("\\s+", "");
        String expectedNormalized = expected.replaceAll("\\s+", "");
        assertEquals(expectedNormalized, normalized);
    }

    @ParameterizedTest(name = "[{index}] date/time {0}")
    @MethodSource("dateTimeProvider")
    void shouldRenderDateTimeTypes(Object from, Converter conv, String expected) {
        StringBuilder sb = MapConversions.toStringBuilder(from, conv);
        assertNotNull(sb);
        assertEquals(expected, sb.toString());
    }

    @ParameterizedTest(name = "[{index}] special object {0}")
    @MethodSource("specialObjectsProvider")
    void shouldRenderSpecialObjects(Object from, Converter conv, String expected) {
        StringBuilder sb = MapConversions.toStringBuilder(from, conv);
        assertNotNull(sb);
        assertEquals(expected, sb.toString());
    }

    @ParameterizedTest(name = "[{index}] custom converter")
    @MethodSource("customConverterProvider")
    void shouldHonorCustomConverter(Object from, Converter conv, String expected) {
        StringBuilder sb = MapConversions.toStringBuilder(from, conv);
        assertNotNull(sb);
        assertEquals(expected, sb.toString());
    }

    @ParameterizedTest(name = "[{index}] edge case")
    @MethodSource("edgeCasesProvider")
    void shouldHandleEdgeCases(Object from, Converter conv, String expected) {
        StringBuilder sb = MapConversions.toStringBuilder(from, conv);
        assertNotNull(sb);
        assertEquals(expected, sb.toString());
    }

    @ParameterizedTest(name = "[{index}] null converter")
    @MethodSource("nullConverterProvider")
    void shouldThrowWhenConverterIsNull(Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toStringBuilder(from, conv));
    }

    @ParameterizedTest(name = "[{index}] converter throws")
    @MethodSource("converterThrowsProvider")
    void shouldPropagateConverterExceptions(Object from, Converter conv, Class<? extends Throwable> expectedException, String expectedMessage) {
        Throwable ex = assertThrows(expectedException, () -> MapConversions.toStringBuilder(from, conv));
        assertEquals(expectedMessage, ex.getMessage());
    }

    @ParameterizedTest(name = "[{index}] unsupported source")
    @MethodSource("unsupportedSourceProvider")
    void shouldRejectUnsupportedSourceTypes(Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toStringBuilder(from, conv));
    }

    @ParameterizedTest(name = "[{index}] non‑String map key")
    @MethodSource("nonStringKeyMapProvider")
    void shouldFailWhenMapHasNonStringKeys(Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toStringBuilder(from, conv));
    }

    @ParameterizedTest(name = "[{index}] circular reference")
    @MethodSource("circularReferenceProvider")
    void shouldDetectCircularReference(Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toStringBuilder(from, conv));
    }
}