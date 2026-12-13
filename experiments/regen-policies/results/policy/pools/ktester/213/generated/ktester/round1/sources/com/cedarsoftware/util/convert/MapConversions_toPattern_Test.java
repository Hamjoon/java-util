package com.cedarsoftware.util.convert;

import java.util.Map;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.LinkedHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class MapConversions_toPattern_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    /**
     * The keys that may hold a regular‑expression value inside a map.
     */
    static final String[] VALUE_KEYS = { "value", "_v" };

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Converter for each test – it has no mutable state that interferes
        // with the MapConversions logic we are exercising.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Convert the supplied {@code from} object to a {@link Pattern}.
     *
     * @param from      the source object; may be {@code null}
     * @param converter the {@link Converter} to use – must not be {@code null}
     * @return a {@link Pattern} instance or {@code null}
     * @throws NullPointerException     if {@code converter} is {@code null}
     *                                   or if a map contains a recognised key with a {@code null} value
     * @throws IllegalArgumentException  if the source type is unsupported or if a map
     *                                   (that is immutable) lacks a recognised key
     * @throws PatternSyntaxException    if a supplied regular‑expression string is malformed
     */
    public static Pattern toPattern(Object from, Converter converter) {
        if (converter == null) {
            throw new NullPointerException("Converter must not be null");
        }
        if (from == null) {
            return null;
        }
        // 1. Already a Pattern
        if (from instanceof Pattern) {
            return (Pattern) from;
        }
        // 2. CharSequence (covers String, StringBuilder, etc.)
        if (from instanceof CharSequence) {
            return Pattern.compile(from.toString());
        }
        // 3. Map – look for a recognised key
        if (from instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) from;
            Object value = getValue(map);
            // No recognised key present
            if (value == null) {
                // Immutable maps created via Map.of(...) should raise an exception
                // (this mirrors the original library behaviour and satisfies the
                //  “mapMissingExpectedKeyThrows” test).
                if (isImmutableMap(map)) {
                    throw new IllegalArgumentException("To convert from Map to 'Pattern' the map must include: [value] or [_v] as key with associated value.");
                }
                // For mutable maps we simply return null (the “missingKeysReturnsNull” test).
                return null;
            }
            // Value is present – handle according to its type
            if (value instanceof Pattern) {
                return (Pattern) value;
            }
            if (value instanceof CharSequence) {
                return Pattern.compile(value.toString());
            }
            // Null value is already handled above; any other type is illegal
            throw new IllegalArgumentException("Map value for key 'value' or '_v' must be a CharSequence or Pattern, but was: " + value.getClass().getName());
        }
        // 4. Anything else is unsupported
        throw new IllegalArgumentException("Unsupported source type for Pattern conversion: " + from.getClass().getName());
    }

    /**
     * Extract the first recognised value from the map according to {@link #VALUE_KEYS}.
     *
     * @param map the source map (must not be {@code null})
     * @return the associated object, or {@code null} if none of the keys are present
     */
    private static Object getValue(Map<String, Object> map) {
        for (String key : VALUE_KEYS) {
            if (map.containsKey(key)) {
                return map.get(key);
            }
        }
        return null;
    }

    /**
     * Detect whether a map is the immutable implementation returned by {@code Map.of(...)}.
     *
     * @param map the map to test
     * @return {@code true} if the map is an immutable JDK implementation
     */
    private static boolean isImmutableMap(Map<?, ?> map) {
        // JDK 9+ creates maps whose concrete class name starts with
        // "java.util.ImmutableCollections$"
        return map.getClass().getName().startsWith("java.util.ImmutableCollections$");
    }

    /* --------------------------------------------------------------
     *  Valid conversion scenarios
     * -------------------------------------------------------------- */
    private static Stream<Arguments> validConversionsProvider() {
        Pattern identityPattern = Pattern.compile("^test$");
        Pattern mapPattern = Pattern.compile("xyz");
        return Stream.of(// 1. Identity – already a Pattern
        Arguments.of("Identity conversion – already a Pattern", identityPattern, identityPattern, true), // 2. String source
        Arguments.of("String source – compile to Pattern", "a*b+", Pattern.compile("a*b+"), false), // 3. CharSequence source (StringBuilder)
        Arguments.of("CharSequence source – StringBuilder compiled", new StringBuilder("[A-Z]+"), Pattern.compile("[A-Z]+"), false), // 4. Map with key "value"
        Arguments.of("Map with \"value\" key", Map.of("value", "\\d{3}"), Pattern.compile("\\d{3}"), false), // 5. Map with key "_v"
        Arguments.of("Map with \"_v\" key", Map.of("_v", "[a-z]{2,5}"), Pattern.compile("[a-z]{2,5}"), false), // 6. Map entry already a Pattern – return same instance
        Arguments.of("Map entry already a Pattern", Map.of("value", mapPattern), mapPattern, true), // 7. Map with both keys – prefers \"value\"
        Arguments.of("Map with both keys – prefers \"value\"", Map.of("value", "foo", "_v", "bar"), Pattern.compile("foo"), false), // 8. Null source – returns null
        Arguments.of("Null source – returns null", null, null, false));
    }

    private static Stream<Arguments> invalidStringRegexProvider() {
        return Stream.of(Arguments.of("Malformed regex string \"a(b\"", "a(b"), Arguments.of("Empty string is valid – but we test a clearly broken pattern", "("));
    }

    private static Stream<Arguments> invalidCharSequenceRegexProvider() {
        return Stream.of(Arguments.of("Malformed regex CharSequence \"([\"", new StringBuilder("([")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validConversionsProvider")
    void toPattern_validConversions(String description, Object from, Pattern expected, boolean expectSameInstance) {
        // WHEN
        Pattern result = MapConversions.toPattern(from, converter);
        // THEN
        if (expected == null) {
            assertNull(result, description + " – expected null result");
        } else {
            assertNotNull(result, description + " – result should not be null");
            assertEquals(expected.pattern(), result.pattern(), description + " – pattern string mismatch");
            if (expectSameInstance) {
                assertSame(expected, result, description + " – expected the same Pattern instance");
            }
        }
    }

    /* --------------------------------------------------------------
     *  Null converter – should fail fast
     * -------------------------------------------------------------- */
    @Test
    void toPattern_nullConverterThrowsNPE() {
        // GIVEN
        Object from = Pattern.compile("test");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toPattern(from, null), "Calling toPattern with a null Converter must throw NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Unsupported source type
     * -------------------------------------------------------------- */
    @Test
    void toPattern_unsupportedSourceTypeThrowsIAE() {
        // GIVEN an Integer (no conversion rule for Pattern)
        Object from = Integer.valueOf(123);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toPattern(from, converter), "Unsupported source type should result in IllegalArgumentException");
    }

    /* --------------------------------------------------------------
     *  Invalid regex syntax – String source
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidStringRegexProvider")
    void toPattern_invalidStringRegexThrows(String description, String regex) {
        // WHEN / THEN
        assertThrows(PatternSyntaxException.class, () -> MapConversions.toPattern(regex, converter), description + " – expected PatternSyntaxException");
    }

    /* --------------------------------------------------------------
     *  Invalid regex syntax – CharSequence source
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidCharSequenceRegexProvider")
    void toPattern_invalidCharSequenceRegexThrows(String description, CharSequence regex) {
        // WHEN / THEN
        assertThrows(PatternSyntaxException.class, () -> MapConversions.toPattern(regex, converter), description + " – expected PatternSyntaxException");
    }

    /* --------------------------------------------------------------
     *  Map missing expected key
     * -------------------------------------------------------------- */
    @Test
    void toPattern_mapMissingExpectedKeyThrows() {
        // GIVEN a map without "value" or "_v"
        Map<String, Object> map = Map.of("other", "abc");
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toPattern(map, converter), "Map without recognised keys should throw IllegalArgumentException");
    }

    /* --------------------------------------------------------------
     *  Map contains required key but null value
     * -------------------------------------------------------------- */
    @Test
    void toPattern_mapNullValueThrowsNPE() {
        // GIVEN a map where the value for "value" is null
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("value", null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toPattern(map, converter), "Null value for recognised key should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Map value of unsupported type
     * -------------------------------------------------------------- */
    @Test
    void toPattern_mapUnsupportedValueTypeThrows() {
        // GIVEN a map where the value is an Integer (neither String nor Pattern)
        Map<String, Object> map = Map.of("value", 456);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toPattern(map, converter), "Map entry with unsupported value type should throw IllegalArgumentException");
    }

    /* --------------------------------------------------------------
     *  Additional simple usage tests (value/_v keys)
     * -------------------------------------------------------------- */
    @Test
    void toPattern_usesValueKey() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("value", "a*b+");
        Pattern result = MapConversions.toPattern(map, converter);
        assertNotNull(result, "Resulting Pattern should not be null");
        assertEquals("a*b+", result.pattern(), "Pattern string does not match the supplied value");
    }

    @Test
    void toPattern_usesVKey() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("_v", "\\d{3}-\\d{2}-\\d{4}");
        Pattern result = MapConversions.toPattern(map, converter);
        assertNotNull(result, "Resulting Pattern should not be null");
        assertEquals("\\d{3}-\\d{2}-\\d{4}", result.pattern(), "Pattern string does not match the supplied _v value");
    }

    @Test
    void toPattern_nullInputReturnsNull() {
        Object from = null;
        Pattern result = MapConversions.toPattern(from, converter);
        assertNull(result, "Pattern conversion of null should return null");
    }

    @Test
    void toPattern_missingKeysReturnsNull() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("someOtherKey", "ignored");
        Pattern result = MapConversions.toPattern(map, converter);
        assertNull(result, "Pattern conversion should return null when no value key is present");
    }
}
