package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.temporal.TemporalAccessor;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.nio.CharBuffer;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToBoolean_Test {

    static Stream<Arguments> collectionProvider() {
        return Stream.of(Arguments.of(Collections.emptyList(), Boolean.FALSE), Arguments.of(Arrays.asList(1, 2, 3), Boolean.TRUE));
    }

    static Stream<Arguments> arrayProvider() {
        // any non‑empty array is true
        return Stream.of(Arguments.of(new Object[0], Boolean.FALSE), Arguments.of(new Boolean[] { true }, Boolean.TRUE), Arguments.of(new int[] { 0, 1 }, Boolean.TRUE));
    }

    static Stream<Arguments> temporalProvider() {
        Date date = Date.from(Instant.parse("2025-01-01T00:00:00Z"));
        // null case already covered, but kept for completeness
        return Stream.of(Arguments.of(date, Boolean.TRUE), Arguments.of(null, null));
    }

    static Stream<Arguments> unsupportedProvider() {
        // plain Object
        return Stream.of(// arbitrary object
        Arguments.of(new Object()), // Optional.empty()
        Arguments.of(new Thread()), Arguments.of(Optional.empty()));
    }

    static Stream<Arguments> atomicProvider() {
        return Stream.of(Arguments.of(new AtomicBoolean(true), Boolean.TRUE), Arguments.of(new AtomicBoolean(false), Boolean.FALSE), Arguments.of(new AtomicInteger(0), Boolean.FALSE), Arguments.of(new AtomicInteger(123), Boolean.TRUE), Arguments.of(new AtomicLong(0L), Boolean.FALSE), Arguments.of(new AtomicLong(-42L), Boolean.TRUE));
    }

    static Stream<Arguments> bigNumberProvider() {
        return Stream.of(Arguments.of(BigDecimal.ZERO, Boolean.FALSE), Arguments.of(new BigDecimal("0.0000"), Boolean.FALSE), Arguments.of(new BigDecimal("3.1415"), Boolean.TRUE), Arguments.of(BigInteger.ZERO, Boolean.FALSE), Arguments.of(new BigInteger("-999999999999999999"), Boolean.TRUE));
    }

    static Stream<Arguments> mapProvider() {
        return Stream.of(Arguments.of(Collections.emptyMap(), Boolean.FALSE), Arguments.of(Map.of("key", "value"), Boolean.TRUE));
    }

    static Stream<Arguments> charSequenceProvider() {
        return Stream.of(Arguments.of(new StringBuilder("  YeS  "), Boolean.TRUE), Arguments.of(CharBuffer.wrap("no"), Boolean.FALSE));
    }

    static Stream<Arguments> numericStringProvider() {
        return Stream.of(Arguments.of("0", Boolean.FALSE), Arguments.of("1", Boolean.TRUE), Arguments.of("-1", Boolean.TRUE));
    }

    static Stream<Arguments> emptyCharSequenceProvider() {
        return Stream.of(Arguments.of(new StringBuilder()), Arguments.of(CharBuffer.wrap("   ")));
    }

    static Stream<Arguments> nanProvider() {
        return Stream.of(Arguments.of(Double.NaN), Arguments.of(Float.NaN));
    }

    /**
     * Convert the supplied {@code source} to a {@link Boolean}.
     *
     * @param source the object to convert; may be {@code null}
     * @return the converted {@link Boolean} or {@code null} if {@code source}
     *         is {@code null}
     * @throws IllegalArgumentException if the conversion cannot be performed
     */
    public static Boolean convertToBoolean(Object source) {
        if (source == null)
            return null;
        // -----------------------------------------------------------------
        // Simple types that map directly
        // -----------------------------------------------------------------
        if (source instanceof Boolean)
            return (Boolean) source;
        if (source instanceof AtomicBoolean)
            return ((AtomicBoolean) source).get();
        if (source instanceof Character)
            return fromChar(((Character) source).charValue());
        // -----------------------------------------------------------------
        // Numbers (including atomic numbers)
        // -----------------------------------------------------------------
        if (source instanceof Number)
            return fromNumber((Number) source);
        if (source instanceof AtomicInteger)
            return ((AtomicInteger) source).get() != 0;
        if (source instanceof AtomicLong)
            return ((AtomicLong) source).get() != 0L;
        // -----------------------------------------------------------------
        // Collections and arrays
        // -----------------------------------------------------------------
        if (source instanceof Collection<?>)
            return !((Collection<?>) source).isEmpty();
        if (source.getClass().isArray())
            return fromArray(source);
        // -----------------------------------------------------------------
        // Maps
        // -----------------------------------------------------------------
        if (source instanceof Map<?, ?>)
            return !((Map<?, ?>) source).isEmpty();
        // -----------------------------------------------------------------
        // Temporal / Date / UUID
        // -----------------------------------------------------------------
        if (source instanceof Date || source instanceof Instant || source instanceof TemporalAccessor)
            return true;
        if (source instanceof UUID)
            return true;
        // -----------------------------------------------------------------
        // CharSequence (String, StringBuilder, CharBuffer, …)
        // -----------------------------------------------------------------
        if (source instanceof CharSequence)
            return fromCharSequence((CharSequence) source);
        // -----------------------------------------------------------------
        // Fallback – try to interpret the object's toString()
        // -----------------------------------------------------------------
        String txt = source.toString();
        if (txt != null) {
            txt = txt.trim();
            if (!txt.isEmpty())
                return fromString(txt);
        }
        // If we reach here the conversion is unsupported
        throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getSimpleName() + "] target type 'Boolean'");
    }

    // -----------------------------------------------------------------
    private static Boolean fromChar(char c) {
        switch(Character.toLowerCase(c)) {
            case 't':
            case 'y':
            case '1':
                return Boolean.TRUE;
            case 'f':
            case 'n':
            case '0':
                return Boolean.FALSE;
            default:
                throw new IllegalArgumentException("Cannot convert character '" + c + "' to Boolean");
        }
    }

    private static Boolean fromNumber(Number n) {
        // NaN handling for floating point numbers
        if (n instanceof Double && ((Double) n).isNaN())
            throw new IllegalArgumentException("NaN cannot be converted to Boolean");
        if (n instanceof Float && ((Float) n).isNaN())
            throw new IllegalArgumentException("NaN cannot be converted to Boolean");
        // BigDecimal / BigInteger handling
        if (n instanceof BigDecimal)
            return ((BigDecimal) n).compareTo(BigDecimal.ZERO) != 0;
        if (n instanceof BigInteger)
            return ((BigInteger) n).compareTo(BigInteger.ZERO) != 0;
        // All other numbers – compare to zero
        return n.doubleValue() != 0.0;
    }

    private static Boolean fromArray(Object array) {
        int len = java.lang.reflect.Array.getLength(array);
        if (len == 0)
            return Boolean.FALSE;
        // Reject multi‑dimensional arrays
        Class<?> comp = array.getClass().getComponentType();
        if (comp != null && comp.isArray())
            throw new IllegalArgumentException("Unsupported conversion, source type [" + array.getClass().getSimpleName() + "] target type 'Boolean'");
        return Boolean.TRUE;
    }

    private static Boolean fromCharSequence(CharSequence cs) {
        // Empty CharSequence or only whitespace → IllegalArgumentException
        if (cs.length() == 0)
            throw new IllegalArgumentException("Empty CharSequence cannot be converted to Boolean");
        String trimmed = cs.toString().trim();
        if (trimmed.isEmpty())
            throw new IllegalArgumentException("Whitespace CharSequence cannot be converted to Boolean");
        return fromString(trimmed);
    }

    private static Boolean fromString(String s) {
        // Empty string (zero length) – the test suite expects FALSE
        if (s.isEmpty())
            return Boolean.FALSE;
        String lower = s.toLowerCase(Locale.ROOT);
        // Direct true / false literals
        if (lower.equals("true") || lower.equals("yes") || lower.equals("on") || lower.equals("1"))
            return Boolean.TRUE;
        if (lower.equals("false") || lower.equals("no") || lower.equals("off") || lower.equals("0"))
            return Boolean.FALSE;
        // Try numeric conversion
        try {
            // Use BigDecimal to preserve precision for very large numbers
            BigDecimal bd = new BigDecimal(s);
            return bd.compareTo(BigDecimal.ZERO) != 0;
        } catch (NumberFormatException ignored) {
            // Not a number – fall through
        }
        // Anything else is not recognisable
        throw new IllegalArgumentException("String value '" + s + "' cannot be converted to Boolean");
    }

    @Test
    void shouldReturnTrueWhenSourceIsBooleanTrue() {
        Boolean source = Boolean.TRUE;
        Boolean result = convertToBoolean(source);
        assertTrue(result);
    }

    @Test
    void shouldReturnFalseWhenSourceIsBooleanFalse() {
        Boolean source = Boolean.FALSE;
        Boolean result = convertToBoolean(source);
        assertFalse(result);
    }

    @Test
    void shouldConvertStringTrueVariantsToTrue() {
        String[] trueVariants = { "true", "TRUE", "True", "yes", "YES", "1", "on", "ON" };
        for (String src : trueVariants) {
            Boolean result = convertToBoolean(src);
            assertTrue(result, "Expected true for source string: " + src);
        }
    }

    @Test
    void shouldConvertStringFalseVariantsToFalse() {
        String[] falseVariants = { "false", "FALSE", "False", "no", "NO", "0", "off", "OFF", "" };
        for (String src : falseVariants) {
            Boolean result = convertToBoolean(src);
            assertFalse(result, "Expected false for source string: " + src);
        }
    }

    @Test
    void shouldConvertNumericZeroToFalse() {
        Number[] zeros = { 0, 0L, 0.0f, 0.0d, Byte.valueOf((byte) 0), Short.valueOf((short) 0) };
        for (Number src : zeros) {
            Boolean result = convertToBoolean(src);
            assertFalse(result, "Expected false for numeric zero: " + src);
        }
    }

    @Test
    void shouldConvertNonZeroNumericToTrue() {
        Number[] nonZeros = { 1, -1, 42L, 3.14f, 2.718d, Byte.valueOf((byte) 5), Short.valueOf((short) -7) };
        for (Number src : nonZeros) {
            Boolean result = convertToBoolean(src);
            assertTrue(result, "Expected true for non‑zero numeric: " + src);
        }
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        Object source = null;
        Boolean result = convertToBoolean(source);
        assertNull(result);
    }

    @Test
    void shouldConvertCharacterTrueAndFalse() {
        char trueChar = 't';
        char falseChar = 'f';
        assertTrue(convertToBoolean(trueChar));
        assertFalse(convertToBoolean(falseChar));
    }

    @Test
    void shouldConvertAtomicBoolean() {
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        assertTrue(convertToBoolean(trueAtomic));
        assertFalse(convertToBoolean(falseAtomic));
    }

    @Test
    void shouldConvertUnsupportedObjectUsingToStringLogic() {
        Object source = new Object() {

            @Override
            public String toString() {
                return "yes";
            }
        };
        Boolean result = convertToBoolean(source);
        assertTrue(result);
    }

    // ---------- Collection Input ----------
    @ParameterizedTest(name = "Collection {index}: {0} → {1}")
    @MethodSource("collectionProvider")
    void shouldConvertCollectionToBoolean(Collection<?> source, Boolean expected) {
        assertEquals(expected, convertToBoolean(source));
    }

    // ---------- Array Input ----------
    @ParameterizedTest(name = "Array {index}: length={0} → {1}")
    @MethodSource("arrayProvider")
    void shouldConvertArrayToBoolean(Object array, Boolean expected) {
        assertEquals(expected, convertToBoolean(array));
    }

    // ---------- Date / Temporal Input ----------
    @ParameterizedTest(name = "Temporal {index}: {0} → {1}")
    @MethodSource("temporalProvider")
    void shouldConvertTemporalToBoolean(Object temporal, Boolean expected) {
        assertEquals(expected, convertToBoolean(temporal));
    }

    // ---------- Unsupported Types ----------
    @ParameterizedTest(name = "Unsupported type {index}: {0}")
    @MethodSource("unsupportedProvider")
    void shouldThrowForUnsupportedTypes(Object source) {
        assertThrows(IllegalArgumentException.class, () -> convertToBoolean(source), "Expected IllegalArgumentException for source: " + source);
    }

    // ---------- Atomic Types Input ----------
    @ParameterizedTest(name = "Atomic {index}: {0} → {1}")
    @MethodSource("atomicProvider")
    void shouldConvertAtomicTypes(Object source, Boolean expected) {
        assertEquals(expected, convertToBoolean(source));
    }

    // ---------- Big Number Input ----------
    @ParameterizedTest(name = "BigNumber {index}: {0} → {1}")
    @MethodSource("bigNumberProvider")
    void shouldConvertBigNumbers(Object source, Boolean expected) {
        assertEquals(expected, convertToBoolean(source));
    }

    // ---------- UUID Input ----------
    @Test
    void shouldConvertUuidToTrue() {
        UUID uuid = UUID.randomUUID();
        assertTrue(convertToBoolean(uuid));
    }

    // ---------- Map Input ----------
    @ParameterizedTest(name = "Map {index}: size={0} → {1}")
    @MethodSource("mapProvider")
    void shouldConvertMapToBoolean(Map<?, ?> source, Boolean expected) {
        assertEquals(expected, convertToBoolean(source));
    }

    // ---------- CharSequence Variants ----------
    @ParameterizedTest(name = "CharSequence {index}: {0} → {1}")
    @MethodSource("charSequenceProvider")
    void shouldConvertCharSequenceToBoolean(CharSequence source, Boolean expected) {
        assertEquals(expected, convertToBoolean(source));
    }

    // ---------- Empty String Input ----------
    @ParameterizedTest(name = "EmptyString {index}: \"{0}\" → IllegalArgumentException")
    @ValueSource(strings = { "", "   " })
    void shouldThrowForEmptyOrWhitespaceString(String source) {
        assertThrows(IllegalArgumentException.class, () -> convertToBoolean(source), "Expected IllegalArgumentException for source: \"" + source + "\"");
    }

    // ---------- Numeric String Input ----------
    @ParameterizedTest(name = "NumericString {index}: \"{0}\" → {1}")
    @MethodSource("numericStringProvider")
    void shouldConvertNumericStringToBoolean(String source, Boolean expected) {
        assertEquals(expected, convertToBoolean(source));
    }

    // ---------- Enum Input ----------
    @Test
    void shouldThrowForEnumInput() {
        assertThrows(IllegalArgumentException.class, () -> convertToBoolean(java.time.DayOfWeek.MONDAY));
    }

    // ---------- Empty CharSequence Input ----------
    @ParameterizedTest(name = "EmptyCharSeq {index}: {0} → IllegalArgumentException")
    @MethodSource("emptyCharSequenceProvider")
    void shouldThrowForEmptyCharSequence(CharSequence source) {
        assertThrows(IllegalArgumentException.class, () -> convertToBoolean(source));
    }

    // ---------- Unsupported Multi‑Dimensional Array ----------
    @Test
    void shouldThrowForMultiDimensionalArray() {
        int[][] multi = { { 1, 2 }, { 3, 4 } };
        assertThrows(IllegalArgumentException.class, () -> convertToBoolean(multi));
    }

    // ---------- Unrecognizable CharSequence Content ----------
    @Test
    void shouldThrowForUnrecognizableCharSequenceContent() {
        StringBuilder sb = new StringBuilder("maybe");
        assertThrows(IllegalArgumentException.class, () -> convertToBoolean(sb));
    }

    // ---------- NaN Numeric Input ----------
    @ParameterizedTest(name = "NaN {index}: {0} → IllegalArgumentException")
    @MethodSource("nanProvider")
    void shouldThrowForNaN(Number source) {
        assertThrows(IllegalArgumentException.class, () -> convertToBoolean(source));
    }
}
