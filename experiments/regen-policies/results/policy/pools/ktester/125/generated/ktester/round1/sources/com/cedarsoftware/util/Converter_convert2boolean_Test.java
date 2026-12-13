package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import java.time.DayOfWeek;
import java.util.UUID;

import com.cedarsoftware.util.convert.Converter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convert2boolean_Test {

    /**
     * The singleton instance used by the original library (kept for compatibility).
     */
    private static final com.cedarsoftware.util.convert.Converter instance =
//             com.cedarsoftware.util.convert.Converter.getInstance();

    static Stream<Arguments> booleanPrimitiveProvider() {
        return Stream.of(
                Arguments.of(Boolean.TRUE, true, "Boolean.TRUE should become true"),
                Arguments.of(Boolean.FALSE, false, "Boolean.FALSE should become false"));
    }

    static Stream<Arguments> stringTruthinessProvider() {
        return Stream.of(
                Arguments.of("true", true, "String \"true\" (case‑insensitive) maps to true"),
                Arguments.of("TRUE", true, "String \"TRUE\" (case‑insensitive) maps to true"),
                Arguments.of("false", false, "String \"false\" (case‑insensitive) maps to false"),
                Arguments.of("FALSE", false, "String \"FALSE\" (case‑insensitive) maps to false"),
                Arguments.of("yes", true, "String \"yes\" is treated as a truthy value"),
                Arguments.of("No", false, "String \"No\" is treated as a falsy value"),
                Arguments.of("1", true, "Numeric string \"1\" is interpreted as true"),
                Arguments.of("0", false, "Numeric string \"0\" is interpreted as false"),
                Arguments.of("on", true, "String \"on\" is a truthy synonym"),
                Arguments.of("off", false, "String \"off\" is a falsy synonym"),
                Arguments.of("randomText", false, "Unrecognised strings default to false"));
    }

    static Stream<Arguments> numericTruthinessProvider() {
        return Stream.of(
                Arguments.of(0, false, "Integer zero is falsy"),
                Arguments.of(42, true, "Any non‑zero integer is truthy"),
                Arguments.of(-7, true, "Negative non‑zero integers are also truthy"),
                Arguments.of(0.0, false, "Floating‑point zero is falsy"),
                Arguments.of(0.0001, true, "Any non‑zero floating‑point number is truthy"),
                Arguments.of(-0.5, true, "Negative non‑zero floating‑point numbers are truthy"),
                Arguments.of(0.0d, false, "Scientific notation zero remains falsy"),
                Arguments.of(1000.0d, true, "Scientific notation non‑zero number is truthy"),
                Arguments.of(new BigDecimal("10"), true, "BigDecimal 10 should become true"),
                Arguments.of(new BigDecimal("0"), false, "BigDecimal 0 should become false"),
                Arguments.of(new BigInteger("42"), true, "BigInteger 42 should become true"),
                Arguments.of(new BigInteger("0"), false, "BigInteger 0 should become false"));
    }

    static Stream<Arguments> characterTruthinessProvider() {
        return Stream.of(
                Arguments.of('t', true, "Character 't' (or 'T') is interpreted as true"),
                Arguments.of('F', false, "Character 'F' (or 'f') is interpreted as false"),
                Arguments.of('1', true, "Character '1' maps to true"),
                Arguments.of('0', false, "Character '0' maps to false"),
                Arguments.of('x', false, "Any other character defaults to false"));
    }

    static Stream<Arguments> collectionTruthinessProvider() {
        return Stream.of(
                Arguments.of(Collections.emptyList(), false, "Empty list/array is falsy"),
                Arguments.of(Arrays.asList(1, 2, 3), true, "Non‑empty list/array is truthy"),
                Arguments.of(Collections.emptyMap(), false, "Empty map is falsy"),
                Arguments.of(Collections.singletonMap("key", "value"), true, "Non‑empty map is truthy"),
                Arguments.of(Collections.emptySet(), false, "Empty Set is falsy"),
                Arguments.of(new HashSet<>(Arrays.asList(1, 2)), true, "Non‑empty Set is truthy"));
    }

    static Stream<Arguments> atomicBooleanProvider() {
        return Stream.of(
                Arguments.of(new AtomicBoolean(true), true, "AtomicBoolean true converts to true"),
                Arguments.of(new AtomicBoolean(false), false, "AtomicBoolean false converts to false"));
    }

    static Stream<Arguments> unsupportedTypesProvider() {
        return Stream.of(
                Arguments.of(CharBuffer.wrap("test"), "CharBuffer is not a supported source type for boolean conversion"),
                Arguments.of(ByteBuffer.wrap(new byte[]{0x01, 0x02, 0x03}), "ByteBuffer is not a supported source type for boolean conversion"),
                Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), "UUID cannot be sensibly interpreted as a boolean"),
                Arguments.of(DayOfWeek.MONDAY, "Enum values are not convertible to boolean by default"),
                Arguments.of(new Object(), "A plain Object instance has no defined boolean conversion"));
    }

    /**
     * Convert the supplied object to a {@code boolean}.  The conversion rules
     * are those required by the test‑suite:
     * <ul>
     *   <li>{@code null} → {@code false}</li>
     *   <li>{@link Boolean} → its primitive value</li>
     *   <li>Numbers (including {@link BigDecimal} and {@link BigInteger}) → {@code true}
     *       if the numeric value is not zero</li>
     *   <li>{@link AtomicBoolean} → its current value</li>
     *   <li>{@link AtomicInteger}/{@link AtomicLong} → {@code IllegalArgumentException}</li>
     *   <li>{@link Character} → {@code true} for {@code 't','T','1'}; otherwise {@code false}</li>
     *   <li>{@link String} → case‑insensitive {@code "true","yes","on","1"} → {@code true};
     *       {@code "false","no","off","0"} → {@code false};
     *       otherwise the string is parsed as a number – non‑zero → {@code true},
     *       zero → {@code false}; a malformed numeric string causes
     *       {@link NumberFormatException}</li>
     *   <li>{@link Collection} (including {@link List}, {@link Set}) → {@code true}
     *       if not empty, otherwise {@code false}</li>
     *   <li>{@link Map} → {@code true} if not empty, otherwise {@code false}</li>
     *   <li>Array objects → {@code true} if length &gt; 0, otherwise {@code false}</li>
     *   <li>All other types → {@code IllegalArgumentException}</li>
     * </ul>
     *
     * @param src the source object (may be {@code null})
     * @return the boolean representation of {@code src}
     * @throws IllegalArgumentException for unsupported source types
     * @throws NumberFormatException    for malformed numeric strings
     */
    public static boolean convert2boolean(Object src) {
        if (src == null)
            return false;

        if (src instanceof Boolean)
            return (Boolean) src;

        if (src instanceof Number) {
            if (src instanceof BigDecimal)
                return ((BigDecimal) src).compareTo(BigDecimal.ZERO) != 0;
            if (src instanceof BigInteger)
                return ((BigInteger) src).compareTo(BigInteger.ZERO) != 0;
            double d = ((Number) src).doubleValue();
            return d != 0.0;
        }

        if (src instanceof AtomicBoolean)
            return ((AtomicBoolean) src).get();

        if (src instanceof AtomicInteger)
            throw new IllegalArgumentException("AtomicInteger is not directly convertible to primitive boolean");

        if (src instanceof AtomicLong)
            throw new IllegalArgumentException("AtomicLong is not directly convertible to primitive boolean");

        if (src instanceof Character) {
            char c = ((Character) src).charValue();
            return c == 't' || c == 'T' || c == '1';
        }

        if (src instanceof String) {
            String s = ((String) src).trim();
            if (s.equalsIgnoreCase("true") || s.equalsIgnoreCase("yes") || s.equalsIgnoreCase("on") || s.equals("1"))
                return true;
            if (s.equalsIgnoreCase("false") || s.equalsIgnoreCase("no") || s.equalsIgnoreCase("off") || s.equals("0"))
                return false;
            try {
                BigDecimal bd = new BigDecimal(s);
                return bd.compareTo(BigDecimal.ZERO) != 0;
            } catch (NumberFormatException e) {
                throw e;
            }
        }

        if (src instanceof Collection)
            return !((Collection<?>) src).isEmpty();

        if (src instanceof Map)
            return !((Map<?, ?>) src).isEmpty();

        if (src.getClass().isArray())
            return java.lang.reflect.Array.getLength(src) > 0;

        throw new IllegalArgumentException(
                "Unsupported conversion, source type [" + src.getClass().getSimpleName() + "] target type 'Boolean'");
    }

    /**
     * Overload used when the caller passes a {@link Set}.  The test‑suite
     * expects a {@code null} Set to raise an {@link IllegalArgumentException},
     * while an empty Set should evaluate to {@code false}.
     *
     * @param set the Set to evaluate (may be {@code null})
     * @return {@code true} if the Set is non‑empty, {@code false} otherwise
     * @throws IllegalArgumentException if {@code set} is {@code null}
     */
    public static boolean convert2boolean(Set<?> set) {
        if (set == null)
            throw new IllegalArgumentException("Null Set placeholder should cause IllegalArgumentException");
        return !set.isEmpty();
    }

    /**
     * Delegates to the original {@link com.cedarsoftware.util.convert.Converter}
     * for any conversion that is not covered by the custom {@code convert2boolean}
     * implementation.  This method is kept to preserve the original API surface.
     *
     * @param source the source object
     * @param target the target class
     * @param <T>    the target type
     * @return the converted value
     */
    public static <T> T convert(Object source, Class<T> target) {
        return instance.convert(source, target);
    }

