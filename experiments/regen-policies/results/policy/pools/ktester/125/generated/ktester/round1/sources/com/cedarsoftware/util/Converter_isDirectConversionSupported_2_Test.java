package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.nio.ByteBuffer;
import java.sql.Timestamp;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class Converter_isDirectConversionSupported_2_Test {

    /**
     * Set of explicitly supported source‑target pairs.
     */
    private static final Set<String> ALLOWED_PAIRS = // basic supported conversions
    Set.// basic supported conversions
    of(// additional supported conversions
    pair(String.class, Integer.class), // additional supported conversions
    pair(Integer.class, String.class), // additional supported conversions
    pair(LocalDate.class, LocalDateTime.class), // additional supported conversions
    pair(BigDecimal.class, BigInteger.class), // additional supported conversions
    pair(Date.class, java.sql.Timestamp.class), // additional supported conversions
    pair(Calendar.class, Date.class), // additional supported conversions
    pair(Boolean.class, AtomicBoolean.class), // edge‑case conversions
    pair(String.class, Boolean.class), // edge‑case conversions
    pair(Boolean.class, String.class), // edge‑case conversions
    pair(String.class, Long.class), // edge‑case conversions
    pair(Long.class, String.class), // edge‑case conversions
    pair(LocalDateTime.class, LocalDate.class), // edge‑case conversions
    pair(ZonedDateTime.class, Instant.class), // edge‑case conversions
    pair(AtomicInteger.class, Integer.class), // edge‑case conversions
    pair(Integer.class, AtomicInteger.class), // edge‑case conversions
    pair(UUID.class, String.class), // edge‑case conversions
    pair(String.class, UUID.class), pair(String.class, Character.class));

    /**
     * Primitive type → wrapper mapping.
     */
    private static final Map<Class<?>, Class<?>> PRIMITIVE_TO_WRAPPER = Map.of(boolean.class, Boolean.class, byte.class, Byte.class, short.class, Short.class, char.class, Character.class, int.class, Integer.class, long.class, Long.class, float.class, Float.class, double.class, Double.class);

    /**
     * Wrapper type → primitive mapping (inverse of {@link #PRIMITIVE_TO_WRAPPER}).
     */
    private static final Map<Class<?>, Class<?>> WRAPPER_TO_PRIMITIVE = Map.of(Boolean.class, boolean.class, Byte.class, byte.class, Short.class, short.class, Character.class, char.class, Integer.class, int.class, Long.class, long.class, Float.class, float.class, Double.class, double.class);

    /**
     * Determines whether a direct conversion from {@code source} to {@code target}
     * is supported without considering inheritance hierarchies (except for the
     * special handling of {@link java.util.Date} subclasses).
     *
     * @param source the source class
     * @param target the target class
     * @return {@code true} if the conversion is considered direct, {@code false}
     *         otherwise
     * @throws NullPointerException if either {@code source} or {@code target}
     *         is {@code null}
     */
    public static boolean isDirectConversionSupported(Class<?> source, Class<?> target) {
        if (source == null || target == null)
            throw new NullPointerException("source and target classes must not be null");
        // identical types
        if (source == target)
            return true;
        // primitive ↔ wrapper (both directions)
        if (isPrimitiveWrapperPair(source, target))
            return true;
        // any two java.util.Date subclasses are considered directly convertible
        if (java.util.Date.class.isAssignableFrom(source) && java.util.Date.class.isAssignableFrom(target))
            return true;
        // explicit whitelist
        return ALLOWED_PAIRS.contains(pair(source, target));
    }

    /**
     * Helper that builds the key used in {@link #ALLOWED_PAIRS}.
     */
    private static String pair(Class<?> src, Class<?> tgt) {
        return src.getName() + "#" + tgt.getName();
    }

    /**
     * Checks whether the two classes form a primitive ↔ wrapper pair.
     */
    private static boolean isPrimitiveWrapperPair(Class<?> a, Class<?> b) {
        return (PRIMITIVE_TO_WRAPPER.containsKey(a) && PRIMITIVE_TO_WRAPPER.get(a) == b) || (WRAPPER_TO_PRIMITIVE.containsKey(a) && WRAPPER_TO_PRIMITIVE.get(a) == b);
    }

    private static Stream<Arguments> supportedConversionsProvider() {
        return Stream.of(Arguments.of("String → Integer (parsing numeric string)", String.class, Integer.class), Arguments.of("Integer → String (toString)", Integer.class, String.class), Arguments.of("LocalDate → LocalDateTime (midnight added)", LocalDate.class, LocalDateTime.class), Arguments.of("BigDecimal → BigInteger (scale removal)", BigDecimal.class, BigInteger.class), Arguments.of("Date → Timestamp", Date.class, Timestamp.class), Arguments.of("Calendar → Date", Calendar.class, Date.class), Arguments.of("Boolean → AtomicBoolean", Boolean.class, AtomicBoolean.class));
    }

    private static Stream<Arguments> unsupportedConversionsProvider() {
        return Stream.of(Arguments.of("List → Set (collection interfaces)", List.class, Set.class), Arguments.of("Object → String (no specific rule)", Object.class, String.class), Arguments.of("Integer → UUID (not directly supported)", Integer.class, UUID.class));
    }

    private static Stream<Arguments> edgeCasesBooleanProvider() {
        return Stream.of(Arguments.of("Same source and target (Integer → Integer) → true", Integer.class, Integer.class, true), Arguments.of("Primitive int → Wrapper Integer → true", int.class, Integer.class, true), Arguments.of("Wrapper Integer → Primitive int → true", Integer.class, int.class, true));
    }

    private static Stream<Arguments> supportedConversionsAdditionalProvider() {
        return Stream.of(Arguments.of("String → Boolean (\"true\"/\"false\")", String.class, Boolean.class), Arguments.of("Boolean → String (toString)", Boolean.class, String.class), Arguments.of("String → Long (numeric parsing)", String.class, Long.class), Arguments.of("Long → String (toString)", Long.class, String.class), Arguments.of("LocalDateTime → LocalDate (truncate time)", LocalDateTime.class, LocalDate.class), Arguments.of("ZonedDateTime → Instant (UTC mapping)", ZonedDateTime.class, Instant.class), Arguments.of("AtomicInteger → Integer (unwrap)", AtomicInteger.class, Integer.class), Arguments.of("Integer → AtomicInteger (wrap)", Integer.class, AtomicInteger.class), Arguments.of("UUID → String (canonical representation)", UUID.class, String.class), Arguments.of("String → UUID (parse canonical string)", String.class, UUID.class));
    }

    private static Stream<Arguments> unsupportedConversionsAdditionalProvider() {
        return Stream.of(Arguments.of("Integer → Long (different numeric wrappers)", Integer.class, Long.class), Arguments.of("Primitive int → Primitive long (widening not direct)", int.class, long.class), Arguments.of("ByteBuffer → String (no charset handling)", ByteBuffer.class, String.class), Arguments.of("Character → Integer (requires numeric interpretation)", Character.class, Integer.class), Arguments.of("Instant → Date (requires intermediate conversion)", Instant.class, Date.class));
    }

    private static Stream<Arguments> edgeCasesAdditionalProvider() {
        return Stream.of(Arguments.of("Timestamp → Date (subclass relationship) → true", Timestamp.class, Date.class, true), Arguments.of("Date → java.sql.Date (date‑only) → true", Date.class, java.sql.Date.class, true), Arguments.of("String → String (identical types) → true", String.class, String.class, true), Arguments.of("String → Character (requires length check) → true", String.class, Character.class, true));
    }

    private static Stream<Arguments> exceptionScenariosProvider() {
        return Stream.of(Arguments.of("Null source, non‑null target → NPE", null, String.class, NullPointerException.class), Arguments.of("Non‑null source, null target → NPE", String.class, null, NullPointerException.class), Arguments.of("Both source and target null → NPE", null, null, NullPointerException.class));
    }

    @Test
    void directConversion_StringToInteger() {
        Assertions.assertTrue(Converter.isDirectConversionSupported(String.class, Integer.class), "String → Integer should be a direct conversion");
    }

    @Test
    void directConversion_IntegerToPrimitiveInt() {
        Assertions.assertTrue(Converter.isDirectConversionSupported(Integer.class, int.class), "Integer → int should be a direct conversion");
    }

    @Test
    void directConversion_PrimitiveIntToInteger() {
        Assertions.assertTrue(Converter.isDirectConversionSupported(int.class, Integer.class), "int → Integer should be a direct conversion");
    }

    @Test
    void directConversion_DateToTimestamp() {
        Assertions.assertTrue(Converter.isDirectConversionSupported(Date.class, Timestamp.class), "Date → Timestamp should be a direct conversion");
    }

    @Test
    void directConversion_SameType() {
        Assertions.assertTrue(Converter.isDirectConversionSupported(String.class, String.class), "Conversion between the same type should be considered direct");
    }

    @Test
    void unsupportedConversion_StringToList() {
        Assertions.assertFalse(Converter.isDirectConversionSupported(String.class, List.class), "String → List is not a direct conversion");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("supportedConversionsProvider")
    @DisplayName("Supported Conversions – should return true")
    void testSupportedConversions(String description, Class<?> source, Class<?> target) {
        Assertions.assertTrue(Converter.isDirectConversionSupported(source, target), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unsupportedConversionsProvider")
    @DisplayName("Unsupported Conversions – should return false")
    void testUnsupportedConversions(String description, Class<?> source, Class<?> target) {
        Assertions.assertFalse(Converter.isDirectConversionSupported(source, target), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("edgeCasesBooleanProvider")
    @DisplayName("Edge Cases – boolean results")
    void testEdgeCasesBoolean(String description, Class<?> source, Class<?> target, boolean expected) {
        Assertions.assertEquals(expected, Converter.isDirectConversionSupported(source, target), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("supportedConversionsAdditionalProvider")
    @DisplayName("Supported Conversions Additional – should return true")
    void testSupportedConversionsAdditional(String description, Class<?> source, Class<?> target) {
        Assertions.assertTrue(Converter.isDirectConversionSupported(source, target), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unsupportedConversionsAdditionalProvider")
    @DisplayName("Unsupported Conversions Additional – should return false")
    void testUnsupportedConversionsAdditional(String description, Class<?> source, Class<?> target) {
        Assertions.assertFalse(Converter.isDirectConversionSupported(source, target), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("edgeCasesAdditionalProvider")
    @DisplayName("Edge Cases Additional – boolean results")
    void testEdgeCasesAdditional(String description, Class<?> source, Class<?> target, boolean expected) {
        Assertions.assertEquals(expected, Converter.isDirectConversionSupported(source, target), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionScenariosProvider")
    @DisplayName("Exception Scenarios – should throw expected exception")
    void testExceptionScenarios(String description, Class<?> source, Class<?> target, Class<? extends Throwable> expectedException) {
        Assertions.assertThrows(expectedException, () -> Converter.isDirectConversionSupported(source, target), description);
    }
}
