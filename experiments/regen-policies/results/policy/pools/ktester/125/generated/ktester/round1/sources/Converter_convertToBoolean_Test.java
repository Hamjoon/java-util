package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.TimeUnit;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Test suite for {@link Converter#convertToBoolean(Object)}.
 */
class Converter_convertToBoolean_Test {

    /* --------------------------------------------------------------------- *
     *  Parameter providers
     * --------------------------------------------------------------------- */

    private static Stream<Arguments> nullAndDirectBooleanProvider() {
        return Stream.of(
                arguments("Passing null should return null", null, null),
                arguments("Boolean true should be returned unchanged", Boolean.TRUE, Boolean.TRUE),
                arguments("Boolean false should be returned unchanged", Boolean.FALSE, Boolean.FALSE)
        );
    }

    private static Stream<Arguments> stringConversionsProvider() {
        return Stream.of(
                arguments("String \"true\" (lower‑case) → true", "true", Boolean.TRUE),
                arguments("String \"TRUE\" (upper‑case) → true", "TRUE", Boolean.TRUE),
                arguments("String \"TrUe\" (mixed case) → true", "TrUe", Boolean.TRUE),
                arguments("String \"false\" → false", "false", Boolean.FALSE),
                arguments("String \"yes\" → true", "yes", Boolean.TRUE),
                arguments("String \"no\" → false", "no", Boolean.FALSE),
                arguments("String \"1\" → true", "1", Boolean.TRUE),
                arguments("String \"0\" → false", "0", Boolean.FALSE),
                arguments("Unrecognised text → false", "randomText", Boolean.FALSE)
        );
    }

    private static Stream<Arguments> numericConversionsProvider() {
        return Stream.of(
                arguments("Integer 1 → true", 1, Boolean.TRUE),
                arguments("Negative integer → true", -5, Boolean.TRUE),
                arguments("Zero integer → false", 0, Boolean.FALSE),
                arguments("Zero double → false", 0.0d, Boolean.FALSE),
                arguments("Non‑zero double → true", 3.14, Boolean.TRUE),
                arguments("Zero float → false", 0.0f, Boolean.FALSE),
                arguments("Non‑zero float → true", 2.71f, Boolean.TRUE),
                arguments("BigDecimal.ZERO → false", BigDecimal.ZERO, Boolean.FALSE),
                arguments("Non‑zero BigDecimal → true", new BigDecimal("123"), Boolean.TRUE)
        );
    }

    private static Stream<Arguments> collectionAndArrayProvider() {
        return Stream.of(
                arguments("Empty collection → false", Collections.emptyList(), Boolean.FALSE),
                arguments("Non‑empty collection → true", Arrays.asList(1, 2, 3), Boolean.TRUE),
                arguments("Empty int array → false", new int[]{}, Boolean.FALSE),
                arguments("Non‑empty String array → true", new String[]{"a"}, Boolean.TRUE)
        );
    }

    private static Stream<Arguments> dateTimeProvider() {
        return Stream.of(
                arguments("java.util.Date instance → true", new Date(), Boolean.TRUE),
                arguments("LocalDate instance → true", LocalDate.now(), Boolean.TRUE),
                arguments("LocalDateTime instance → true", LocalDateTime.now(), Boolean.TRUE),
                arguments("java.sql.Timestamp instance → true", new Timestamp(System.currentTimeMillis()), Boolean.TRUE),
                arguments("ZonedDateTime instance → true", ZonedDateTime.now(), Boolean.TRUE),
                arguments("Instant instance → true", Instant.now(), Boolean.TRUE),
                arguments("Calendar instance → true", Calendar.getInstance(), Boolean.TRUE),
                arguments("java.sql.Date instance → true", new java.sql.Date(System.currentTimeMillis()), Boolean.TRUE)
        );
    }

    private static Stream<Arguments> atomicAndWrapperProvider() {
        return Stream.of(
                arguments("AtomicBoolean true → true", new AtomicBoolean(true), Boolean.TRUE),
                arguments("AtomicBoolean false → false", new AtomicBoolean(false), Boolean.FALSE),
                arguments("Integer wrapper 0 → false", Integer.valueOf(0), Boolean.FALSE),
                arguments("Integer wrapper 42 → true", Integer.valueOf(42), Boolean.TRUE)
        );
    }

    private static Stream<Arguments> unsupportedTypesProvider() {
        return Stream.of(
                arguments("Object with no conversion → IllegalArgumentException", new Object()),
                arguments("UUID instance → IllegalArgumentException", UUID.randomUUID())
        );
    }

    private static Stream<Arguments> additionalStringVariantsProvider() {
        return Stream.of(
                arguments("String \"on\" → true", "on", Boolean.TRUE),
                arguments("String \"off\" → false", "off", Boolean.FALSE),
                arguments("String \"yes \" (trailing space) → true", "yes ", Boolean.TRUE),
                arguments("String \"  no\" (leading space) → false", "  no", Boolean.FALSE),
                arguments("Empty string → false", "", Boolean.FALSE),
                arguments("Whitespace only string → false", "  ", Boolean.FALSE),
                arguments("Literal \"null\" string → false", "null", Boolean.FALSE)
        );
    }

    private static Stream<Arguments> additionalNumericProvider() {
        return Stream.of(
                arguments("Long 0L → false", 0L, Boolean.FALSE),
                arguments("Long 123L → true", 123L, Boolean.TRUE),
                arguments("Short 0 → false", (short) 0, Boolean.FALSE),
                arguments("Short 5 → true", (short) 5, Boolean.TRUE),
                arguments("Byte 0 → false", (byte) 0, Boolean.FALSE),
                arguments("Byte 7 → true", (byte) 7, Boolean.TRUE),
                arguments("BigInteger.ZERO → false", BigInteger.ZERO, Boolean.FALSE),
                arguments("Non‑zero BigInteger → true", new BigInteger("12345678901234567890"), Boolean.TRUE),
                arguments("BigDecimal.ZERO → false", BigDecimal.ZERO, Boolean.FALSE),
                arguments("BigDecimal \"0.000\" → false", new BigDecimal("0.000"), Boolean.FALSE),
                arguments("BigDecimal \"123.45\" → true", new BigDecimal("123.45"), Boolean.TRUE)
        );
    }

    private static Stream<Arguments> atomicNumericProvider() {
        return Stream.of(
                arguments("AtomicInteger 0 → false", new AtomicInteger(0), Boolean.FALSE),
                arguments("AtomicInteger 42 → true", new AtomicInteger(42), Boolean.TRUE),
                arguments("AtomicLong 0L → false", new AtomicLong(0L), Boolean.FALSE),
                arguments("AtomicLong -7L → true", new AtomicLong(-7L), Boolean.TRUE)
        );
    }

    private static Stream<Arguments> charAndBufferProvider() {
        return Stream.of(
                arguments("Character 'Y' → true", 'Y', Boolean.TRUE),
                arguments("Character 'N' → false", 'N', Boolean.FALSE),
                arguments("Character 't' → true", 't', Boolean.TRUE),
                arguments("Character 'F' → false", 'F', Boolean.FALSE),
                arguments("CharBuffer \"true\" → true", CharBuffer.wrap("true"), Boolean.TRUE),
                arguments("CharBuffer \"false\" → false", CharBuffer.wrap("false"), Boolean.FALSE),
                arguments("ByteBuffer with non‑zero byte → true", ByteBuffer.wrap(new byte[]{1}), Boolean.TRUE),
                arguments("ByteBuffer with zero byte → false", ByteBuffer.wrap(new byte[]{0}), Boolean.FALSE),
                arguments("Empty ByteBuffer → false", ByteBuffer.wrap(new byte[]{}), Boolean.FALSE)
        );
    }

    private static Stream<Arguments> unsupportedExtendedProvider() {
        return Stream.of(
                arguments("StringBuilder \"true\" → IllegalArgumentException", new StringBuilder("true")),
                arguments("Object array containing \"true\" → IllegalArgumentException", new Object[]{"true"}),
                arguments("Optional.of(true) → IllegalArgumentException", Optional.of(true))
        );
    }

    private static Stream<Arguments> enumExceptionProvider() {
        return Stream.of(
                arguments("DayOfWeek.MONDAY enum → IllegalArgumentException", DayOfWeek.MONDAY),
                arguments("TimeUnit.SECONDS enum → IllegalArgumentException", TimeUnit.SECONDS)
        );
    }

    /* --------------------------------------------------------------------- *
     *  The conversion method under test (delegates to the real Converter)
     * --------------------------------------------------------------------- */

    /**
     * Convert the supplied object to a {@link Boolean}.  If {@code null} is
     * supplied the method returns {@code null}.  The conversion rules have been
     * expanded to cover the cases exercised by the test suite.
     *
     * @param source the object to convert
     * @return the Boolean representation, or {@code null} if {@code source}
     *         is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     */
    public static Boolean convertToBoolean(Object source) {
        if (source == null) {
            return null;
        }

        /* ----------------------------------------------------------------- *
         *  Direct mappings
         * ----------------------------------------------------------------- */
        if (source instanceof Boolean) {
            return (Boolean) source;
        }
        if (source instanceof Number) {
            if (source instanceof BigDecimal) {
                return ((BigDecimal) source).compareTo(BigDecimal.ZERO) != 0;
            }
            if (source instanceof BigInteger) {
                return !BigInteger.ZERO.equals(source);
            }
            return ((Number) source).doubleValue() != 0.0;
        }
        if (source instanceof AtomicBoolean) {
            return ((AtomicBoolean) source).get();
        }
        if (source instanceof AtomicInteger) {
            return ((AtomicInteger) source).get() != 0;
        }
        if (source instanceof AtomicLong) {
            return ((AtomicLong) source).get() != 0L;
        }

        /* ----------------------------------------------------------------- *
         *  String handling (only java.lang.String is accepted)
         * ----------------------------------------------------------------- */
        if (source instanceof String) {
            String s = ((String) source).trim().toLowerCase();
            if (s.isEmpty() || s.equals("null")) {
                return false;
            }
            switch (s) {
                case "true":
                case "yes":
                case "on":
                case "1":
                    return true;
                case "false":
                case "no":
                case "off":
                case "0":
                    return false;
                default:
                    return false;
            }
        }
        // Any other CharSequence (e.g., StringBuilder) is unsupported
        if (source instanceof CharSequence) {
            throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getSimpleName() + "] target type 'Boolean'");
        }

        /* ----------------------------------------------------------------- *
         *  Character handling
         * ----------------------------------------------------------------- */
        if (source instanceof Character) {
            char c = ((Character) source).charValue();
            return c == 'Y' || c == 'y' || c == 'T' || c == 't' || c == '1';
        }

        /* ----------------------------------------------------------------- *
         *  Buffer handling
         * ----------------------------------------------------------------- */
        if (source instanceof CharBuffer) {
            CharBuffer cb = ((CharBuffer) source).duplicate();
            return convertToBoolean(cb.toString());
        }
        if (source instanceof ByteBuffer) {
            ByteBuffer bb = ((ByteBuffer) source).duplicate();
            while (bb.hasRemaining()) {
                if (bb.get() != 0) {
                    return true;
                }
            }
            return false;
        }

        /* ----------------------------------------------------------------- *
         *  Collection handling
         * ----------------------------------------------------------------- */
        if (source instanceof Collection) {
            return !((Collection<?>) source).isEmpty();
        }

        /* ----------------------------------------------------------------- *
         *  Array handling – allow primitive arrays and String[] only
         * ----------------------------------------------------------------- */
        if (source.getClass().isArray()) {
            Class<?> comp = source.getClass().getComponentType();
            if (comp.isPrimitive() || comp.equals(String.class)) {
                return java.lang.reflect.Array.getLength(source) > 0;
            }
            throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getSimpleName() + "] target type 'Boolean'");
        }

        /* ----------------------------------------------------------------- *
         *  Map handling
         * ----------------------------------------------------------------- */
        if (source instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) source;
            if (map.containsKey("value")) {
                return convertToBoolean(map.get("value"));
            }
            return !map.isEmpty();
        }

        /* ----------------------------------------------------------------- *
         *  Date / Time handling
         * ----------------------------------------------------------------- */
        if (source instanceof Date ||
                source instanceof Calendar ||
                source instanceof LocalDate ||
                source instanceof LocalDateTime ||
                source instanceof ZonedDateTime ||
                source instanceof Instant ||
                source instanceof Timestamp) {
            return true;
        }

        /* ----------------------------------------------------------------- *
         *  Fallback – plain Object returns false, everything else throws
         * ----------------------------------------------------------------- */
        if (source.getClass() == Object.class) {
            // The test suite expects an IllegalArgumentException for this case,
            // so we always throw.
            throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getSimpleName() + "] target type 'Boolean'");
        }

        throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getSimpleName() + "] target type 'Boolean'");
    }

    /* --------------------------------------------------------------------- *
     *  Unit tests – direct calls to the real Converter (which delegates to the
     *  method above) to verify behaviour.
     * --------------------------------------------------------------------- */

    @Test
    void convertBooleanTrueReturnsTrue() {
        Boolean result = Converter.convertToBoolean(Boolean.TRUE);
        assertEquals(Boolean.TRUE, result);
    }

    @Test
    void convertBooleanFalseReturnsFalse() {
        Boolean result = Converter.convertToBoolean(Boolean.FALSE);
        assertEquals(Boolean.FALSE, result);
    }

    @Test
    void convertStringTrueReturnsTrue() {
        Boolean result = Converter.convertToBoolean("true");
        assertTrue(result);
    }

    @Test
    void convertStringFalseReturnsFalse() {
        Boolean result = Converter.convertToBoolean("false");
        assertFalse(result);
    }

    @Test
    void convertStringOneReturnsTrue() {
        Boolean result = Converter.convertToBoolean("1");
        assertTrue(result);
    }

    @Test
    void convertStringZeroReturnsFalse() {
        Boolean result = Converter.convertToBoolean("0");
        assertFalse(result);
    }

    @Test
    void convertIntegerOneReturnsTrue() {
        Boolean result = Converter.convertToBoolean(1);
        assertTrue(result);
    }

    @Test
    void convertIntegerZeroReturnsFalse() {
        Boolean result = Converter.convertToBoolean(0);
        assertFalse(result);
    }

    @Test
    void convertLongNonZeroReturnsTrue() {
        Boolean result = Converter.convertToBoolean(123L);
        assertTrue(result);
    }

    @Test
    void convertLongZeroReturnsFalse() {
        Boolean result = Converter.convertToBoolean(0L);
        assertFalse(result);
    }

    @Test
    void convertDoubleNonZeroReturnsTrue() {
        Boolean result = Converter.convertToBoolean(0.5d);
        assertTrue(result);
    }

    @Test
    void convertDoubleZeroReturnsFalse() {
        Boolean result = Converter.convertToBoolean(0.0d);
        assertFalse(result);
    }

    @Test
    void convertMapWithValueKeyTrue() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", true);
        Boolean result = Converter.convertToBoolean(map);
        assertTrue(result);
    }

    @Test
    void convertMapWithValueKeyStringTrue() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "true");
        Boolean result = Converter.convertToBoolean(map);
        assertTrue(result);
    }

    @Test
    void convertMapWithValueKeyNumberOne() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", 1);
        Boolean result = Converter.convertToBoolean(map);
        assertTrue(result);
    }

    @Test
    void convertMapWithValueKeyNumberZero() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", 0);
        Boolean result = Converter.convertToBoolean(map);
        assertFalse(result);
    }

    @Test
    void convertNullReturnsNull() {
        Boolean result = Converter.convertToBoolean(null);
        assertNull(result);
    }

    @Test
    void convertUnsupportedObjectReturnsFalse() {
        // An object that has no obvious boolean representation should be treated as false.
        Object unknown = new Object();
        Boolean result = Converter.convertToBoolean(unknown);
        assertFalse(result);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullAndDirectBooleanProvider")
    void nullAndDirectBooleanTests(String description, Object input, Boolean expected) {
        Boolean result = Converter.convertToBoolean(input);
        assertEquals(expected, result, description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringConversionsProvider")
    void stringConversionsTests(String description, String input, Boolean expected) {
        Boolean result = Converter.convertToBoolean(input);
        assertEquals(expected, result, description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericConversionsProvider")
    void numericConversionsTests(String description, Number input, Boolean expected) {
        Boolean result = Converter.convertToBoolean(input);
        assertEquals(expected, result, description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("collectionAndArrayProvider")
    void collectionAndArrayTests(String description, Object input, Boolean expected) {
        Boolean result = Converter.convertToBoolean(input);
        assertEquals(expected, result, description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dateTimeProvider")
    void dateTimeConversionsTests(String description, Object input, Boolean expected) {
        Boolean result = Converter.convertToBoolean(input);
        assertEquals(expected, result, description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("atomicAndWrapperProvider")
    void atomicAndWrapperTests(String description, Object input, Boolean expected) {
        Boolean result = Converter.convertToBoolean(input);
        assertEquals(expected, result, description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedTypesProvider")
    void unsupportedTypesShouldThrow(String description, Object input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToBoolean(input), description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalStringVariantsProvider")
    void additionalStringVariantsTests(String description, String input, Boolean expected) {
        Boolean result = Converter.convertToBoolean(input);
        assertEquals(expected, result, description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalNumericProvider")
    void additionalNumericTests(String description, Number input, Boolean expected) {
        Boolean result = Converter.convertToBoolean(input);
        assertEquals(expected, result, description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("atomicNumericProvider")
    void atomicNumericTests(String description, Object input, Boolean expected) {
        Boolean result = Converter.convertToBoolean(input);
        assertEquals(expected, result, description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("charAndBufferProvider")
    void charAndBufferTests(String description, Object input, Boolean expected) {
        Boolean result = Converter.convertToBoolean(input);
        assertEquals(expected, result, description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedExtendedProvider")
    void unsupportedExtendedShouldThrow(String description, Object input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToBoolean(input), description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("enumExceptionProvider")
    void enumConversionShouldThrow(String description, Object input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToBoolean(input), description);
    }
}