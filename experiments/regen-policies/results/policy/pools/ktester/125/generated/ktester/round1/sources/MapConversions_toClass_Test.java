package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.math.BigDecimal;

@ExtendWith(MockitoExtension.class)
class MapConversions_toClass_Test {

    /**
     * The Converter used by all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps GC in large test suites.
        converter = null;
    }

    /* -------------------------------------------------------------
     *  Valid conversion test cases (parameterised)
     * ------------------------------------------------------------- */
    private static Stream<Arguments> validConversions() {
        return Stream.of(// direct Class instance
        Arguments.of("direct Class instance", String.class, String.class), // map with "class" key as class name string
        Arguments.of("map with \"class\" key as class name string", mapOf("class", "java.lang.Integer"), Integer.class), // map with "class" key as Class object
        Arguments.of("map with \"class\" key as Class object", mapOf("class", Date.class), Date.class), // map with "value" key as class name string
        Arguments.of("map with \"value\" key as class name string", mapOf("value", "java.lang.Double"), Double.class), // map with "value" key as Class object
        Arguments.of("map with \"value\" key as Class object", mapOf("value", BigDecimal.class), BigDecimal.class), // map with internal "_v" key
        Arguments.of("map with internal \"_v\" key", mapOf("_v", "java.time.LocalDate"), java.time.LocalDate.class), // plain String class name
        Arguments.of("plain String class name", "java.util.UUID", java.util.UUID.class), // primitive class name strings
        Arguments.of("primitive class name \"int\"", "int", int.class), Arguments.of("primitive class name \"boolean\"", "boolean", boolean.class), // array class name strings
        Arguments.of("array class name \"java.lang.String[]\"", "java.lang.String[]", String[].class), Arguments.of("multi‑dimensional primitive array \"int[][]\"", "int[][]", int[][].class), // map with class key as primitive name
        Arguments.of("map with \"class\" key as primitive name", mapOf("class", "long"), long.class), // map with class key as array descriptor
        Arguments.of("map with \"class\" key as array descriptor", mapOf("class", "java.time.LocalDate[]"), java.time.LocalDate[].class), // precedence: both 'class' and 'value' keys (class wins)
        Arguments.of("both 'class' and 'value' keys (class takes precedence)", mapOf("class", "java.math.BigInteger", "value", "java.lang.String"), java.math.BigInteger.class), // CharSequence (StringBuilder) containing class name
        Arguments.of("CharSequence (StringBuilder) containing class name", new StringBuilder("java.time.Instant"), java.time.Instant.class), // map implementation other than HashMap (TreeMap)
        Arguments.of("TreeMap implementation with \"class\" key", treeMapOf("class", "java.util.ArrayList"), java.util.ArrayList.class), // map with 'value' key containing class name and extra whitespace
        Arguments.of("'value' key with surrounding whitespace", mapOf("value", "  java.math.BigInteger  "), java.math.BigInteger.class));
    }

    /* -------------------------------------------------------------
     *  Invalid conversion test cases (parameterised)
     * ------------------------------------------------------------- */
    private static Stream<Arguments> invalidConversions() {
        return Stream.of(// null source
        Arguments.of("null source", null, NullPointerException.class), // map without recognizable keys
        Arguments.of("map without recognizable keys", mapOf("foo", "bar"), IllegalArgumentException.class), // unsupported source type (plain Object)
        Arguments.of("unsupported source type (Object)", new Object(), IllegalArgumentException.class), // map with non‑existent class name
        Arguments.of("map with non‑existent class name", mapOf("class", "com.example.DoesNotExist"), IllegalArgumentException.class), // map with null class value
        Arguments.of("map with null class value", mapOf("class", null), IllegalArgumentException.class), // map with empty class string
        Arguments.of("map with empty class string", mapOf("class", ""), IllegalArgumentException.class), // null converter
        Arguments.of("null converter", "java.lang.String", NullPointerException.class), // map with unsupported key but class name in nested map
        Arguments.of("nested map 'class' key ignored", mapOf("metadata", mapOf("class", "java.lang.String")), IllegalArgumentException.class), // map with 'class' key of unsupported type (Integer)
        Arguments.of("'class' key of unsupported type", mapOf("class", 123), IllegalArgumentException.class), // map with 'value' key of unsupported type (Boolean)
        Arguments.of("'value' key of unsupported type", mapOf("value", true), IllegalArgumentException.class), // map with internal '_v' key of unsupported type (List)
        Arguments.of("internal '_v' key of unsupported type", mapOf("_v", Collections.singletonList("java.lang.String")), IllegalArgumentException.class), // blank string as class name
        Arguments.of("blank string as class name", "   ", IllegalArgumentException.class), // non‑existent class name as plain String
        Arguments.of("non‑existent class name as plain String", "com.fake.UnknownClass", IllegalArgumentException.class), // malformed array class descriptor in map
        Arguments.of("malformed array descriptor in map", mapOf("class", "java.lang.String["), IllegalArgumentException.class), // malformed primitive name in map
        Arguments.of("malformed primitive name in map", mapOf("class", "Int"), IllegalArgumentException.class), // CharSequence containing only whitespace
        Arguments.of("CharSequence with only whitespace", new StringBuilder("   "), IllegalArgumentException.class), // map with 'class' key whitespace only
        Arguments.of("'class' key with whitespace only", mapOf("class", "   "), IllegalArgumentException.class));
    }

