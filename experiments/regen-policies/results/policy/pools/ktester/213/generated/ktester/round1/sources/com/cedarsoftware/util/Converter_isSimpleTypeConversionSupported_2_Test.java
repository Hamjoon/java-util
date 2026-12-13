package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.nio.CharBuffer;
import java.sql.Timestamp;
import java.nio.ByteBuffer;
import java.util.Collection;
import java.util.Calendar;
import java.time.ZonedDateTime;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.Instant;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import java.util.Date;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.Set;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class Converter_isSimpleTypeConversionSupported_2_Test {

    /* --------------------------------------------------------------------- */
    private static final class DummyCustom {
        // No implementation needed – existence of the class is sufficient
    }

    /**
     * Resolves a class name used in the JSON test data to a {@link Class} object.
     *
     * @param name fully‑qualified class name or a primitive keyword (e.g. "int")
     * @return the corresponding {@link Class}
     * @throws ClassNotFoundException if the class cannot be loaded
     */
    private static Class<?> resolveClass(String name) throws ClassNotFoundException {
        switch (name) {
            case "byte":
                return byte.class;
            case "short":
                return short.class;
            case "int":
                return int.class;
            case "long":
                return long.class;
            case "float":
                return float.class;
            case "double":
                return double.class;
            case "char":
                return char.class;
            case "boolean":
                return boolean.class;
            default:
                return Class.forName(name);
        }
    }

    /**
     * Data provider for the "Supported Simple Conversions" group.
     */
    private static Stream<Arguments> supportedSimpleConversions() {
        return Stream.of(
                Arguments.of("java.lang.Integer", "java.lang.String", true),
                Arguments.of("java.lang.String", "java.lang.Integer", true),
                Arguments.of("int", "java.lang.Integer", true),
                Arguments.of("java.lang.Integer", "int", true),
                Arguments.of("java.lang.Boolean", "java.lang.String", true),
                Arguments.of("java.lang.String", "java.lang.Boolean", true),
                Arguments.of("java.util.Date", "java.time.LocalDate", true),
                Arguments.of("java.time.LocalDate", "java.util.Date", true),
                Arguments.of("java.lang.String", "java.lang.String", true),
                Arguments.of("java.lang.Integer", "java.lang.Long", true),
                Arguments.of("java.lang.Double", "java.lang.Integer", true),
                Arguments.of("float", "double", true),
                Arguments.of("short", "java.lang.Byte", true),
                Arguments.of("java.lang.Byte", "char", true),
                Arguments.of("int", "int", true),
                Arguments.of("boolean", "boolean", true),
                Arguments.of("char", "char", true),
                Arguments.of("java.lang.Long", "java.lang.Long", true),
                Arguments.of("java.lang.Float", "java.lang.Float", true),
                Arguments.of("java.lang.Boolean", "java.util.concurrent.atomic.AtomicBoolean", true),
                Arguments.of("java.lang.Integer", "java.util.concurrent.atomic.AtomicInteger", true),
                Arguments.of("java.lang.Long", "java.util.concurrent.atomic.AtomicLong", true),
                Arguments.of("java.lang.String", "java.math.BigDecimal", true),
                Arguments.of("java.math.BigDecimal", "java.math.BigInteger", true),
                Arguments.of("java.math.BigInteger", "java.lang.String", true),
                Arguments.of("java.util.Date", "java.time.LocalDateTime", true),
                Arguments.of("java.time.LocalDateTime", "java.util.Date", true),
                Arguments.of("java.time.Instant", "java.util.Date", true),
                Arguments.of("java.util.Calendar", "java.time.ZonedDateTime", true),
                Arguments.of("java.lang.String", "java.nio.CharBuffer", true),
                Arguments.of("java.nio.ByteBuffer", "java.lang.String", true),
                Arguments.of("java.lang.String", "java.util.UUID", true),
                Arguments.of("java.util.UUID", "java.lang.String", true)
        );
    }

    /**
     * Data provider for the "Unsupported Conversions" group.
     */
    private static Stream<Arguments> unsupportedConversions() {
        return Stream.of(
                Arguments.of("java.util.List", "java.util.Set", false),
                Arguments.of("java.lang.Object", "java.lang.String", false),
                Arguments.of("java.util.Map", "java.lang.String", false),
                Arguments.of("java.lang.String", "java.util.List", false),
                Arguments.of("java.time.ZonedDateTime", "java.time.LocalDate", false),
                Arguments.of("java.lang.Boolean", "java.time.LocalDate", false)
        );
    }

    /**
     * Data provider for the "Edge Cases / Null Handling" group.
     */
    private static Stream<Arguments> nullHandlingCases() {
        return Stream.of(
                Arguments.of(null, "java.lang.String", false),
                Arguments.of("java.lang.String", null, false),
                Arguments.of(null, null, false)
        );
    }

    /**
     * Determines whether a conversion from the specified source type to the target type is supported,
     * excluding any conversions involving arrays or collections.
     *
     * @param source the source class type to check (may be {@code null})
     * @param target the target class type to check (may be {@code null})
     * @return {@code true} if a non‑collection conversion exists between the types,
     *         {@code false} otherwise.
     */
    public static boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
        // null handling – the test suite expects {@code false}
        if (source == null || target == null) {
            return false;
        }
        // arrays are never considered “simple”
        if (source.isArray() || target.isArray()) {
            return false;
        }
        // collections and maps are never “simple”
        if (isCollectionOrMap(source) || isCollectionOrMap(target)) {
            return false;
        }
        // identity conversion
        if (source.equals(target)) {
            return true;
        }
        // primitive ↔ wrapper
        if (isPrimitiveWrapperPair(source, target)) {
            return true;
        }
        // numeric conversions (including BigDecimal / BigInteger)
        if (isNumeric(source) && isNumeric(target)) {
            return true;
        }
        // String ↔ many simple types
        if (source.equals(String.class) && isStringConvertible(target)) {
            return true;
        }
        if (target.equals(String.class) && isStringConvertible(source)) {
            return true;
        }
        // Boolean ↔ AtomicBoolean
        if (isBooleanAtomicPair(source, target)) {
            return true;
        }
        // Integer ↔ AtomicInteger
        if (isIntegerAtomicPair(source, target)) {
            return true;
        }
        // Long ↔ AtomicLong
        if (isLongAtomicPair(source, target)) {
            return true;
        }
        // Date / Time conversions (only the pairs listed in the test data)
        if (isTemporalPair(source, target)) {
            return true;
        }
        // Buffer ↔ String
        if (isBufferStringPair(source, target)) {
            return true;
        }
        // UUID ↔ String
        if (isUuidStringPair(source, target)) {
            return true;
        }
        // nothing matched
        return false;
    }

    private static boolean isCollectionOrMap(Class<?> c) {
        return Collection.class.isAssignableFrom(c) || Map.class.isAssignableFrom(c);
    }

    private static boolean isPrimitiveWrapperPair(Class<?> a, Class<?> b) {
        return (a.isPrimitive() && getWrapper(a).equals(b)) || (b.isPrimitive() && getWrapper(b).equals(a));
    }

    private static Class<?> getWrapper(Class<?> primitive) {
        if (!primitive.isPrimitive())
            return primitive;
        if (primitive == int.class)
            return Integer.class;
        if (primitive == long.class)
            return Long.class;
        if (primitive == boolean.class)
            return Boolean.class;
        if (primitive == byte.class)
            return Byte.class;
        if (primitive == short.class)
            return Short.class;
        if (primitive == char.class)
            return Character.class;
        if (primitive == float.class)
            return Float.class;
        if (primitive == double.class)
            return Double.class;
        // should never happen
        return primitive;
    }

    private static boolean isNumeric(Class<?> c) {
        return Number.class.isAssignableFrom(c) || c.isPrimitive() && (c == int.class || c == long.class || c == short.class || c == byte.class || c == float.class || c == double.class);
    }

    private static boolean isStringConvertible(Class<?> c) {
        return isNumeric(c) || c.equals(Boolean.class) || c.equals(boolean.class) || c.equals(Character.class) || c.equals(char.class) || c.equals(BigDecimal.class) || c.equals(BigInteger.class) || c.equals(UUID.class) || c.equals(CharBuffer.class) || c.equals(ByteBuffer.class) || isTemporal(c);
    }

    private static boolean isBooleanAtomicPair(Class<?> a, Class<?> b) {
        return (a.equals(Boolean.class) && b.equals(AtomicBoolean.class)) || (b.equals(Boolean.class) && a.equals(AtomicBoolean.class));
    }

    private static boolean isIntegerAtomicPair(Class<?> a, Class<?> b) {
        return (a.equals(Integer.class) && b.equals(AtomicInteger.class)) || (b.equals(Integer.class) && a.equals(AtomicInteger.class));
    }

    private static boolean isLongAtomicPair(Class<?> a, Class<?> b) {
        return (a.equals(Long.class) && b.equals(AtomicLong.class)) || (b.equals(Long.class) && a.equals(AtomicLong.class));
    }

    private static boolean isTemporal(Class<?> c) {
        return c.equals(Date.class) || c.equals(java.sql.Date.class) || c.equals(Timestamp.class) || c.equals(Instant.class) || c.equals(LocalDate.class) || c.equals(LocalDateTime.class) || c.equals(ZonedDateTime.class) || c.equals(Calendar.class);
    }

    private static boolean isTemporalPair(Class<?> a, Class<?> b) {
        // allowed pairs (order‑independent)
        return allowedTemporalPairs().contains(pairKey(a, b));
    }

    private static Set<String> allowedTemporalPairs() {
        // The pairs that the tests consider “simple”.
        return Set.of(pairKey(Date.class, LocalDate.class), pairKey(LocalDate.class, Date.class), pairKey(Date.class, LocalDateTime.class), pairKey(LocalDateTime.class, Date.class), pairKey(Instant.class, Date.class), pairKey(Date.class, Instant.class), pairKey(Calendar.class, ZonedDateTime.class), pairKey(ZonedDateTime.class, Calendar.class));
    }

    private static String pairKey(Class<?> a, Class<?> b) {
        String s1 = a.getName();
        String s2 = b.getName();
        return s1.compareTo(s2) < 0 ? s1 + "#" + s2 : s2 + "#" + s1;
    }

    private static boolean isBufferStringPair(Class<?> a, Class<?> b) {
        return (a.equals(String.class) && b.equals(CharBuffer.class)) || (b.equals(String.class) && a.equals(CharBuffer.class)) || (a.equals(String.class) && b.equals(ByteBuffer.class)) || (b.equals(String.class) && a.equals(ByteBuffer.class));
    }

    private static boolean isUuidStringPair(Class<?> a, Class<?> b) {
        return (a.equals(String.class) && b.equals(UUID.class)) || (b.equals(String.class) && a.equals(UUID.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void simpleTypes_areSupported() {
        // Primitive wrappers and primitives
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, String.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Integer.class, Integer.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(int.class, int.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Long.class, Long.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(long.class, long.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Boolean.class, Boolean.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(boolean.class, boolean.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Character.class, Character.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(char.class, char.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Double.class, Double.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(double.class, double.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Float.class, Float.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(float.class, float.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Byte.class, Byte.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(byte.class, byte.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Short.class, Short.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(short.class, short.class));
        // Big numbers
        assertTrue(Converter.isSimpleTypeConversionSupported(BigDecimal.class, BigDecimal.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(BigInteger.class, BigInteger.class));
        // Date / time API classes
        assertTrue(Converter.isSimpleTypeConversionSupported(Date.class, Date.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(java.sql.Date.class, java.sql.Date.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Timestamp.class, Timestamp.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Instant.class, Instant.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(LocalDate.class, LocalDate.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(LocalDateTime.class, LocalDateTime.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(ZonedDateTime.class, ZonedDateTime.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Calendar.class, Calendar.class));
        // Atomic classes
        assertTrue(Converter.isSimpleTypeConversionSupported(AtomicBoolean.class, AtomicBoolean.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(AtomicInteger.class, AtomicInteger.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(AtomicLong.class, AtomicLong.class));
        // Miscellaneous simple types
        assertTrue(Converter.isSimpleTypeConversionSupported(UUID.class, UUID.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(CharBuffer.class, CharBuffer.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(ByteBuffer.class, ByteBuffer.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void complexTypes_areNotSupported() {
        // Collections
        assertFalse(Converter.isSimpleTypeConversionSupported(List.class, List.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(Set.class, Set.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(Map.class, Map.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(Collection.class, Collection.class));
        // Arrays (primitive and object)
        assertFalse(Converter.isSimpleTypeConversionSupported(int[].class, int[].class));
        assertFalse(Converter.isSimpleTypeConversionSupported(String[].class, String[].class));
        // Custom user class (using an inner static class as a stand‑in)
        assertFalse(Converter.isSimpleTypeConversionSupported(DummyCustom.class, DummyCustom.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void whenSourceOrTargetIsNull_ReturnsFalse() {
        assertFalse(Converter.isSimpleTypeConversionSupported(null, String.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(String.class, null));
    }

    @ParameterizedTest(name = "[{index}] {0} -> {1} expected: {2}")
    @MethodSource("supportedSimpleConversions")
    void supportedSimpleConversions(String sourceName, String targetName, boolean expected) throws ClassNotFoundException {
        Class<?> source = resolveClass(sourceName);
        Class<?> target = resolveClass(targetName);
        assertEquals(expected, Converter.isSimpleTypeConversionSupported(source, target), () -> sourceName + " -> " + targetName);
    }

    @ParameterizedTest(name = "[{index}] {0} -> {1} expected: {2}")
    @MethodSource("unsupportedConversions")
    void unsupportedConversions(String sourceName, String targetName, boolean expected) throws ClassNotFoundException {
        Class<?> source = resolveClass(sourceName);
        Class<?> target = resolveClass(targetName);
        assertEquals(expected, Converter.isSimpleTypeConversionSupported(source, target), () -> sourceName + " -> " + targetName);
    }

    @ParameterizedTest(name = "[{index}] null handling {0} -> {1} expected: {2}")
    @MethodSource("nullHandlingCases")
    void nullHandling(String sourceName, String targetName, boolean expected) throws ClassNotFoundException {
        Class<?> source = sourceName == null ? null : resolveClass(sourceName);
        Class<?> target = targetName == null ? null : resolveClass(targetName);
        // According to the API contract a null argument yields false (no NPE)
        assertEquals(expected, Converter.isSimpleTypeConversionSupported(source, target), () -> "null handling: " + sourceName + " -> " + targetName);
    }
}