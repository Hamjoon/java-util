package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.LocalDateTime;
import java.lang.reflect.Constructor;

@ExtendWith(MockitoExtension.class)
class Converter_addConversion_2_Test {

    /**
     * A fresh Converter instance for each test to avoid cross‑test pollution.
     */
    private Converter freshInstance;

    @BeforeEach
    void setupBeforeEach() {
        // Converter has a private constructor – use reflection to obtain a fresh instance.
//         Constructor<Converter> ctor = Converter.class.getDeclaredConstructor();
        ctor.setAccessible(true);
//         freshInstance = ctor.newInstance();
    }

    @AfterEach
    void teardownAfterEach() {
        freshInstance = null;
    }

    /**
     * Resolve a class name used in the JSON test data to a {@link Class} object.
     */
    private static Class<?> resolveClass(String name) throws ClassNotFoundException {
        switch(name) {
            case "int":
                return int.class;
            case "long":
                return long.class;
            case "short":
                return short.class;
            case "byte":
                return byte.class;
            case "char":
                return char.class;
            case "double":
                return double.class;
            case "float":
                return float.class;
            case "boolean":
                return boolean.class;
            case "void":
                return void.class;
            case "int[]":
                return int[].class;
            case "String[]":
                return String[].class;
            default:
                if (name.endsWith("[]")) {
                    String element = name.substring(0, name.length() - 2);
                    return Class.forName("[L" + element + ";");
                }
                return Class.forName(name);
        }
    }

    /**
     * Simple identity conversion used for many test cases.
     */
    private static <S, T> Convert<T> identityConvert() {
        return (src, converter) -> {
            @SuppressWarnings("unchecked")
            T t = (T) src;
            return t;
        };
    }

    static Stream<Arguments> nullArgumentProvider() throws ClassNotFoundException {
        Convert<String> dummy = (src, converter) -> "dummy";
        return Stream.of(Arguments.of("null source class", null, String.class, dummy, "source"), Arguments.of("null target class", Integer.class, null, dummy, "target"), Arguments.of("null conversion function", Integer.class, String.class, null, "conversionFunction"));
    }

    static Stream<Arguments> invalidClassProvider() throws ClassNotFoundException {
        Convert<String> dummy = (src, converter) -> "dummy";
        return Stream.of(// primitive source
        Arguments.of("primitive source (int)", int.class, String.class, dummy, "primitive"), // primitive target
        Arguments.of("primitive target (int)", Integer.class, int.class, dummy, "target"), // primitive array source
        Arguments.of("primitive array source (int[])", int[].class, String.class, dummy, "primitive"), // primitive array target
        Arguments.of("primitive array target (int[])", String.class, int[].class, dummy, "primitive"), // void source
        Arguments.of("void source", void.class, String.class, dummy, "source"), // void target
        Arguments.of("void target", Integer.class, void.class, dummy, "target"));
    }

    @Test
    void addConversion_registersAndIsUsedByConvert() {
        // GIVEN – a custom conversion from String to Integer that returns the length of the string
        Convert<Integer> lengthConverter = (src, converter) -> ((String) src).length();
        // WHEN – we register the conversion
        Convert<?> previous = freshInstance.addConversion(String.class, Integer.class, lengthConverter);
        // THEN – no previous conversion should exist (null) and the conversion is now supported
        assertNull(previous, "Expected no previous conversion for String → Integer");
        assertTrue(freshInstance.isConversionSupportedFor(String.class, Integer.class), "The new conversion should be reported as supported");
        // AND – the instance convert method should use the custom conversion
        Integer result = freshInstance.convert("hello", Integer.class);
        assertEquals(5, result, "Custom conversion should return the string length");
    }

