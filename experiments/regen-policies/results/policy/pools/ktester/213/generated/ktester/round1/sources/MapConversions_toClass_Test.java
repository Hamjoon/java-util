package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapConversions_toClass_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter now requires a ConverterOptions argument.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

    /**
     * Provides all test scenarios for {@code toClass}.
     *
     * The arguments are:
     * <ul>
     *   <li>source object (the {@code from} parameter)</li>
     *   <li>converter instance (may be {@code null} for NPE tests)</li>
     *   <li>expected {@link Class} result (or {@code null} if no class should be returned)</li>
     *   <li>expected exception type (or {@code null} if no exception is expected)</li>
     *   <li>description – used as the display name for the parameterized test</li>
     * </ul>
     */
//     private static Stream<Arguments> toClassProvider() {
//         // Helper map builder for cases where Map.of cannot be used (null values, etc.)
//         Map<String, Object> mapWithNullValue = new HashMap<>();
//         mapWithNullValue.put(MapConversions.CLASS, null);
//         Map<String, Object> mapWithCharSeq = new HashMap<>();
//         mapWithCharSeq.put(MapConversions.CLASS, new StringBuilder("java.time.Instant"));
//         Map<String, Object> mapWithEmptyCharSeq = new HashMap<>();
//         mapWithEmptyCharSeq.put(MapConversions.CLASS, new StringBuilder(""));
//         // a single, reusable default Converter instance for the provider
//         Converter defaultConv = new Converter(new ConverterOptions());
//         return Stream.of(// direct Class input
//         Arguments.of(String.class, defaultConv, String.class, null, "direct Class input – should return the same Class"), // Map with 'class' key containing a class name String
//         Arguments.of(Map.of(MapConversions.CLASS, "java.lang.Integer"), defaultConv, Integer.class, null, "Map with 'class' key – load class from name"), // Map with 'value' key containing a class name String
//         Arguments.of(Map.of(MapConversions.VALUE, "java.util.ArrayList"), defaultConv, ArrayList.class, null, "Map with 'value' key – load class from name"), // Map with '_v' key containing a class name String
//         Arguments.of(Map.of(MapConversions.V, "java.time.LocalDate"), defaultConv, java.time.LocalDate.class, null, "Map with '_v' key – load class from name"), // Map missing all recognised keys
//         Arguments.of(Map.of("foo", "bar"), defaultConv, null, null, "Map missing class keys – should return null"), // String with valid class name
//         Arguments.of("java.math.BigDecimal", defaultConv, java.math.BigDecimal.class, null, "String with valid class name – should load class"), // String with invalid class name
//         Arguments.of("com.nonexistent.FooBar", defaultConv, null, ClassNotFoundException.class, "String with invalid class name – should throw ClassNotFoundException"), // null source
//         Arguments.of(null, defaultConv, null, null, "null source – should return null"), // Unsupported type (Integer)
//         Arguments.of(123, defaultConv, null, null, "Unsupported type (Integer) – should return null"), // Map with class key holding a Class object – should return it directly
//         Arguments.of(Map.of(MapConversions.CLASS, HashMap.class), defaultConv, HashMap.class, null, "Map with class key holding a Class object – should return it directly"), // Map with class key holding non‑String/Class – should return null
//         Arguments.of(Map.of(MapConversions.CLASS, 456), defaultConv, null, null, "Map with class key holding non‑String/Class – should return null"), // Map with both 'class' and 'value' keys – precedence test
//         Arguments.of(Map.of(MapConversions.CLASS, "java.lang.String", MapConversions.VALUE, "java.util.HashMap"), defaultConv, String.class, null, "Map with both 'class' and 'value' keys – should honour CLASS_KEYS precedence"), // Map with empty string for class name
//         Arguments.of(Map.of(MapConversions.CLASS, ""), defaultConv, null, ClassNotFoundException.class, "Map with empty string for class name – should throw ClassNotFoundException"), // Map with whitespace‑only class name
//         Arguments.of(Map.of(MapConversions.VALUE, "   "), defaultConv, null, ClassNotFoundException.class, "Map with whitespace‑only class name – should throw ClassNotFoundException"), // Empty map
//         Arguments.of(Map.of(), defaultConv, null, null, "Empty map – should return null"), // Map with null value for class key
//         Arguments.of(mapWithNullValue, defaultConv, null, null, "Map with null value for class key – should return null"), // Null converter argument with String source
//         Arguments.of("java.lang.Integer", null, null, NullPointerException.class, "Null converter with String source – should throw NullPointerException"), // Null converter with Class input
//         Arguments.of(Integer.class, null, null, NullPointerException.class, "Null converter with Class input – should throw NullPointerException"), // Null converter with Map input
//         Arguments.of(Map.of(MapConversions.CLASS, "java.lang.String"), null, null, NullPointerException.class, "Null converter with Map input – should throw NullPointerException"), // Map with CharSequence value for class key
//         Arguments.of(mapWithCharSeq, defaultConv, java.time.Instant.class, null, "Map with CharSequence value for class key – should resolve class"), // Map with empty CharSequence value for class key
//         Arguments.of(mapWithEmptyCharSeq, defaultConv, null, ClassNotFoundException.class, "Map with empty CharSequence value – should throw ClassNotFoundException"), // String with primitive type name
//         Arguments.of("int", defaultConv, null, ClassNotFoundException.class, "String with primitive type name – should throw ClassNotFoundException"), // String with array class descriptor
//         Arguments.of("[Ljava.lang.String;", defaultConv, String[].class, null, "String with array class descriptor – should load array Class"), // CharSequence (StringBuilder) containing class name
//         Arguments.of(new StringBuilder("java.time.Duration"), defaultConv, java.time.Duration.class, null, "CharSequence (StringBuilder) containing class name – should resolve class"), // CharSequence with null converter – should throw NPE
//         Arguments.of(new StringBuilder("java.math.BigInteger"), null, null, NullPointerException.class, "CharSequence with null converter – should throw NullPointerException"));
//     }

    @Test
    void toClass_WithMapContainingClassKey_StringClassReturned() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // class name as String
        map.put(MapConversions.CLASS, "java.lang.String");
        // WHEN
        Class<?> result = MapConversions.toClass(map, converter);
        // THEN
        assertEquals(String.class, result);
    }

    @Test
    void toClass_WithMapContainingValueKey_ClassObjectReturned() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // direct Class object
        map.put(MapConversions.VALUE, Integer.class);
        // WHEN
        Class<?> result = MapConversions.toClass(map, converter);
        // THEN
        assertEquals(Integer.class, result);
    }

    @Test
    void toClass_WithMapContainingVKey_ClassObjectReturned() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // direct Class object using the short key
        map.put(MapConversions.V, Long.class);
        // WHEN
        Class<?> result = MapConversions.toClass(map, converter);
        // THEN
        assertEquals(Long.class, result);
    }

    @Test
    void toClass_WithDirectClassArgument_ReturnsSameClass() {
        // GIVEN
        Class<?> source = Double.class;
        // WHEN
        Class<?> result = MapConversions.toClass(source, converter);
        // THEN
        assertEquals(Double.class, result);
    }

    @Test
    void toClass_WithNullArgument_ReturnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        Class<?> result = MapConversions.toClass(source, converter);
        // THEN
        assertNull(result);
    }

    /**
     * Executes each test case supplied by {@link #toClassProvider()}.
     *
     * @param from               the source object passed to {@code toClass}
     * @param conv               the {@link Converter} instance (may be {@code null})
     * @param expectedClass      the expected {@link Class} result (or {@code null})
     * @param expectedException  the expected exception type (or {@code null})
     * @param description        a short description used for the test display name
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("toClassProvider")
    void testToClass(Object from, Converter conv, Class<?> expectedClass, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            // When an exception is expected, ensure it is thrown.
            assertThrows(expectedException, () -> MapConversions.toClass(from, conv), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
        } else {
            // No exception expected – invoke the method and verify the result.
            Class<?> result = MapConversions.toClass(from, conv);
            assertEquals(expectedClass, result, () -> "Unexpected result for case: " + description);
        }
    }
}