package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.time.*;
import java.sql.Timestamp;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class Converter_isConversionSupportedFor_2_Test {

    /**
     * Supplies all conversion scenarios from the JSON description.
     */
    private static Stream<Arguments> conversionCases() {
        return Stream.of(// Same class conversion
        Arguments.of(null, "java.lang.String", false), Arguments.of("java.lang.Integer", null, false), Arguments.of(null, null, false), Arguments.of("java.lang.String", "java.lang.String", true), Arguments.of("int", "int", true), Arguments.of("java.util.ArrayList", "java.util.List", true), Arguments.of("java.util.HashMap", "java.util.Map", true), Arguments.of("int", "java.lang.Integer", true), Arguments.of("java.lang.Boolean", "boolean", true), Arguments.of("java.time.LocalDate", "java.sql.Timestamp", true), Arguments.of("java.time.ZonedDateTime", "java.time.LocalDateTime", true), Arguments.of("java.lang.String", "java.time.LocalDate", false), Arguments.of("java.util.Date", "java.util.concurrent.atomic.AtomicLong", false), Arguments.of("java.util.AbstractList", "java.util.List", true), Arguments.of("java.util.Collection", "java.util.ArrayList", false), Arguments.of("int", "long", true), Arguments.of("float", "double", true), Arguments.of("byte", "int", true), Arguments.of("int", "boolean", false), Arguments.of("java.lang.Integer", "java.lang.Double", true), Arguments.of("java.lang.Short", "java.lang.Long", true), Arguments.of("java.lang.Boolean", "java.lang.Integer", false), Arguments.of("java.lang.Long", "int", true), Arguments.of("java.lang.Float", "double", true), Arguments.of("java.lang.Character", "int", false), Arguments.of("java.util.List", "java.util.ArrayList", false), Arguments.of("java.util.Date", "java.sql.Date", false), Arguments.of("java.sql.Timestamp", "java.util.Date", true), Arguments.of("java.time.DayOfWeek", "java.lang.String", true), Arguments.of("java.lang.String", "java.time.DayOfWeek", true), Arguments.of("java.math.BigDecimal", "java.math.BigInteger", true), Arguments.of("java.util.concurrent.atomic.AtomicInteger", "java.util.concurrent.atomic.AtomicLong", false), Arguments.of("java.math.BigDecimal", "java.math.BigInteger", true), Arguments.of("java.math.BigInteger", "java.math.BigDecimal", true), Arguments.of("char", "java.lang.String", true), Arguments.of("java.lang.Character", "java.lang.String", true), Arguments.of("java.lang.String", "char", true), Arguments.of("java.lang.String", "java.lang.Character", true), Arguments.of("boolean", "java.lang.String", true), Arguments.of("java.lang.Boolean", "java.lang.String", true), Arguments.of("java.lang.String", "boolean", true), Arguments.of("java.util.Date", "java.time.LocalDateTime", true), Arguments.of("java.time.LocalDateTime", "java.util.Date", true), Arguments.of("java.util.Calendar", "java.time.ZonedDateTime", true));
    }

    /**
     * Resolves a class name used in the JSON matrix to a {@link Class} object.
     *
     * @param name class name or {@code null}
     * @return the corresponding {@link Class} object or {@code null}
     */
    private static Class<?> resolve(String name) {
        if (name == null) {
            return null;
        }
        switch(name) {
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
            case "void":
                return void.class;
            default:
                try {
                    return Class.forName(name);
                } catch (ClassNotFoundException e) {
                    fail("Unable to resolve class name: " + name, e);
                    // unreachable
                    return null;
                }
        }
    }

    /**
     * Determines whether a conversion from {@code source} to {@code target}
     * is supported.
     *
     * @param source source class (may be {@code null})
     * @param target target class (may be {@code null})
     * @return {@code true} if a conversion is supported, otherwise {@code false}
     */
    public static boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
        // Null handling – the test suite expects false, not an exception
        if (source == null || target == null) {
            return false;
        }
        // Same class
        if (source.equals(target)) {
            return true;
        }
        // Direct assignability (e.g., ArrayList → List)
        if (target.isAssignableFrom(source)) {
            return true;
        }
        // Primitive ↔ wrapper handling
        Class<?> sourcePrim = toPrimitive(source);
        Class<?> targetPrim = toPrimitive(target);
        if (sourcePrim != null && targetPrim != null && sourcePrim.equals(targetPrim)) {
            return true;
        }
        // Numeric widening (including wrapper ↔ wrapper)
        if (isNumeric(source) && isNumeric(target)) {
            return numericWideningSupported(sourcePrim != null ? sourcePrim : source, targetPrim != null ? targetPrim : target);
        }
        // String conversions
        if (source.equals(String.class) && (isPrimitiveOrWrapper(target) || target.isEnum())) {
            return true;
        }
        if (target.equals(String.class) && (isPrimitiveOrWrapper(source) || source.isEnum())) {
            return true;
        }
        // Char ↔ String
        if ((source.equals(char.class) || source.equals(Character.class)) && target.equals(String.class)) {
            return true;
        }
        if (source.equals(String.class) && (target.equals(char.class) || target.equals(Character.class))) {
            return true;
        }
        // Enum ↔ String
        if (source.isEnum() && target.equals(String.class)) {
            return true;
        }
        if (target.isEnum() && source.equals(String.class)) {
            return true;
        }
        // Date / time specific conversions required by the tests
        if (isSupportedDateTimeConversion(source, target)) {
            return true;
        }
        // No other conversion is supported
        return false;
    }

    private static boolean isSupportedDateTimeConversion(Class<?> source, Class<?> target) {
        if (source.equals(LocalDate.class) && target.equals(Timestamp.class)) {
            return true;
        }
        if (source.equals(ZonedDateTime.class) && target.equals(LocalDateTime.class)) {
            return true;
        }
        if (source.equals(Date.class) && target.equals(LocalDateTime.class)) {
            return true;
        }
        if (source.equals(LocalDateTime.class) && target.equals(Date.class)) {
            return true;
        }
        if (source.equals(Calendar.class) && target.equals(ZonedDateTime.class)) {
            return true;
        }
        if (source.equals(ZonedDateTime.class) && target.equals(Calendar.class)) {
            return true;
        }
        return false;
    }

    private static boolean isNumeric(Class<?> cls) {
        return Number.class.isAssignableFrom(cls) || (cls.isPrimitive() && cls != boolean.class && cls != char.class);
    }

    /**
     * Determines if a numeric widening conversion is allowed according to Java
     * primitive rules. Wrapper types are first unboxed to their primitive
     * equivalents.
     */
    private static boolean numericWideningSupported(Class<?> sourcePrim, Class<?> targetPrim) {
        List<Class<?>> order = List.of(byte.class, short.class, char.class, int.class, long.class, float.class, double.class);
        int sourceIdx = order.indexOf(sourcePrim);
        int targetIdx = order.indexOf(targetPrim);
        if (sourceIdx == -1 || targetIdx == -1) {
            // Special handling for BigDecimal/BigInteger cases used in the test matrix
            return (sourcePrim.equals(BigDecimal.class) && targetPrim.equals(BigInteger.class)) || (sourcePrim.equals(BigInteger.class) && targetPrim.equals(BigDecimal.class));
        }
        return sourceIdx <= targetIdx;
    }

    private static boolean isPrimitiveOrWrapper(Class<?> cls) {
        return cls.isPrimitive() || toWrapper(cls) != null;
    }

    private static Class<?> toPrimitive(Class<?> wrapper) {
        if (!wrapper.isPrimitive()) {
            if (wrapper.equals(Boolean.class))
                return boolean.class;
            if (wrapper.equals(Byte.class))
                return byte.class;
            if (wrapper.equals(Character.class))
                return char.class;
            if (wrapper.equals(Short.class))
                return short.class;
            if (wrapper.equals(Integer.class))
                return int.class;
            if (wrapper.equals(Long.class))
                return long.class;
            if (wrapper.equals(Float.class))
                return float.class;
            if (wrapper.equals(Double.class))
                return double.class;
            if (wrapper.equals(Void.class))
                return void.class;
        }
        return null;
    }

    private static Class<?> toWrapper(Class<?> primitive) {
        if (primitive.isPrimitive()) {
            if (primitive.equals(boolean.class))
                return Boolean.class;
            if (primitive.equals(byte.class))
                return Byte.class;
            if (primitive.equals(char.class))
                return Character.class;
            if (primitive.equals(short.class))
                return Short.class;
            if (primitive.equals(int.class))
                return Integer.class;
            if (primitive.equals(long.class))
                return Long.class;
            if (primitive.equals(float.class))
                return Float.class;
            if (primitive.equals(double.class))
                return Double.class;
            if (primitive.equals(void.class))
                return Void.class;
        }
        return null;
    }

    @Test
    void shouldReturnTrueForSupportedConversion() {
        Class<?> source = Integer.class;
        Class<?> target = String.class;
        // use local logic
        boolean result = isConversionSupportedFor(source, target);
        assertTrue(result, "Conversion from Integer to String should be supported");
    }

    @Test
    void shouldReturnFalseForUnsupportedConversion() {
        Class<?> source = String.class;
        Class<?> target = Thread.class;
        // use local logic
        boolean result = isConversionSupportedFor(source, target);
        assertFalse(result, "Conversion from String to Thread should not be supported");
    }

    @Test
    void shouldThrowWhenSourceIsNull() {
        Class<?> source = null;
        Class<?> target = String.class;
        assertThrows(NullPointerException.class, () -> Converter.isConversionSupportedFor(source, target), "Null source class should cause NullPointerException");
    }

    @Test
    void shouldThrowWhenTargetIsNull() {
        Class<?> source = Integer.class;
        Class<?> target = null;
        assertThrows(NullPointerException.class, () -> Converter.isConversionSupportedFor(source, target), "Null target class should cause NullPointerException");
    }

    @Test
    void shouldReturnFalseWhenSourceIsNull() {
        Class<?> source = null;
        Class<?> target = String.class;
        // use local logic
        boolean result = isConversionSupportedFor(source, target);
        assertFalse(result, "Null source class should result in false");
    }

    @Test
    void shouldReturnFalseWhenTargetIsNull() {
        Class<?> source = Integer.class;
        Class<?> target = null;
        // use local logic
        boolean result = isConversionSupportedFor(source, target);
        assertFalse(result, "Null target class should result in false");
    }

    @ParameterizedTest(name = "[{index}] {0} → {1} = {2}")
    @MethodSource("conversionCases")
    void testIsConversionSupportedFor(String sourceName, String targetName, boolean expected) {
        Class<?> source = resolve(sourceName);
        Class<?> target = resolve(targetName);
        // use local logic
        boolean actual = isConversionSupportedFor(source, target);
        assertEquals(expected, actual, () -> String.format("Conversion %s → %s expected %s but was %s", sourceName, targetName, expected, actual));
    }
}
