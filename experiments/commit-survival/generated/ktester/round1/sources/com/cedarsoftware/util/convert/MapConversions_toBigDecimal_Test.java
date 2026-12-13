package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigInteger;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapConversions_toBigDecimal_Test {

    /**
     * Mocked {@link Converter} used for all test cases.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Holds the auto‑closeable mock context – opened in {@code @BeforeAll}.
     */
    private static AutoCloseable mocks;

    /**
     * Simple {@link Converter} implementation that delegates to
     * {@link MapConversions#toBigDecimal(Object, Converter)} for {@link BigDecimal}
     * conversion. This is sufficient for the tests that require a "real"
     * converter without pulling in the library's full implementation.
     */
//     private static class SimpleConverter extends Converter {

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object source, Class<T> targetClass) {
            if (targetClass == BigDecimal.class) {
                // Delegate back to MapConversions using this same converter.
                return (T) MapConversions.toBigDecimal(source, this);
            }
            throw new IllegalArgumentException("Unsupported target type: " + targetClass);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise the Mockito extension for the whole test class.
        mocks = MockitoAnnotations.openMocks(MapConversions_toBigDecimal_Test.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset the mock to guarantee a clean slate for each test.
        reset(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions occurred.
        verifyNoMoreInteractions(mockConverter);
    }

    @AfterAll
    static void teardownAfterAll() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Helper to create a DefaultConverter instance – the real implementation used by the library.
     */
//     private static Converter realConverter() {
//         // The library supplies a no‑argument options class; an empty instance is sufficient.
//         return new Converter(new ConverterOptions());
//     }

    private static Stream<Arguments> directValueProvider() {
        return Stream.of(// already a BigDecimal – should be returned unchanged
        Arguments.of(new BigDecimal("123.456"), new BigDecimal("123.456")), // Double value
        Arguments.of(Double.valueOf(78.9), new BigDecimal("78.9")), // Integer value
        Arguments.of(Integer.valueOf(42), new BigDecimal("42")), // Numeric string
        Arguments.of("987.65", new BigDecimal("987.65")));
    }

    private static Stream<Arguments> mapValueProvider() {
        Map<String, Object> map1 = new HashMap<>();
        map1.put("value", "123.45");
        Map<String, Object> map2 = new HashMap<>();
        map2.put("_v", Integer.valueOf(678));
        Map<String, Object> map3 = new HashMap<>();
        // should yield null (handled in separate test)
        map3.put("value", null);
        // no recognised keys
        Map<String, Object> map4 = new HashMap<>();
        return Stream.of(Arguments.of(map1, new BigDecimal("123.45")), Arguments.of(map2, new BigDecimal("678")), Arguments.of(map3, null), Arguments.of(map4, null));
    }

    private static Stream<Arguments> otherNumericProvider() {
        return Stream.of(Arguments.of(Long.valueOf(Long.MAX_VALUE), new BigDecimal(Long.MAX_VALUE)), Arguments.of(Short.valueOf((short) -123), new BigDecimal("-123")), Arguments.of(Byte.valueOf((byte) 7), new BigDecimal("7")), Arguments.of(Float.valueOf(12.34f), new BigDecimal(Float.toString(12.34f))), Arguments.of(new BigInteger("9876543210"), new BigDecimal("9876543210")));
    }

    private static Stream<Arguments> edgeStringProvider() {
        return Stream.of(// leading/trailing whitespace
        Arguments.of("  42  ", new BigDecimal("42")), // scientific notation with plus
        Arguments.of("+1.23E3", new BigDecimal("1230")));
    }

    private static Stream<Arguments> edgeStringExceptionProvider() {
        return Stream.of(Arguments.of("", NumberFormatException.class), Arguments.of("NaN", NumberFormatException.class));
    }

    /**
     * Verify that a map containing a {@code "value"} entry is converted
     * to the expected {@link BigDecimal}.
     */
    @Test
    void toBigDecimal_WithValueKey_ReturnsConvertedBigDecimal() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        source.put("value", "123.45");
        BigDecimal expected = new BigDecimal("123.45");
        when(mockConverter.convert(eq("123.45"), eq(BigDecimal.class))).thenReturn(expected);
        // WHEN
        BigDecimal actual = MapConversions.toBigDecimal(source, mockConverter);
        // THEN
        assertEquals(expected, actual, "The converted BigDecimal should match the mock's return value");
        verify(mockConverter).convert(eq("123.45"), eq(BigDecimal.class));
    }

    /**
     * Verify that a map containing a numeric {@code "value"} entry is also handled.
     */
    @Test
    void toBigDecimal_WithNumericValue_ReturnsConvertedBigDecimal() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        source.put("value", 987);
        BigDecimal expected = new BigDecimal("987");
        when(mockConverter.convert(eq(987), eq(BigDecimal.class))).thenReturn(expected);
        // WHEN
        BigDecimal actual = MapConversions.toBigDecimal(source, mockConverter);
        // THEN
        assertEquals(expected, actual);
        verify(mockConverter).convert(eq(987), eq(BigDecimal.class));
    }

    /**
     * Verify that a {@code null} source map results in {@code null}.
     */
    @Test
    void toBigDecimal_NullSource_ReturnsNull() {
        // WHEN
        BigDecimal actual = MapConversions.toBigDecimal(null, mockConverter);
        // THEN
        assertNull(actual, "Converting a null source should yield null");
        verifyNoInteractions(mockConverter);
    }

    /**
     * Verify that a map missing the {@code "value"} key yields {@code null}
     * (the current implementation of {@code fromMap} returns null for unknown keys).
     */
    @Test
    void toBigDecimal_MissingValueKey_ReturnsNull() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        source.put("otherKey", "ignore");
        // WHEN
        BigDecimal actual = MapConversions.toBigDecimal(source, mockConverter);
        // THEN
        assertNull(actual, "If the map does not contain a 'value' key, conversion should return null");
        verifyNoInteractions(mockConverter);
    }

    @ParameterizedTest(name = "{index}: from={0} => expected={1}")
    @MethodSource("directValueProvider")
    void toBigDecimal_DirectValues(Object from, BigDecimal expected) {
        Converter converter = realConverter();
        BigDecimal actual = MapConversions.toBigDecimal(from, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toBigDecimal_NullSource_WithRealConverter_ReturnsNull() {
        Converter converter = realConverter();
        assertNull(MapConversions.toBigDecimal(null, converter));
    }

    @ParameterizedTest(name = "{index}: map={0} => expected={1}")
    @MethodSource("mapValueProvider")
    void toBigDecimal_MapValues(Map<String, Object> map, BigDecimal expected) {
        Converter converter = realConverter();
        BigDecimal actual = MapConversions.toBigDecimal(map, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toBigDecimal_MapWithDateValue_ThrowsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", new Date());
        Converter converter = realConverter();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigDecimal(map, converter), "A Date value inside the map should cause IllegalArgumentException");
    }

    @Test
    void toBigDecimal_MapWithArrayValue_ThrowsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", new int[] { 1, 2, 3 });
        Converter converter = realConverter();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigDecimal(map, converter), "An array value inside the map should cause IllegalArgumentException");
    }

    @Test
    void toBigDecimal_MapWithBooleanValue_ThrowsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", Boolean.TRUE);
        Converter converter = realConverter();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigDecimal(map, converter), "A Boolean value inside the map should cause IllegalArgumentException");
    }

    @ParameterizedTest(name = "{index}: from={0} => expected={1}")
    @MethodSource("otherNumericProvider")
    void toBigDecimal_OtherNumericTypes(Object from, BigDecimal expected) {
        Converter converter = realConverter();
        BigDecimal actual = MapConversions.toBigDecimal(from, converter);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "{index}: input=\"{0}\" => expected={1}")
    @MethodSource("edgeStringProvider")
    void toBigDecimal_EdgeStringCases(String input, BigDecimal expected) {
        Converter converter = realConverter();
        BigDecimal actual = MapConversions.toBigDecimal(input, converter);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "{index}: input=\"{0}\" => throws {1}")
    @MethodSource("edgeStringExceptionProvider")
    void toBigDecimal_EdgeStringExceptions(String input, Class<? extends Throwable> exception) {
        Converter converter = realConverter();
        assertThrows(exception, () -> MapConversions.toBigDecimal(input, converter), "Input \"" + input + "\" should cause " + exception.getSimpleName());
    }

    @Test
    void toBigDecimal_UnsupportedObject_ThrowsIllegalArgumentException() {
        Object unsupported = new Object();
        Converter converter = realConverter();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigDecimal(unsupported, converter));
    }

    @Test
    void toBigDecimal_NullConverter_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toBigDecimal("123.45", null));
    }

    @Test
    void toBigDecimal_MalformedNumericString_ThrowsNumberFormatException() {
        Converter converter = realConverter();
        assertThrows(NumberFormatException.class, () -> MapConversions.toBigDecimal("12abc34", converter));
    }

    @Test
    void toBigDecimal_MapWithMalformedNumericString_ThrowsNumberFormatException() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "9.9.9");
        Converter converter = realConverter();
        assertThrows(NumberFormatException.class, () -> MapConversions.toBigDecimal(map, converter));
    }

    @Test
    void toBigDecimal_NonMapUnsupportedSource_ThrowsIllegalArgumentException() {
        List<Integer> list = Arrays.asList(1, 2, 3);
        Converter converter = realConverter();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigDecimal(list, converter));
    }
}