    /**
     * When the source object is already a {@code Class}, the method should simply return it.
     */
    @Test
    void toClass_givenClassInstance_returnsSameClass() {
        Class<?> source = Integer.class;
        Class<?> result = MapConversions.toClass(source, converter);
        assertSame(source, result, "Expected the same Class instance to be returned");
    }

    /**
     * When the source is a {@code Map} containing a {@code "class"} entry with a fully‑qualified
     * class name, the method should resolve that name to the corresponding {@code Class}.
     */
    @Test
    void toClass_givenMapWithClassName_resolvesClass() {
        Map<String, Object> map = new HashMap<>();
        // the key expected by MapConversions
        map.put("class", "java.lang.String");
        Class<?> result = MapConversions.toClass(map, converter);
        assertEquals(String.class, result, "Expected the map to be converted to String.class");
    }

    /**
     * When the source map contains a {@code Class} object directly under the {@code "class"} key,
     * the conversion should return that instance without attempting to load a class name.
     */
    @Test
    void toClass_givenMapWithClassObject_returnsSameClass() {
        Map<String, Object> map = new HashMap<>();
        map.put("class", Double.class);
        Class<?> result = MapConversions.toClass(map, converter);
        assertSame(Double.class, result, "Expected the class object stored in the map to be returned");
    }

    /**
     * Passing {@code null} as the source should result in {@code null} (the conversion logic treats
     * a missing map as an absent value).
     */
    @Test
    void toClass_givenNull_returnsNull() {
        Class<?> result = MapConversions.toClass(null, converter);
        assertNull(result, "Converting a null source should produce null");
    }

    /**
     * If the map does not contain a {@code "class"} entry, the conversion should also return {@code null}.
     * This mirrors the behaviour of {@code fromMap} when the required key set is absent.
     */
    @Test
    void toClass_givenMapWithoutClassKey_returnsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "ignored");
        Class<?> result = MapConversions.toClass(map, converter);
        assertNull(result, "Map without a 'class' key should produce null");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validConversions")
    void toClass_validConversions(String description, Object from, Class<?> expected) {
        Class<?> result = MapConversions.toClass(from, converter);
        assertEquals(expected, result, () -> "Failed for case: " + description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidConversions")
    void toClass_invalidConversions(String description, Object from, Class<? extends Throwable> expectedException) {
        if (expectedException == NullPointerException.class && from == null) {
            // Null source – the method is expected to throw before any internal handling.
            assertThrows(NullPointerException.class, () -> MapConversions.toClass(from, converter), () -> "Expected NullPointerException for case: " + description);
            return;
        }
        if (expectedException == NullPointerException.class && from instanceof String) {
            // Null converter case – pass a valid source but null converter.
            assertThrows(NullPointerException.class, () -> MapConversions.toClass(from, null), () -> "Expected NullPointerException for case: " + description);
            return;
        }
        // General IllegalArgumentException cases.
        assertThrows(expectedException, () -> MapConversions.toClass(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }

    /**
     * Utility to create a mutable {@link HashMap} from var‑args.
     */
    @SafeVarargs
    private static Map<String, Object> mapOf(Object... keyValues) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    /**
     * Utility to create a mutable {@link TreeMap} from var‑args.
     */
    @SafeVarargs
    private static Map<String, Object> treeMapOf(Object... keyValues) {
        Map<String, Object> map = new TreeMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }
}
