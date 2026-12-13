package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapConversions_toAtomicBoolean_Test {

    private Converter converter;

    // a converter that always throws RuntimeException
    private Converter throwingConverter;

    @BeforeEach
    void setupBeforeEach() {
        // The library provides a default constructor for ConverterOptions,
        // but it is abstract.  We create an anonymous concrete subclass here.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
        // Create a mock that throws on any method invocation – used for the
        // "Converter‑induced exception" test case.
        throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter forced failure");
        });
    }

    private static Stream<Arguments> directAtomicBooleanProvider() {
        return Stream.of(Arguments.of(new AtomicBoolean(true), true), Arguments.of(new AtomicBoolean(false), false));
    }

    private static Stream<Arguments> directBooleanProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, true), Arguments.of(Boolean.FALSE, false));
    }

    private static Stream<Arguments> stringBooleanProvider() {
        return Stream.of(Arguments.of("true", true), Arguments.of("TRUE", true), Arguments.of("TrUe", true), Arguments.of("false", false), Arguments.of("FALSE", false));
    }

    private static Stream<Arguments> numericBooleanProvider() {
        return Stream.of(Arguments.of(1, true), Arguments.of(0, false), Arguments.of(42, true), Arguments.of(-7, true));
    }

    private static Stream<Arguments> mapValueKeyProvider() {
        return Stream.of(Arguments.of(true, true), Arguments.of(false, false));
    }

    private static Stream<Arguments> mapShortcutKeyProvider() {
        return Stream.of(Arguments.of("true", true), Arguments.of(0, false));
    }

    private static Stream<Arguments> mapMixedProvider() {
        Map<String, Object> case1 = new HashMap<>();
        case1.put("value", "FALSE");
        case1.put("extra", 123);
        Map<String, Object> case2 = new HashMap<>();
        case2.put("_v", 1);
        // "_v" should win according to spec
        case2.put("value", false);
        return Stream.of(Arguments.of(case1, false), Arguments.of(case2, true));
    }

    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("yes"), Arguments.of(""));
    }

    private static Stream<Arguments> invalidNumberProvider() {
        return Stream.of(Arguments.of(Double.NaN), Arguments.of(Double.POSITIVE_INFINITY));
    }

    private static Stream<Arguments> mapNonConvertibleProvider() {
        Map<String, Object> case1 = new HashMap<>();
        case1.put("value", new Object());
        Map<String, Object> case2 = new HashMap<>();
        case2.put("_v", new Date());
        return Stream.of(Arguments.of(case1), Arguments.of(case2));
    }

    private static Stream<Arguments> mapNullValueProvider() {
        return Stream.of(Arguments.of("value"), Arguments.of("_v"));
    }

    private static Stream<Arguments> unsupportedCollectionProvider() {
        return Stream.of(Arguments.of(Arrays.asList(true, false)), Arguments.of(new HashSet<>(Collections.singleton(Boolean.TRUE))));
    }

    @Test
    void toAtomicBoolean_fromMap_withTrueValue() {
        Map<String, Object> source = new HashMap<>();
        source.put("value", true);
        AtomicBoolean result = MapConversions.toAtomicBoolean(source, converter);
        assertNotNull(result, "Result should not be null");
        assertTrue(result.get(), "AtomicBoolean should contain true");
    }

    @Test
    void toAtomicBoolean_fromMap_withFalseValue() {
        Map<String, Object> source = new HashMap<>();
        source.put("value", false);
        AtomicBoolean result = MapConversions.toAtomicBoolean(source, converter);
        assertNotNull(result, "Result should not be null");
        assertFalse(result.get(), "AtomicBoolean should contain false");
    }

    @Test
    void toAtomicBoolean_fromMap_missingValueKey_returnsNull() {
        Map<String, Object> source = new HashMap<>();
        // No "value" entry
        AtomicBoolean result = MapConversions.toAtomicBoolean(source, converter);
        assertNull(result, "Result should be null when the map does not contain a recognizable value");
    }

    @Test
    void toAtomicBoolean_fromBooleanDirectly() {
        // The conversion logic also accepts a plain Boolean, not only a map.
        Boolean source = Boolean.TRUE;
        AtomicBoolean result = MapConversions.toAtomicBoolean(source, converter);
        assertNotNull(result, "Result should not be null");
        assertTrue(result.get(), "AtomicBoolean should contain true");
    }

    @Test
    void toAtomicBoolean_fromNull_returnsNull() {
        AtomicBoolean result = MapConversions.toAtomicBoolean(null, converter);
        assertNull(result, "Result should be null when the source object is null");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] AtomicBoolean input {0} → expected {1}")
    @MethodSource("directAtomicBooleanProvider")
    void toAtomicBoolean_directAtomicBoolean(Object from, Boolean expected) {
        AtomicBoolean result = MapConversions.toAtomicBoolean(from, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.get(), "AtomicBoolean value mismatch");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Boolean input {0} → expected {1}")
    @MethodSource("directBooleanProvider")
    void toAtomicBoolean_directBoolean(Object from, Boolean expected) {
        AtomicBoolean result = MapConversions.toAtomicBoolean(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] String \"{0}\" → {1}")
    @MethodSource("stringBooleanProvider")
    void toAtomicBoolean_stringInput(String from, Boolean expected) {
        AtomicBoolean result = MapConversions.toAtomicBoolean(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Number {0} → {1}")
    @MethodSource("numericBooleanProvider")
    void toAtomicBoolean_numericInput(Number from, Boolean expected) {
        AtomicBoolean result = MapConversions.toAtomicBoolean(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Map {value={0}} → {1}")
    @MethodSource("mapValueKeyProvider")
    void toAtomicBoolean_mapWithValueKey(Object mapValue, Boolean expected) {
        Map<String, Object> map = new HashMap<>();
        map.put("value", mapValue);
        AtomicBoolean result = MapConversions.toAtomicBoolean(map, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Map {_v={0}} → {1}")
    @MethodSource("mapShortcutKeyProvider")
    void toAtomicBoolean_mapWithShortcutKey(Object mapValue, Boolean expected) {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", mapValue);
        AtomicBoolean result = MapConversions.toAtomicBoolean(map, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Mixed map → expected {1}")
    @MethodSource("mapMixedProvider")
    void toAtomicBoolean_mapMixed(Map<String, Object> map, Boolean expected) {
        AtomicBoolean result = MapConversions.toAtomicBoolean(map, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    // -----------------------------------------------------------------
    @Test
    void toAtomicBoolean_nullInput_returnsNull() {
        assertNull(MapConversions.toAtomicBoolean(null, converter), "Null source must yield null");
    }

    @Test
    void toAtomicBoolean_emptyMap_returnsNull() {
        assertNull(MapConversions.toAtomicBoolean(new HashMap<>(), converter), "Empty map must yield null");
    }

    // -----------------------------------------------------------------
    @Test
    void toAtomicBoolean_unsupportedSource_throwsIllegalArgumentException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toAtomicBoolean(unsupported, converter), "Unsupported source type should throw IllegalArgumentException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Invalid string \"{0}\"")
    @MethodSource("invalidStringProvider")
    void toAtomicBoolean_invalidStringThrows(String from) {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toAtomicBoolean(from, converter), "Invalid boolean string must raise IllegalArgumentException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Invalid number {0}")
    @MethodSource("invalidNumberProvider")
    void toAtomicBoolean_invalidNumberThrows(Number from) {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toAtomicBoolean(from, converter), "Invalid numeric boolean representation must raise IllegalArgumentException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Map with non‑convertible value")
    @MethodSource("mapNonConvertibleProvider")
    void toAtomicBoolean_mapNonConvertibleThrows(Map<String, Object> map) {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toAtomicBoolean(map, converter), "Map containing a non‑convertible value must raise IllegalArgumentException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Map with null for key {0}")
    @MethodSource("mapNullValueProvider")
    void toAtomicBoolean_mapNullValueThrows(String key) {
        Map<String, Object> map = new HashMap<>();
        map.put(key, null);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toAtomicBoolean(map, converter), "Map with null value for recognised key must raise IllegalArgumentException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Unsupported collection {0}")
    @MethodSource("unsupportedCollectionProvider")
    void toAtomicBoolean_unsupportedCollectionThrows(Object from) {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toAtomicBoolean(from, converter), "Collections are not supported as boolean sources");
    }

    // -----------------------------------------------------------------
    @Test
    void toAtomicBoolean_converterThrowsRuntimeException_propagates() {
        assertThrows(RuntimeException.class, () -> MapConversions.toAtomicBoolean("true", throwingConverter), "Exception from Converter must be propagated");
    }

    // -----------------------------------------------------------------
    @Test
    void toAtomicBoolean_ambiguousMapThrows() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", false);
        map.put("_v", true);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toAtomicBoolean(map, converter), "Conflicting values for recognised keys must cause IllegalArgumentException");
    }
}
