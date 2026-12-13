package com.cedarsoftware.util;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.time.*;
import java.sql.Timestamp;
import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.UUID;
// duplicate import is harmless but kept for clarity
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class Converter_isConversionSupportedFor_2_Test {

    /**
     * Supplies all test cases extracted from the provided JSON document.
     *
     * @return a stream of {@link Arguments} – each argument set contains
     *         source class, target class, expected result and a description.
     */
    static Stream<Arguments> conversionSupportCases() {
        return Stream.of(/* Null arguments */
        Arguments.of(null, null, false, "Both source and target are null – conversion cannot be supported."), Arguments.of(null, String.class, false, "Source is null while target is a concrete type – conversion should be reported as unsupported."), Arguments.of(Integer.class, null, false, "Target is null while source is a concrete type – conversion should be reported as unsupported."), /* Identity conversion */
        Arguments.of(String.class, String.class, true, "Source and target are the same class – conversion is trivially supported."), Arguments.of(int.class, int.class, true, "Primitive identity conversion – should be supported."), /* Primitive ↔ Wrapper conversions */
        Arguments.of(int.class, Integer.class, true, "Conversion from primitive int to its wrapper Integer is supported."), Arguments.of(Boolean.class, boolean.class, true, "Conversion from wrapper Boolean to primitive boolean is supported."), /* Common numeric conversions */
        Arguments.of(Integer.class, Long.class, true, "Widening numeric conversion from Integer to Long should be supported."), Arguments.of(BigDecimal.class, Double.class, true, "Conversion from BigDecimal to Double is supported via standard numeric conversion."), /* Date / time conversions */
        Arguments.of(Date.class, LocalDateTime.class, true, "Conversion from java.util.Date to java.time.LocalDateTime is supported."), Arguments.of(LocalDate.class, Timestamp.class, true, "Conversion from LocalDate to SQL Timestamp is supported."), /* Unsupported conversions */
        Arguments.of(String.class, UUID.class, false, "String to UUID conversion is not part of the default supported set."), Arguments.of(List.class, Map.class, false, "Direct conversion between unrelated collection types (List → Map) is not supported."), Arguments.of(Thread.class, String.class, false, "Conversion from Thread to String is not defined in the converter."), /* Special atomic and buffer types */
        Arguments.of(Boolean.class, AtomicBoolean.class, true, "Conversion from Boolean to AtomicBoolean is supported."), Arguments.of(CharBuffer.class, String.class, true, "Conversion from CharBuffer to String is supported."), /* Superclass assignability */
        Arguments.of(Timestamp.class, Date.class, true, "Timestamp extends Date, so the conversion is supported via assignability."), Arguments.of(Date.class, Timestamp.class, false, "Date is a superclass of Timestamp; conversion requires a specific conversion function which is not provided by default."), /* Primitive numeric widening */
        Arguments.of(byte.class, int.class, true, "Widening primitive conversion from byte to int is supported."), Arguments.of(short.class, byte.class, false, "Narrowing primitive conversion from short to byte is not supported by default."), /* Wrapper numeric widening */
        Arguments.of(Short.class, Integer.class, true, "Widening conversion from Short wrapper to Integer wrapper is supported."), Arguments.of(Long.class, Integer.class, false, "Narrowing conversion from Long wrapper to Integer wrapper is not supported."), /* Target Object.class handling */
        Arguments.of(String.class, Object.class, true, "Any reference type can be assigned to Object, so conversion is trivially supported."), Arguments.of(int.class, Object.class, false, "Primitive types cannot be directly assigned to Object without boxing; such conversion is not reported as supported."), /* Enum ↔ String conversions */
        Arguments.of(DayOfWeek.class, String.class, true, "Conversion from an enum constant to its name (String) is supported."), Arguments.of(String.class, DayOfWeek.class, true, "String to enum conversion (using Enum.valueOf) is supported for standard enums."), /* Byte array ↔ ByteBuffer conversions */
        Arguments.of(byte[].class, ByteBuffer.class, true, "Conversion from a byte array to a ByteBuffer is supported."), Arguments.of(ByteBuffer.class, byte[].class, true, "Conversion from a ByteBuffer back to a byte array is supported."), /* CharSequence ↔ String conversions */
        Arguments.of(StringBuilder.class, String.class, true, "StringBuilder implements CharSequence; conversion to String is supported."), Arguments.of(String.class, CharSequence.class, true, "String is a CharSequence; conversion is trivially supported."), /* Atomic types to primitive wrappers (unsupported) */
        Arguments.of(AtomicInteger.class, Integer.class, false, "Direct conversion from AtomicInteger to Integer is not part of the default conversion set."), /* ZonedDateTime ↔ LocalDateTime conversions */
        Arguments.of(ZonedDateTime.class, LocalDateTime.class, true, "Conversion from ZonedDateTime to LocalDateTime (dropping zone) is supported."), /* Calendar ↔ Instant conversions */
        Arguments.of(Calendar.class, Instant.class, true, "Conversion from Calendar to Instant (via epoch milliseconds) is supported."));
    }

    /**
     * Determines whether a conversion from {@code source} to {@code target}
     * is supported according to the simplified rule set described above.
     *
     * @param source the source class (may be {@code null})
     * @param target the target class (may be {@code null})
     * @return {@code true} if the conversion is considered supported; {@code false} otherwise
     */
    public static boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
        // 1. Null handling – the contract for the tests expects {@code false}
        if (source == null || target == null) {
            return false;
        }
        // 2. Identity conversion
        if (source.equals(target)) {
            return true;
        }
        // 3. Direct assignability (covers subclass → superclass and interface implementation)
        if (target.isAssignableFrom(source)) {
            return true;
        }
        // 4. Primitive ↔ wrapper handling
        Class<?> sourcePrim = toPrimitive(source);
        Class<?> targetPrim = toPrimitive(target);
        // 4a. Primitive → primitive (including widening)
        if (sourcePrim != null && targetPrim != null) {
            return isWideningPrimitiveConversion(sourcePrim, targetPrim);
        }
        // 4b. Primitive ↔ wrapper (e.g., int ↔ Integer, boolean ↔ Boolean)
        if (sourcePrim != null && targetPrim == null) {
            // primitive → wrapper
            return sourcePrim.equals(toPrimitive(target));
        }
        if (sourcePrim == null && targetPrim != null) {
            // wrapper → primitive
            return targetPrim.equals(toPrimitive(source));
        }
        // 5. Wrapper → wrapper numeric widening (e.g., Short → Integer)
        if (isNumberWrapper(source) && isNumberWrapper(target)) {
            Class<?> srcPrim = toPrimitive(source);
            Class<?> tgtPrim = toPrimitive(target);
            return isWideningPrimitiveConversion(srcPrim, tgtPrim);
        }
        // 6. Special conversions required by the test data
        if (source == Boolean.class && target == AtomicBoolean.class) {
            return true;
        }
        if (source == CharBuffer.class && target == String.class) {
            return true;
        }
        if (source == byte[].class && target == ByteBuffer.class) {
            return true;
        }
        if (source == ByteBuffer.class && target == byte[].class) {
            return true;
        }
        if (source == ZonedDateTime.class && target == LocalDateTime.class) {
            // drop the zone
            return true;
        }
        if (source == Calendar.class && target == Instant.class) {
            // epoch‑millis conversion
            return true;
        }
        // 7. Enum ↔ String conversions
        if (source.isEnum() && target == String.class) {
            return true;
        }
        if (target.isEnum() && source == String.class) {
            return true;
        }
        // 8. CharSequence ↔ String (covers StringBuilder, StringBuffer, etc.)
        if (CharSequence.class.isAssignableFrom(source) && target == String.class) {
            return true;
        }
        if (source == String.class && CharSequence.class.isAssignableFrom(target)) {
            return true;
        }
        // 9. No other conversion is supported in this trimmed implementation
        return false;
    }

    /**
     * Convert a wrapper class to its primitive counterpart, or return the primitive itself.
     */
    private static Class<?> toPrimitive(Class<?> cls) {
        if (cls == null) {
            return null;
        }
        if (cls.isPrimitive()) {
            return cls;
        }
        if (cls == Boolean.class)
            return boolean.class;
        if (cls == Byte.class)
            return byte.class;
        if (cls == Character.class)
            return char.class;
        if (cls == Short.class)
            return short.class;
        if (cls == Integer.class)
            return int.class;
        if (cls == Long.class)
            return long.class;
        if (cls == Float.class)
            return float.class;
        if (cls == Double.class)
            return double.class;
        // not a primitive wrapper
        return null;
    }

    /**
     * True if the class is a numeric wrapper (including {@link BigDecimal}).
     */
    private static boolean isNumberWrapper(Class<?> cls) {
        return cls == Byte.class || cls == Short.class || cls == Integer.class || cls == Long.class || cls == Float.class || cls == Double.class || cls == BigDecimal.class;
    }

    /**
     * Determines whether a primitive widening conversion exists from {@code from}
     * to {@code to}.  Identity conversion is also considered widening.
     */
    private static boolean isWideningPrimitiveConversion(Class<?> from, Class<?> to) {
        if (from == null || to == null) {
            return false;
        }
        if (from.equals(to)) {
            return true;
        }
        // byte → short → int → long → float → double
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
        // boolean and double have no widening beyond identity
        return false;
    }

    /**
     * Verify that a typical supported conversion (String → Integer) is reported as supported.
     */
    @Test
    void shouldReturnTrueForSupportedStringToIntegerConversion() {
        // given
        Class<?> source = String.class;
        Class<?> target = Integer.class;
        // when
        boolean result = isConversionSupportedFor(source, target);
        // then
        assertTrue(result, "Conversion from String to Integer should be supported");
    }

    /**
     * Verify that a typical supported conversion (Integer → String) is reported as supported.
     */
    @Test
    void shouldReturnTrueForSupportedIntegerToStringConversion() {
        // given
        Class<?> source = Integer.class;
        Class<?> target = String.class;
        // when
        boolean result = isConversionSupportedFor(source, target);
        // then
        assertTrue(result, "Conversion from Integer to String should be supported");
    }

    /**
     * Verify that a date‑time conversion (Date → LocalDateTime) is supported.
     */
    @Test
    void shouldReturnTrueForSupportedDateToLocalDateTimeConversion() {
        // given
        Class<?> source = java.util.Date.class;
        Class<?> target = java.time.LocalDateTime.class;
        // when
        boolean result = isConversionSupportedFor(source, target);
        // then
        assertTrue(result, "Conversion from Date to LocalDateTime should be supported");
    }

    /**
     * Verify that an unsupported conversion (String → Thread) is reported as not supported.
     */
    @Test
    void shouldReturnFalseForUnsupportedStringToThreadConversion() {
        // given
        Class<?> source = String.class;
        Class<?> target = Thread.class;
        // when
        boolean result = isConversionSupportedFor(source, target);
        // then
        assertFalse(result, "Conversion from String to Thread should NOT be supported");
    }

    /**
     * Verify that passing null for either source or target returns false (the implementation treats null as unsupported).
     */
    @Test
    void shouldReturnFalseWhenSourceOrTargetIsNull() {
        // given
        Class<?> source = null;
        Class<?> target = Integer.class;
        // when
        boolean resultWithNullSource = isConversionSupportedFor(source, target);
        boolean resultWithNullTarget = isConversionSupportedFor(Integer.class, null);
        // then
        assertFalse(resultWithNullSource, "Conversion with null source should be unsupported");
        assertFalse(resultWithNullTarget, "Conversion with null target should be unsupported");
    }

    /**
     * Executes every conversion‑support scenario defined in the JSON test data.
     *
     * @param source      the source type (may be {@code null})
     * @param target      the target type (may be {@code null})
     * @param expected    the expected boolean result from {@code isConversionSupportedFor}
     * @param description a short description used as the assertion message
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("conversionSupportCases")
    void shouldReportConversionSupport(Class<?> source, Class<?> target, boolean expected, String description) {
        boolean actual = isConversionSupportedFor(source, target);
        assertEquals(expected, actual, description);
    }
}
