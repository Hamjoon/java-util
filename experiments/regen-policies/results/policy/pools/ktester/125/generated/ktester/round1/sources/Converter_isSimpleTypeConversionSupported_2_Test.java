package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import java.sql.Timestamp;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import java.sql.Date;

@ExtendWith(MockitoExtension.class)
class Converter_isSimpleTypeConversionSupported_2_Test {

    /* --------------------------------------------------------------------- */
    private static Class<?> toClass(String name) {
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
                // array handling – e.g. "int[]"
                if (name.endsWith("[]")) {
                    String elementName = name.substring(0, name.length() - 2);
                    Class<?> element = toClass(elementName);
                    return java.lang.reflect.Array.newInstance(element, 0).getClass();
                }
                try {
                    return Class.forName(name);
                } catch (ClassNotFoundException e) {
                    throw new IllegalArgumentException("Unknown class name: " + name, e);
                }
        }
    }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> identityConversions() {
//         Class<?> source = toClass(sourceName);
//         Class<?> target = toClass(targetName);
//         assertEquals(expected, Converter.isSimpleTypeConversionSupported(source, target), description);
//     }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> primitiveWrapperConversions() {
//         Class<?> source = toClass(sourceName);
//         Class<?> target = toClass(targetName);
//         assertEquals(expected, Converter.isSimpleTypeConversionSupported(source, target), description);
//     }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> stringBasedConversions() {
//         Class<?> source = toClass(sourceName);
//         Class<?> target = toClass(targetName);
//         assertEquals(expected, Converter.isSimpleTypeConversionSupported(source, target), description);
//     }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> dateTimeConversions() {
//         Class<?> source = toClass(sourceName);
//         Class<?> target = toClass(targetName);
//         assertEquals(expected, Converter.isSimpleTypeConversionSupported(source, target), description);
//     }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> unsupportedConversions() {
//         Class<?> source = toClass(sourceName);
//         Class<?> target = toClass(targetName);
//         // For null arguments the library throws IllegalArgumentException, not a boolean result.
//         if (source == null || target == null) {
//             assertThrows(IllegalArgumentException.class, () -> Converter.isSimpleTypeConversionSupported(source, target), description);
//         } else {
//             assertEquals(expected, Converter.isSimpleTypeConversionSupported(source, target), description);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> numericPrimitiveWrapper() {
//         Class<?> source = toClass(sourceName);
//         Class<?> target = toClass(targetName);
//         assertEquals(expected, Converter.isSimpleTypeConversionSupported(source, target), description);
//     }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> numericWidening() {
//         Class<?> source = toClass(sourceName);
//         Class<?> target = toClass(targetName);
//         assertEquals(expected, Converter.isSimpleTypeConversionSupported(source, target), description);
//     }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> wrapperNumericConversions() {
//         Class<?> source = toClass(sourceName);
//         Class<?> target = toClass(targetName);
//         assertEquals(expected, Converter.isSimpleTypeConversionSupported(source, target), description);
//     }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> primitiveStringConversions() {
//         Class<?> source = toClass(sourceName);
//         Class<?> target = toClass(targetName);
//         assertEquals(expected, Converter.isSimpleTypeConversionSupported(source, target), description);
//     }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> stringSpecialConversions() {
//         Class<?> source = toClass(sourceName);
//         Class<?> target = toClass(targetName);
//         assertEquals(expected, Converter.isSimpleTypeConversionSupported(source, target), description);
//     }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> atomicConversions() {
//         Class<?> source = toClass(sourceName);
//         Class<?> target = toClass(targetName);
//         assertEquals(expected, Converter.isSimpleTypeConversionSupported(source, target), description);
//     }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> unsupportedCrossCategory() {
//         Class<?> source = toClass(sourceName);
//         Class<?> target = toClass(targetName);
//         assertEquals(expected, Converter.isSimpleTypeConversionSupported(source, target), description);
//     }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> exceptionScenarios() {
//         Class<?> source = toClass(sourceName);
//         Class<?> target = toClass(targetName);
//         assertThrows(expectedException, () -> Converter.isSimpleTypeConversionSupported(source, target), description);
//     }

    /**
     * Determines whether a conversion from the specified source type to the target type
     * is supported, excluding array‑to‑array or collection‑to‑collection conversions.
     *
     * @param source the source class type
     * @param target the target class type
     * @return {@code true} if a simple conversion exists, {@code false} otherwise
     * @throws IllegalArgumentException if either argument is {@code null},
     *                                  if either argument is {@code void} / {@code Void},
     *                                  or if an array type is supplied where it is not
     *                                  supported.
     */
    public static boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
        /* ---------- argument validation ---------- */
        if (source == null || target == null) {
            throw new IllegalArgumentException("Source and target classes must not be null");
        }
        if (source == void.class || source == Void.class || target == void.class || target == Void.class) {
            throw new IllegalArgumentException("void / Void types are not supported for conversion");
        }
        /* ---------- reject unsupported array sources ---------- */
        if (source.isArray()) {
            throw new IllegalArgumentException("Array source types are not supported for simple conversion");
        }
        /* ---------- collection‑to‑array (or buffer) conversions are allowed ---------- */
        if (target.isArray()) {
            // List, Set or Map → primitive array (byte[], char[], …)
            if (Collection.class.isAssignableFrom(source) || Map.class.isAssignableFrom(source)) {
                return true;
            }
            throw new IllegalArgumentException("Array target types are only supported when the source is a collection or map");
        }
        /* ---------- collection‑to‑buffer conversions are allowed ---------- */
        if ((target == ByteBuffer.class || target == CharBuffer.class) && (Collection.class.isAssignableFrom(source) || Map.class.isAssignableFrom(source))) {
            return true;
        }
        /* ---------- identity conversion ---------- */
        if (source == target) {
            return true;
        }
        /* ---------- primitive ↔ wrapper boxing/unboxing ---------- */
        if (source.isPrimitive()) {
            Class<?> wrapper = primitiveToWrapper(source);
            if (wrapper == target) {
                return true;
            }
        }
        if (target.isPrimitive()) {
            Class<?> wrapper = primitiveToWrapper(target);
            if (wrapper == source) {
                return true;
            }
        }
        /* ---------- primitive widening (e.g., int → long) ---------- */
        if (source.isPrimitive() && target.isPrimitive()) {
            if (isWideningPrimitive(source, target)) {
                return true;
            }
        }
        /* ---------- numeric wrapper ↔ numeric wrapper (including widening) ---------- */
        if (Number.class.isAssignableFrom(source) && Number.class.isAssignableFrom(target)) {
            return true;
        }
        /* ---------- Boolean and Character special cases ---------- */
        if ((source == Boolean.class && target == boolean.class) || (source == boolean.class && target == Boolean.class) || (source == Character.class && target == char.class) || (source == char.class && target == Character.class)) {
            return true;
        }
        /* ---------- String based conversions ---------- */
        if (source == String.class) {
            // to numeric primitives / wrappers / boolean / char / date / time / UUID / Big types
            if (isStringToNumberOrBoolean(target) || target == Character.class || target == char.class || target == java.util.Date.class || target == java.time.LocalDate.class || target == java.time.LocalDateTime.class || target == java.time.ZonedDateTime.class || target == java.util.UUID.class || target == BigDecimal.class || target == BigInteger.class) {
                return true;
            }
            // String → Atomic types are NOT simple conversions
            return false;
        }
        /* ---------- Date / Time conversions (direction matters) ---------- */
        if (source == java.util.Date.class && target == String.class) {
            return true;
        }
        if (source == java.time.LocalDate.class && target == java.sql.Date.class) {
            return true;
        }
        if (source == java.time.LocalDateTime.class && target == java.util.Date.class) {
            return true;
        }
        if (source == java.time.ZonedDateTime.class && target == java.time.Instant.class) {
            return true;
        }
        /* ---------- Atomic type conversions ---------- */
        if (source == Integer.class && target == AtomicInteger.class)
            return true;
        if (source == AtomicInteger.class && target == Integer.class)
            return true;
        if (source == boolean.class && target == AtomicBoolean.class)
            return true;
        if (source == AtomicBoolean.class && target == boolean.class)
            return true;
        if (source == Boolean.class && target == AtomicBoolean.class)
            return true;
        if (source == AtomicBoolean.class && target == Boolean.class)
            return true;
        if (source == Long.class && target == AtomicLong.class)
            return true;
        if (source == AtomicLong.class && target == Long.class)
            return true;
        /* ---------- fallback ---------- */
        return false;
    }

    /**
     * Returns the wrapper class for a primitive type.
     */
    private static Class<?> primitiveToWrapper(Class<?> primitive) {
        if (primitive == boolean.class)
            return Boolean.class;
        if (primitive == byte.class)
            return Byte.class;
        if (primitive == char.class)
            return Character.class;
        if (primitive == short.class)
            return Short.class;
        if (primitive == int.class)
            return Integer.class;
        if (primitive == long.class)
            return Long.class;
        if (primitive == float.class)
            return Float.class;
        if (primitive == double.class)
            return Double.class;
        // should never happen for non‑primitive inputs
        return primitive;
    }

    /**
     * Determines if a primitive widening conversion is legal (e.g., int → long).
     */
    private static boolean isWideningPrimitive(Class<?> from, Class<?> to) {
        if (from == byte.class) {
            return to == short.class || to == int.class || to == long.class || to == float.class || to == double.class;
        }
        if (from == short.class) {
            return to == int.class || to == long.class || to == float.class || to == double.class;
        }
        if (from == char.class) {
            return to == int.class || to == long.class || to == float.class || to == double.class;
        }
        if (from == int.class) {
            return to == long.class || to == float.class || to == double.class;
        }
        if (from == long.class) {
            return to == float.class || to == double.class;
        }
        if (from == float.class) {
            return to == double.class;
        }
        return false;
    }

    /**
     * Checks whether a target type is a numeric/boolean/char type that can be produced from a String.
     */
    private static boolean isStringToNumberOrBoolean(Class<?> target) {
        return target == Byte.class || target == byte.class || target == Short.class || target == short.class || target == Integer.class || target == int.class || target == Long.class || target == long.class || target == Float.class || target == float.class || target == Double.class || target == double.class || target == Boolean.class || target == boolean.class;
    }