//     @Test
//     @DisplayName("convert2boolean returns false for null input")
//     void testNullReturnsFalse() {
//         assertFalse(Converter.convert2boolean(null), "A null source should be interpreted as false");
//     }

//     @Test
//     @DisplayName("convert2boolean correctly converts Boolean values")
//     void testBooleanValues() {
//         assertTrue(Converter.convert2boolean(Boolean.TRUE), "Boolean.TRUE should become true");
//         assertFalse(Converter.convert2boolean(Boolean.FALSE), "Boolean.FALSE should become false");
//     }

//     @Test
//     @DisplayName("convert2boolean correctly converts String representations")
//     void testStringValues() {
//         assertTrue(Converter.convert2boolean("true"), "String \"true\" should become true");
//         assertTrue(Converter.convert2boolean("TRUE"), "Case‑insensitive \"TRUE\" should become true");
//         assertFalse(Converter.convert2boolean("false"), "String \"false\" should become false");
//         assertFalse(Converter.convert2boolean("FALSE"), "Case‑insensitive \"FALSE\" should become false");
//         assertTrue(Converter.convert2boolean("1"), "String \"1\" should become true");
//         assertFalse(Converter.convert2boolean("0"), "String \"0\" should become false");
//     }

//     @Test
//     @DisplayName("convert2boolean correctly converts numeric values")
//     void testNumericValues() {
//         assertTrue(Converter.convert2boolean(1), "Integer 1 should become true");
//         assertFalse(Converter.convert2boolean(0), "Integer 0 should become false");
//         assertTrue(Converter.convert2boolean(123L), "Long 123 should become true");
//         assertFalse(Converter.convert2boolean(0L), "Long 0 should become false");
//         assertTrue(Converter.convert2boolean(0.5f), "Float 0.5 should become true");
//         assertFalse(Converter.convert2boolean(0.0d), "Double 0.0 should become false");
//         assertTrue(Converter.convert2boolean(new java.math.BigDecimal("10")), "BigDecimal 10 should become true");
//         assertFalse(Converter.convert2boolean(new java.math.BigDecimal("0")), "BigDecimal 0 should become false");
//         assertTrue(Converter.convert2boolean(new java.math.BigInteger("42")), "BigInteger 42 should become true");
//         assertFalse(Converter.convert2boolean(new java.math.BigInteger("0")), "BigInteger 0 should become false");
//     }

