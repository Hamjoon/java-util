package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toAtomicBoolean_Test {

    /**
     * Shared {@link Converter} instance used for the tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Use a default options object.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    private static Stream<Arguments> directBooleanInputs() {
        return Stream.of(Arguments.of(Boolean.TRUE, null, true), Arguments.of(Boolean.FALSE, null, false));
    }

    private static Stream<Arguments> numericInputs() {
        return Stream.of(// int
        Arguments.of(Integer.valueOf(0), "int zero", false), Arguments.of(Integer.valueOf(42), "int non‑zero", true), // double
        Arguments.of(Double.valueOf(0.0), "double zero", false), Arguments.of(Double.valueOf(-3.14), "negative double", true), // long
        Arguments.of(Long.valueOf(0L), "long zero", false), Arguments.of(Long.valueOf(123L), "long non‑zero", true), // short
        Arguments.of((short) 0, "short zero", false), Arguments.of((short) 7, "short non‑zero", true), // byte
        Arguments.of((byte) 0, "byte zero", false), Arguments.of((byte) 5, "byte non‑zero", true), // BigInteger
        Arguments.of(new BigInteger("0"), "BigInteger zero", false), Arguments.of(new BigInteger("123456"), "BigInteger non‑zero", true), // BigDecimal
        Arguments.of(new BigDecimal("0.0"), "BigDecimal zero", false), Arguments.of(new BigDecimal("3.14"), "BigDecimal non‑zero", true));
    }

    private static Stream<Arguments> stringInputs() {
        return Stream.of(Arguments.of("true", "\"true\" (lower case)", true), Arguments.of("TRUE", "\"TRUE\" (upper case)", true), Arguments.of("yes", "\"yes\"", true), Arguments.of("1", "\"1\"", true), Arguments.of("false", "\"false\"", false), Arguments.of("no", "\"no\"", false), Arguments.of("0", "\"0\"", false), // additional variations
        Arguments.of("on", "\"on\"", true), Arguments.of("off", "\"off\"", false), Arguments.of("y", "\"y\"", true), Arguments.of("n", "\"n\"", false), Arguments.of("t", "\"t\"", true), Arguments.of("f", "\"f\"", false), Arguments.of("  true  ", "whitespace‑trimmed true", true), Arguments.of(" false ", "whitespace‑trimmed false", false), Arguments.of("2", "\"2\" (numeric string not zero)", true), Arguments.of("", "empty string", false), Arguments.of("   ", "string with only whitespace", false));
    }

    private static Stream<Arguments> atomicSources() {
        return Stream.of(Arguments.of(new AtomicBoolean(true), "AtomicBoolean true", true), Arguments.of(new AtomicBoolean(false), "AtomicBoolean false", false), Arguments.of(new AtomicInteger(0), "AtomicInteger zero", false), Arguments.of(new AtomicInteger(5), "AtomicInteger non‑zero", true), Arguments.of(new AtomicLong(0L), "AtomicLong zero", false), Arguments.of(new AtomicLong(10L), "AtomicLong non‑zero", true));
    }

    private static Stream<Arguments> unsupportedSources() {
        return Stream.of(Arguments.of(new Object(), "plain Object", IllegalArgumentException.class), Arguments.of(new int[] { 1, 2, 3 }, "int array", IllegalArgumentException.class), Arguments.of(UUID.randomUUID(), "UUID instance", IllegalArgumentException.class));
    }

    private static Stream<Arguments> unparsableStrings() {
        return Stream.of(Arguments.of("maybe", "maybe"), Arguments.of("yesno", "yesno"));
    }

    private static Stream<Arguments> specialFloatingPoints() {
        return Stream.of(Arguments.of(Double.NaN, "Double.NaN"), Arguments.of(Float.POSITIVE_INFINITY, "Float.POSITIVE_INFINITY"));
    }

    private static Converter mockConverterReturningTrue() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenReturn(Boolean.TRUE);
        return mock;
    }

    private static Converter mockConverterReturningFalse() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenReturn(Boolean.FALSE);
        return mock;
    }

    private static Converter mockConverterThrowingRuntimeException() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenThrow(new RuntimeException("Conversion error"));
        return mock;
    }

    private static Converter mockConverterThrowingCheckedException() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenThrow(new IOException("IO error"));
        return mock;
    }

    private static Converter mockConverterReturningInteger() {
        Converter mock = mock(Converter.class);
        // Force a wrong return type using an unchecked cast.
        when(mock.convert(any(), eq(Boolean.class))).thenReturn((Boolean) (Object) Integer.valueOf(1));
        return mock;
    }

    private static Converter mockConverterReturningStringTrue() {
        Converter mock = mock(Converter.class);
        // Force a wrong return type using an unchecked cast.
        when(mock.convert(any(), eq(Boolean.class))).thenReturn((Boolean) (Object) "true");
        return mock;
    }

    private static Converter mockConverterReturningNull() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenReturn(null);
        return mock;
    }

    private static Converter mockConverterReturningTrueForObject() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenReturn(Boolean.TRUE);
        return mock;
    }

    private static Converter mockConverterReturningFalseForObject() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenReturn(Boolean.FALSE);
        return mock;
    }

    @Test
    void toAtomicBoolean_givenBooleanTrue_returnsTrueAtomicBoolean() {
        // given
        Object source = Boolean.TRUE;
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertTrue(result.get(), "AtomicBoolean should contain true");
    }

    @Test
    void toAtomicBoolean_givenBooleanFalse_returnsFalseAtomicBoolean() {
        // given
        Object source = Boolean.FALSE;
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        // then
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should contain false");
    }

    @Test
    void toAtomicBoolean_givenStringTrue_returnsTrueAtomicBoolean() {
        // given
        Object source = "true";
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        // then
        assertNotNull(result);
        assertTrue(result.get(), "String \"true\" should be converted to true");
    }

    @Test
    void toAtomicBoolean_givenStringFalse_returnsFalseAtomicBoolean() {
        // given
        Object source = "false";
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        // then
        assertNotNull(result);
        assertFalse(result.get(), "String \"false\" should be converted to false");
    }

    @Test
    void toAtomicBoolean_givenNumericOne_returnsTrueAtomicBoolean() {
        // given
        Object source = Integer.valueOf(1);
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        // then
        assertNotNull(result);
        assertTrue(result.get(), "Numeric 1 should be interpreted as true");
    }

    @Test
    void toAtomicBoolean_givenNumericZero_returnsFalseAtomicBoolean() {
        // given
        Object source = Integer.valueOf(0);
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        // then
        assertNotNull(result);
        assertFalse(result.get(), "Numeric 0 should be interpreted as false");
    }

    @Test
    void toAtomicBoolean_givenNull_returnsFalseAtomicBoolean() {
        // given
        Object source = null;
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        // then
        assertNotNull(result);
        assertFalse(result.get(), "Null source must be converted to false");
    }

    @Test
    void toAtomicBoolean_givenUnsupportedType_throwsException() {
        // given
        // not convertible to boolean
        Object source = new Object();
        // when / then
        Assertions.assertThrows(RuntimeException.class, () -> CharacterConversions.toAtomicBoolean(source, converter), "Conversion of an unsupported type should result in an exception");
    }

    @ParameterizedTest(name = "Boolean input {0} → {2}")
    @MethodSource("directBooleanInputs")
    void toAtomicBoolean_directBoolean(Object from, Converter customConverter, boolean expected) {
        Converter used = customConverter != null ? customConverter : converter;
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(from, used);
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.get(), "AtomicBoolean value mismatch");
    }

    @ParameterizedTest(name = "Numeric input {0} ({1}) → {2}")
    @MethodSource("numericInputs")
    void toAtomicBoolean_numeric(Object from, String description, boolean expected) {
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), () -> "Numeric conversion failed for " + description);
    }

    @ParameterizedTest(name = "String input {0} → {2}")
    @MethodSource("stringInputs")
    void toAtomicBoolean_string(Object from, String description, boolean expected) {
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), () -> "String conversion failed for " + description);
    }

    @ParameterizedTest(name = "Atomic source {0} → {2}")
    @MethodSource("atomicSources")
    void toAtomicBoolean_atomicSource(Object from, String description, boolean expected) {
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), () -> "Atomic source conversion failed for " + description);
    }

    @Test
    void toAtomicBoolean_nullSource_customConverterReturnsTrue() {
        Converter mock = mockConverterReturningTrue();
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(null, mock);
        assertNotNull(result);
        assertTrue(result.get(), "Mock converter returned true");
    }

    @Test
    void toAtomicBoolean_nullSource_customConverterReturnsFalse() {
        Converter mock = mockConverterReturningFalse();
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(null, mock);
        assertNotNull(result);
        assertFalse(result.get(), "Mock converter returned false");
    }

    @Test
    void toAtomicBoolean_converterThrowsRuntimeException() {
        Converter mock = mockConverterThrowingRuntimeException();
        assertThrows(RuntimeException.class, () -> CharacterConversions.toAtomicBoolean(null, mock), "RuntimeException should be propagated");
    }

    @Test
    void toAtomicBoolean_converterThrowsCheckedException() {
        Converter mock = mockConverterThrowingCheckedException();
        assertThrows(IOException.class, () -> CharacterConversions.toAtomicBoolean(null, mock), "Checked IOException should be propagated");
    }

    @Test
    void toAtomicBoolean_converterReturnsInteger() {
        Converter mock = mockConverterReturningInteger();
        assertThrows(ClassCastException.class, () -> CharacterConversions.toAtomicBoolean("any", mock), "Returning non‑Boolean should cause ClassCastException");
    }

    @Test
    void toAtomicBoolean_converterReturnsStringTrue() {
        Converter mock = mockConverterReturningStringTrue();
        assertThrows(ClassCastException.class, () -> CharacterConversions.toAtomicBoolean(null, mock), "Returning String instead of Boolean should cause ClassCastException");
    }

    @Test
    void toAtomicBoolean_converterReturnsNull() {
        Converter mock = mockConverterReturningNull();
        assertThrows(NullPointerException.class, () -> CharacterConversions.toAtomicBoolean("irrelevant", mock), "Returning null should cause NullPointerException");
    }

    @ParameterizedTest(name = "Unsupported source {0} → {2}")
    @MethodSource("unsupportedSources")
    void toAtomicBoolean_unsupportedSource(Object from, String description, Class<? extends Throwable> expected) {
        assertThrows(expected, () -> CharacterConversions.toAtomicBoolean(from, converter), () -> "Expected " + expected.getSimpleName() + " for " + description);
    }

    @ParameterizedTest(name = "Unparsable string \"{0}\" → IllegalArgumentException")
    @MethodSource("unparsableStrings")
    void toAtomicBoolean_unparsableString(String source, String description) {
        assertThrows(IllegalArgumentException.class, () -> CharacterConversions.toAtomicBoolean(source, converter), () -> "String \"" + description + "\" should be illegal");
    }

    @ParameterizedTest(name = "Special floating‑point value {0} → IllegalArgumentException")
    @MethodSource("specialFloatingPoints")
    void toAtomicBoolean_specialFloatingPoint(Object source, String description) {
        assertThrows(IllegalArgumentException.class, () -> CharacterConversions.toAtomicBoolean(source, converter), () -> description + " should be rejected");
    }

    @Test
    void toAtomicBoolean_nullSource_nullConverter_defaultsToFalse() {
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(null, null);
        assertNotNull(result);
        assertFalse(result.get(), "Both source and converter null should yield false");
    }

    @Test
    void toAtomicBoolean_customObject_converterReturnsTrue() {
        Converter mock = mockConverterReturningTrueForObject();
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(new Object(), mock);
        assertNotNull(result);
        assertTrue(result.get(), "Custom converter returned true for object");
    }

    @Test
    void toAtomicBoolean_customObject_converterReturnsFalse() {
        Converter mock = mockConverterReturningFalseForObject();
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(new Object(), mock);
        assertNotNull(result);
        assertFalse(result.get(), "Custom converter returned false for object");
    }
}