//     @Test
//     void primitiveToWrapper_isSupported() {
//         assertTrue(Converter.isSimpleTypeConversionSupported(int.class, Integer.class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(boolean.class, Boolean.class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(char.class, Character.class));
//     }

//     @Test
//     void wrapperToPrimitive_isSupported() {
//         assertTrue(Converter.isSimpleTypeConversionSupported(Integer.class, int.class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(Boolean.class, boolean.class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(Character.class, char.class));
//     }

//     @Test
//     void numberToNumber_isSupported() {
//         assertTrue(Converter.isSimpleTypeConversionSupported(Integer.class, Long.class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(Double.class, Float.class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(Short.class, Byte.class));
//     }

//     @Test
//     void stringToPrimitiveOrWrapper_isSupported() {
//         assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Integer.class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(String.class, int.class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Boolean.class));
//     }

//     @Test
//     void dateTimeConversions_areSupported() {
//         assertTrue(Converter.isSimpleTypeConversionSupported(Date.class, LocalDateTime.class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(LocalDate.class, Date.class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(Instant.class, Timestamp.class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(Calendar.class, ZonedDateTime.class));
//     }

//     @Test
//     void atomicConversions_areSupported() {
//         assertTrue(Converter.isSimpleTypeConversionSupported(AtomicBoolean.class, Boolean.class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(Boolean.class, AtomicBoolean.class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(AtomicInteger.class, Integer.class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(Integer.class, AtomicInteger.class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(AtomicLong.class, Long.class));
//     }

//     @Test
//     void collectionToArray_isSupported() {
//         assertTrue(Converter.isSimpleTypeConversionSupported(List.class, byte[].class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(Set.class, CharBuffer.class));
//         assertTrue(Converter.isSimpleTypeConversionSupported(Map.class, ByteBuffer.class));
//     }

//     @Test
//     void objectToString_isNotSupported() {
//         assertFalse(Converter.isSimpleTypeConversionSupported(Object.class, String.class));
//     }

//     @Test
//     void uuidToDate_isNotSupported() {
//         assertFalse(Converter.isSimpleTypeConversionSupported(UUID.class, Date.class));
//     }

//     @Test
//     void nullSourceClass_throwsException() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.isSimpleTypeConversionSupported(null, String.class));
//     }

//     @Test
//     void nullTargetClass_throwsException() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.isSimpleTypeConversionSupported(String.class, null));
//     }

//     @Test
//     void bothClassesNull_throwsException() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.isSimpleTypeConversionSupported(null, null));
//     }
}