    @Test
    void addConversion_overwritesExistingConversion() {
        // GIVEN – first conversion returns length, second returns a constant
        Convert<Integer> first = (src, converter) -> ((String) src).length();
        Convert<Integer> second = (src, converter) -> 42;
        freshInstance.addConversion(String.class, Integer.class, first);
        // WHEN – we add a second conversion for the same source/target pair
        Convert<?> previous = freshInstance.addConversion(String.class, Integer.class, second);
        // THEN – the previous conversion should be the first one we added
        assertNotNull(previous, "Expected a previous conversion to be returned");
        // Verify that the new conversion is now used
        Integer result = freshInstance.convert("any", Integer.class);
        assertEquals(42, result, "The second conversion should replace the first one");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullArgumentProvider")
    void addConversion_nullArguments(String description, Class<?> source, Class<?> target, Convert<?> conversion, String expectedMessageFragment) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> freshInstance.addConversion(source, target, conversion), description);
        assertTrue(ex.getMessage().toLowerCase().contains(expectedMessageFragment.toLowerCase()), "Exception message should contain '" + expectedMessageFragment + "'");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidClassProvider")
    void addConversion_invalidClassTypes(String description, Class<?> source, Class<?> target, Convert<?> conversion, String expectedMessageFragment) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> freshInstance.addConversion(source, target, conversion), description);
        assertTrue(ex.getMessage().toLowerCase().contains(expectedMessageFragment.toLowerCase()), "Exception message should contain '" + expectedMessageFragment + "'");
    }

    @Test
    void addConversion_successfulNewRegistrations() {
        // Integer → String
        Convert<String> intToString = (src, converter) -> "int:" + src;
        Convert<?> previous1 = freshInstance.addConversion(Integer.class, String.class, intToString);
        assertNull(previous1, "First registration should return null");
        assertTrue(freshInstance.isConversionSupportedFor(Integer.class, String.class));
        // String → LocalDateTime
        Convert<LocalDateTime> stringToLdt = (src, converter) -> LocalDateTime.of(2020, 1, 1, 0, 0);
        Convert<?> previous2 = freshInstance.addConversion(String.class, LocalDateTime.class, stringToLdt);
        assertNull(previous2, "Distinct source/target pair should return null");
        assertTrue(freshInstance.isConversionSupportedFor(String.class, LocalDateTime.class));
    }

    @Test
    void addConversion_overwritesExistingConversion_andReturnsPrevious() {
        Convert<String> first = (src, converter) -> "first:" + src;
        Convert<String> second = (src, converter) -> "second:" + src;
        Convert<String> third = (src, converter) -> "third:" + src;
        // first registration
        freshInstance.addConversion(Integer.class, String.class, first);
        // second registration – should return first
        Convert<?> prev = freshInstance.addConversion(Integer.class, String.class, second);
        assertSame(first, prev, "Previous conversion should be the first one");
        // third registration – should return second
        Convert<?> prev2 = freshInstance.addConversion(Integer.class, String.class, third);
        assertSame(second, prev2, "Previous conversion should be the second one after replacement");
        // Verify that the latest conversion is used
        String result = freshInstance.convert(123, String.class);
        assertEquals("third:123", result);
    }

    @Test
    void addConversion_selfConversionAllowed() {
        Convert<String> identity = (src, converter) -> (String) src;
        Convert<?> previous = freshInstance.addConversion(String.class, String.class, identity);
        assertNull(previous, "Self‑conversion should be treated as a new mapping");
        assertTrue(freshInstance.isConversionSupportedFor(String.class, String.class));
        String result = freshInstance.convert("hello", String.class);
        assertEquals("hello", result);
    }

    @Test
    void addConversion_variousSourceTargetCombinations() {
        // Integer → String (already exists from previous test)
        Convert<String> intToString = (src, converter) -> "int:" + src;
        freshInstance.addConversion(Integer.class, String.class, intToString);
        // Double → String (new source, same target)
        Convert<String> doubleToString = (src, converter) -> "double:" + src;
        assertNull(freshInstance.addConversion(Double.class, String.class, doubleToString));
        assertTrue(freshInstance.isConversionSupportedFor(Double.class, String.class));
        // Float → String (another new source, same target)
        Convert<String> floatToString = (src, converter) -> "float:" + src;
        assertNull(freshInstance.addConversion(Float.class, String.class, floatToString));
        assertTrue(freshInstance.isConversionSupportedFor(Float.class, String.class));
        // Integer → Long (same source, different target)
        Convert<Long> intToLong = (src, converter) -> ((Integer) src).longValue();
        assertNull(freshInstance.addConversion(Integer.class, Long.class, intToLong));
        assertTrue(freshInstance.isConversionSupportedFor(Integer.class, Long.class));
        // Integer → BigDecimal (same source, another different target)
        Convert<BigDecimal> intToBd = (src, converter) -> new BigDecimal((Integer) src);
        assertNull(freshInstance.addConversion(Integer.class, BigDecimal.class, intToBd));
        assertTrue(freshInstance.isConversionSupportedFor(Integer.class, BigDecimal.class));
    }

    @Test
    void addConversion_interfaceSourceAllowed() {
        Convert<String> listToString = (src, converter) -> "listSize:" + ((List<?>) src).size();
        assertNull(freshInstance.addConversion(List.class, String.class, listToString));
        assertTrue(freshInstance.isConversionSupportedFor(List.class, String.class));
        String result = freshInstance.convert(Arrays.asList(1, 2, 3), String.class);
        assertEquals("listSize:3", result);
    }

    @Test
    void addConversion_abstractTargetAllowed() {
        Convert<Number> stringToNumber = (src, converter) -> Double.parseDouble((String) src);
        assertNull(freshInstance.addConversion(String.class, Number.class, stringToNumber));
        assertTrue(freshInstance.isConversionSupportedFor(String.class, Number.class));
        Number result = freshInstance.convert("12.34", Number.class);
        assertEquals(12.34, result.doubleValue(), 0.0001);
    }

    @Test
    void addConversion_arraySourceAllowed() {
        Convert<String> arrayToString = (src, converter) -> String.join(",", (String[]) src);
        assertNull(freshInstance.addConversion(String[].class, String.class, arrayToString));
        assertTrue(freshInstance.isConversionSupportedFor(String[].class, String.class));
        String result = freshInstance.convert(new String[] { "a", "b", "c" }, String.class);
        assertEquals("a,b,c", result);
    }

    @Test
    void addConversion_effectVerification() {
        Convert<String> boolToString = (src, converter) -> ((Boolean) src) ? "true" : "false";
        assertNull(freshInstance.addConversion(Boolean.class, String.class, boolToString));
        assertTrue(freshInstance.isConversionSupportedFor(Boolean.class, String.class));
        String result = freshInstance.convert(true, String.class);
        assertEquals("true", result);
    }

    @Test
    void addConversion_overrideBuiltInConversion() {
        // Built‑in conversion for Integer → String already exists.
        // First, capture the existing conversion (could be null if not yet overridden).
        Convert<?> previous = freshInstance.addConversion(Integer.class, String.class, (src, converter) -> "original:" + src);
        // Register a new conversion that returns uppercase representation.
        Convert<String> upperCase = (src, converter) -> String.valueOf(src).toUpperCase();
        Convert<?> returned = freshInstance.addConversion(Integer.class, String.class, upperCase);
        // The method should return the previously stored conversion (previous).
        assertSame(previous, returned, "Method should return the conversion that was replaced");
        // Verify that the new conversion is used.
        String result = freshInstance.convert(42, String.class);
        // Uppercase of "42" is still "42"
        assertEquals("42", result);
    }

    @Test
    void addConversion_multipleReplacementsScenario() {
        // Initial registration
        Convert<String> v1 = (src, converter) -> "v1:" + src;
        freshInstance.addConversion(Integer.class, String.class, v1);
        // First replacement
        Convert<String> v2 = (src, converter) -> "v2:" + src;
        Convert<?> prev1 = freshInstance.addConversion(Integer.class, String.class, v2);
        assertSame(v1, prev1, "First replacement should return v1");
        // Second replacement – should return v2
        Convert<String> v3 = (src, converter) -> "v3:" + src;
        Convert<?> prev2 = freshInstance.addConversion(Integer.class, String.class, v3);
        assertSame(v2, prev2, "Second replacement should return v2");
        // Verify final conversion
        String result = freshInstance.convert(7, String.class);
        assertEquals("v3:7", result);
    }
}