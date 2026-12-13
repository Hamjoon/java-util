package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class MapConversions_toBoolean_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Converter has a public constructor that requires ConverterOptions.
        // Using the default (empty) options is sufficient for the tests.
        // Since ConverterOptions is abstract we instantiate an anonymous subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideNormalCases() {
        // Direct Boolean values
        return Stream.of(arguments(Boolean.TRUE, true), arguments(Boolean.FALSE, false), // String representations (case‑insensitive, trimmed)
        arguments("true", true), arguments("FALSE", false), arguments("yes", true), arguments("no", false), arguments("  true  ", true), arguments("", null), // Numeric representations (primitive wrappers)
        arguments(1, true), arguments(0, false), arguments(-1, true), arguments(2, true), arguments(-10, true), arguments(0L, false), arguments(0.0, false), arguments(3.14, true), // String numeric representations
        arguments("1", true), arguments("0", false), arguments("-5", true), // Map based conversion – simple key/value pairs
        arguments(mapOf("value", true), true), arguments(mapOf("value", false), false), arguments(mapOf("_v", true), true), arguments(mapOf("_v", false), false), arguments(mapOf("value", "yes"), true), arguments(mapOf("value", "no"), false), arguments(mapOf("value", "1"), true), arguments(mapOf("value", "0"), false), arguments(mapOf("value", 1), true), arguments(mapOf("value", 0), false), arguments(mapOf("value", "2"), true), arguments(mapOf("value", "0"), false), arguments(mapOf("value", null), null), // Map key precedence
        arguments(mapOf("value", true, "_v", false), true), arguments(mapOf("_v", true, "value", false), false), arguments(mapOf("unknown", false, "_v", true), true), // Atomic and wrapper types
        arguments(new AtomicBoolean(true), true), arguments(new AtomicInteger(0), false), arguments(new AtomicLong(5L), true), // Unsupported map – no recognised keys
        arguments(mapOf("unknown", true), null));
    }

    @Test
    void toBoolean_givenBooleanTrue_returnsTrue() {
        Boolean result = MapConversions.toBoolean(Boolean.TRUE, converter);
        assertTrue(result);
    }

    @Test
    void toBoolean_givenBooleanFalse_returnsFalse() {
        Boolean result = MapConversions.toBoolean(Boolean.FALSE, converter);
        assertFalse(result);
    }

    @Test
    void toBoolean_givenStringTrue_returnsTrue() {
        Boolean result = MapConversions.toBoolean("true", converter);
        assertTrue(result);
    }

    @Test
    void toBoolean_givenStringFalse_returnsFalse() {
        Boolean result = MapConversions.toBoolean("false", converter);
        assertFalse(result);
    }

    @Test
    void toBoolean_givenMapWithValueTrue_returnsTrue() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", true);
        Boolean result = MapConversions.toBoolean(map, converter);
        assertTrue(result);
    }

    @Test
    void toBoolean_givenMapWithValueStringTrue_returnsTrue() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "true");
        Boolean result = MapConversions.toBoolean(map, converter);
        assertTrue(result);
    }

    @Test
    void toBoolean_givenNull_returnsNull() {
        Boolean result = MapConversions.toBoolean(null, converter);
        assertNull(result);
    }

    @Test
    void toBoolean_givenUnsupportedType_returnsNull() {
        // An object that the Converter does not know how to turn into Boolean
        Object unsupported = new Object();
        Boolean result = MapConversions.toBoolean(unsupported, converter);
        assertNull(result);
    }

    @ParameterizedTest(name = "{index}: toBoolean({0}) => {1}")
    @MethodSource("provideNormalCases")
    void toBoolean_normalCases(Object from, Boolean expected) {
        Boolean result = MapConversions.toBoolean(from, converter);
        assertEquals(expected, result);
    }

    /**
     * Helper to build a {@link HashMap} from an even number of arguments.
     * Example: mapOf("value", true, "_v", false)
     */
    @SafeVarargs
    private static Map<String, Object> mapOf(Object... kv) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put(String.valueOf(kv[i]), kv[i + 1]);
        }
        return map;
    }

    @Test
    void toBoolean_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toBoolean(true, null));
    }

    @Test
    void toBoolean_converterThrows_IllegalStateExceptionPropagates() {
        // A mock Converter that throws IllegalStateException for any conversion request.
        Converter throwingConverter = Mockito.mock(Converter.class);
        Mockito.when(throwingConverter.convert(Mockito.any(), Mockito.any())).thenThrow(new IllegalStateException("forced failure"));
        assertThrows(IllegalStateException.class, () -> MapConversions.toBoolean("yes", throwingConverter));
    }

    @Test
    void toBoolean_nonMapSource_throwsClassCastException() {
        List<Object> list = Arrays.asList("value", true);
        assertThrows(ClassCastException.class, () -> MapConversions.toBoolean(list, converter));
    }

    @Test
    void toBoolean_mapWithUnparsableNumber_throwsNumberFormatException() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "not-a-number");
        assertThrows(NumberFormatException.class, () -> MapConversions.toBoolean(map, converter));
    }
}