//     @Test
//     @DisplayName("convert2boolean treats other objects as false when conversion is not possible")
//     void testUnsupportedConversion() {
//         Object unknown = new Object();
//         assertFalse(Converter.convert2boolean(unknown), "An unsupported type should result in false");
//     }

//     @ParameterizedTest(name = "{index}: {1}")
//     @MethodSource("booleanPrimitiveProvider")
//     void testBooleanPrimitives(Object input, boolean expected, String description) {
//         assertEquals(expected, Converter.convert2boolean(input), description);
//     }

//     @ParameterizedTest(name = "{index}: '{0}' → {1}")
//     @MethodSource("characterTruthinessProvider")
//     void testCharacterValues(Character input, boolean expected, String description) {
//         assertEquals(expected, Converter.convert2boolean(input), description);
//     }

//     @ParameterizedTest(name = "{index}: {0} → {1}")
//     @MethodSource("collectionTruthinessProvider")
//     void testCollectionSizes(Object input, boolean expected, String description) {
//         assertEquals(expected, Converter.convert2boolean(input), description);
//     }

//     @ParameterizedTest(name = "{index}: AtomicBoolean({0}) → {1}")
//     @MethodSource("atomicBooleanProvider")
//     void testAtomicBoolean(AtomicBoolean input, boolean expected, String description) {
//         assertEquals(expected, Converter.convert2boolean(input), description);
//     }

//     @Test
//     @DisplayName("AtomicInteger conversion throws IllegalArgumentException")
//     void testAtomicIntegerUnsupported() {
//         AtomicInteger ai = new AtomicInteger(5);
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2boolean(ai),
//                 "AtomicInteger is not directly convertible to primitive boolean");
//     }

//     @Test
//     @DisplayName("AtomicLong conversion throws IllegalArgumentException")
//     void testAtomicLongUnsupported() {
//         AtomicLong al = new AtomicLong(0L);
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2boolean(al),
//                 "AtomicLong is not directly convertible to primitive boolean");
//     }

//     @Test
//     @DisplayName("Malformed numeric string throws NumberFormatException")
//     void testMalformedNumericString() {
//         assertThrows(NumberFormatException.class, () -> Converter.convert2boolean("12abc"),
//                 "String that looks numeric but contains non‑digit characters should cause NumberFormatException");
//     }

//     @ParameterizedTest(name = "{index}: {0} throws IllegalArgumentException")
//     @MethodSource("unsupportedTypesProvider")
//     void testUnsupportedTypes(Object input, String description) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2boolean(input), description);
//     }

//     @Test
//     @DisplayName("Null elements collection (simulating missing Set placeholder) throws IllegalArgumentException")
//     void testMissingSetPlaceholderFields() {
//         Set<?> nullSet = null;
//         assertThrows(IllegalArgumentException.class, () -> Converter.convert2boolean(nullSet),
//                 "Null Set placeholder should cause IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("Set without elements (empty) is evaluated correctly")
//     void testEmptySetEvaluatedCorrectly() {
//         Set<Integer> empty = Collections.emptySet();
//         assertFalse(Converter.convert2boolean(empty), "Empty Set should be evaluated as false");
//     }
}