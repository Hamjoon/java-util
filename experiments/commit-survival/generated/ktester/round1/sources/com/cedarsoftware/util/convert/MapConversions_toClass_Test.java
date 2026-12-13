package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toClass_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter sharedConverter;

    /**
     * A class whose static initializer throws an exception – used to test initialization failures.
     */
    public static class FailingStaticInit {

        static {
            if (true) {
                throw new RuntimeException("static init failure");
            }
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance; using the default options.
//         sharedConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedConverter = null;
    }

    static Stream<Arguments> validDirectClassProvider() {
        return Stream.of(Arguments.of(String.class, String.class), Arguments.of(Integer.class, Integer.class));
    }

    static Stream<Arguments> validClassNameStringProvider() {
        return Stream.of(Arguments.of("java.util.ArrayList", ArrayList.class), Arguments.of("java.time.LocalDate", java.time.LocalDate.class));
    }

    static Stream<Arguments> validMapClassKeyStringProvider() {
        return Stream.of(Arguments.of(mapOf(MapConversions.CLASS, "java.time.LocalDate"), java.time.LocalDate.class), Arguments.of(mapOf(MapConversions.CLASS, "  java.util.LinkedList  "), java.util.LinkedList.class), Arguments.of(mapOf(MapConversions.CLASS, "java.lang.String[]"), String[].class));
    }

    static Stream<Arguments> validMapClassKeyClassProvider() {
        return Stream.of(Arguments.of(mapOf(MapConversions.CLASS, java.time.Instant.class), java.time.Instant.class));
    }

    static Stream<Arguments> validMapValueKeyStringProvider() {
        return Stream.of(Arguments.of(mapOf(MapConversions.VALUE, "java.math.BigDecimal"), java.math.BigDecimal.class));
    }

    static Stream<Arguments> validMapValueKeyClassProvider() {
        return Stream.of(Arguments.of(mapOf(MapConversions.VALUE, java.util.ArrayList.class), java.util.ArrayList.class));
    }

    static Stream<Arguments> invalidVKeyProvider() {
        return Stream.of(Arguments.of(mapOf(MapConversions.V, null)), Arguments.of(mapOf(MapConversions.V, "")));
    }

    /**
     * Simple var‑args map builder for readability.
     */
    private static Map<String, Object> mapOf(Object... keyValues) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
        }
        return map;
    }

    @Test
    @DisplayName("Convert map with 'class' key containing class name string")
    void testToClassFromMapWithClassName() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.CLASS, "java.lang.String");
        Class<?> result = MapConversions.toClass(map, sharedConverter);
        assertEquals(String.class, result, "The class name should be resolved to java.lang.String");
    }

    @Test
    @DisplayName("Convert map with 'value' key containing a Class instance")
    void testToClassFromMapWithClassObject() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.VALUE, Integer.class);
        Class<?> result = MapConversions.toClass(map, sharedConverter);
        assertEquals(Integer.class, result, "The Class instance should be returned unchanged");
    }

    @Test
    @DisplayName("Null source map returns null")
    void testToClassWithNullSource() {
        Object nullSource = null;
        Class<?> result = MapConversions.toClass(nullSource, sharedConverter);
        assertNull(result, "Converting a null source should yield null");
    }

    @ParameterizedTest(name = "[{index}] direct Class instance: {0}")
    @MethodSource("validDirectClassProvider")
    void testDirectClassInstance(Class<?> source, Class<?> expected) {
        assertEquals(expected, MapConversions.toClass(source, sharedConverter));
    }

    @ParameterizedTest(name = "[{index}] class name string: {0}")
    @MethodSource("validClassNameStringProvider")
    void testClassNameString(String className, Class<?> expected) {
        assertEquals(expected, MapConversions.toClass(className, sharedConverter));
    }

    @ParameterizedTest(name = "[{index}] map with key \"class\" as class name")
    @MethodSource("validMapClassKeyStringProvider")
    void testMapClassKeyString(Map<String, Object> map, Class<?> expected) {
        assertEquals(expected, MapConversions.toClass(map, sharedConverter));
    }

    @ParameterizedTest(name = "[{index}] map with key \"class\" as Class instance")
    @MethodSource("validMapClassKeyClassProvider")
    void testMapClassKeyClass(Map<String, Object> map, Class<?> expected) {
        assertEquals(expected, MapConversions.toClass(map, sharedConverter));
    }

    @ParameterizedTest(name = "[{index}] map with key \"value\" as class name")
    @MethodSource("validMapValueKeyStringProvider")
    void testMapValueKeyString(Map<String, Object> map, Class<?> expected) {
        assertEquals(expected, MapConversions.toClass(map, sharedConverter));
    }

    @ParameterizedTest(name = "[{index}] map with key \"value\" as Class instance")
    @MethodSource("validMapValueKeyClassProvider")
    void testMapValueKeyClass(Map<String, Object> map, Class<?> expected) {
        assertEquals(expected, MapConversions.toClass(map, sharedConverter));
    }

    @Test
    @DisplayName("Both \"class\" and \"value\" keys present – \"class\" takes precedence")
    void testMapBothKeysPrecedence() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.CLASS, "java.time.LocalDateTime");
        map.put(MapConversions.VALUE, "java.time.LocalDate");
        Class<?> result = MapConversions.toClass(map, sharedConverter);
        assertEquals(java.time.LocalDateTime.class, result, "\"class\" key should be resolved and take precedence over \"value\"");
    }

    @Test
    @DisplayName("Map with internal constant V (\"_v\") as class name string")
    void testMapVKeyString() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.V, "java.math.BigInteger");
        assertEquals(java.math.BigInteger.class, MapConversions.toClass(map, sharedConverter));
    }

    @Test
    @DisplayName("Null source object should throw NullPointerException")
    void testNullSourceThrows() {
        assertThrows(NullPointerException.class, () -> MapConversions.toClass(null, sharedConverter));
    }

    @Test
    @DisplayName("Null converter argument should throw NullPointerException")
    void testNullConverterThrows() {
        assertThrows(NullPointerException.class, () -> MapConversions.toClass("java.lang.Integer", null));
    }

    @Test
    @DisplayName("Map without recognizable keys throws IllegalArgumentException")
    void testMapNoRecognizableKeys() {
        Map<String, Object> map = mapOf("foo", "bar");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toClass(map, sharedConverter));
    }

    @Test
    @DisplayName("Map with invalid (non‑existent) class name throws ClassNotFoundException")
    void testMapInvalidClassName() {
        Map<String, Object> map = mapOf(MapConversions.CLASS, "com.nonexistent.FooBar");
        assertThrows(ClassNotFoundException.class, () -> MapConversions.toClass(map, sharedConverter));
    }

    @Test
    @DisplayName("Map with non‑String, non‑Class value for \"class\" key throws IllegalArgumentException")
    void testMapClassKeyInvalidType() {
        Map<String, Object> map = mapOf(MapConversions.CLASS, 12345);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toClass(map, sharedConverter));
    }

    @ParameterizedTest(name = "[{index}] \"_v\" key null/empty")
    @MethodSource("invalidVKeyProvider")
    void testMapVKeyNullOrEmpty(Map<String, Object> map) {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toClass(map, sharedConverter));
    }

    @Test
    @DisplayName("Map with \"value\" key invalid class name throws ClassNotFoundException")
    void testMapValueInvalidClassName() {
        Map<String, Object> map = mapOf(MapConversions.VALUE, "com.nonexistent.FooBar");
        assertThrows(ClassNotFoundException.class, () -> MapConversions.toClass(map, sharedConverter));
    }

    @Test
    @DisplayName("Map with invalid \"value\" key type throws IllegalArgumentException")
    void testMapValueInvalidType() {
        Map<String, Object> map = mapOf(MapConversions.VALUE, 9876);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toClass(map, sharedConverter));
    }

    @Test
    @DisplayName("Map with null \"value\" key throws IllegalArgumentException")
    void testMapValueNull() {
        Map<String, Object> map = mapOf(MapConversions.VALUE, null);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toClass(map, sharedConverter));
    }

    @Test
    @DisplayName("Map with \"class\" null and valid \"value\" still throws IllegalArgumentException")
    void testMapClassNullValueValid() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.CLASS, null);
        map.put(MapConversions.VALUE, "java.util.Date");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toClass(map, sharedConverter));
    }

    @Test
    @DisplayName("Map with malformed class name throws ClassNotFoundException")
    void testMapMalformedClassName() {
        Map<String, Object> map = mapOf(MapConversions.CLASS, "java..util.List");
        assertThrows(ClassNotFoundException.class, () -> MapConversions.toClass(map, sharedConverter));
    }

    @Test
    @DisplayName("Map with primitive array class name \"int[]\" throws ClassNotFoundException")
    void testMapPrimitiveArrayClassName() {
        Map<String, Object> map = mapOf(MapConversions.CLASS, "int[]");
        assertThrows(ClassNotFoundException.class, () -> MapConversions.toClass(map, sharedConverter));
    }

    @Test
    @DisplayName("Unsupported source type (Integer) throws IllegalArgumentException")
    void testUnsupportedSourceType() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toClass(12345, sharedConverter));
    }

    @Test
    @DisplayName("Class initialization failure propagates ExceptionInInitializerError")
    void testClassInitializationFailure() {
        String fqcn = FailingStaticInit.class.getName();
        assertThrows(ExceptionInInitializerError.class, () -> MapConversions.toClass(fqcn, sharedConverter));
    }
}