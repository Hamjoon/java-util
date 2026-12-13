package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Date;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toAtomicBoolean_Test {

    /**
     * Shared options for all Converter instances
     */
    private static ConverterOptions sharedOptions;

    /**
     * Converter used in each test
     */
    private Converter converter;

    /* -----------------------------------------------------------
     *  Lifecycle methods
     * ----------------------------------------------------------- */
    @BeforeAll
    static void setupBeforeAll() {
        // No special global resources – just create a default options instance
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        sharedOptions = new ConverterOptions() {
        };
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Converter for every test guarantees isolation
        converter = new Converter(sharedOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the current test; placeholder for future resources
        converter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared options reference
        sharedOptions = null;
    }

    /**
     * Supplies the normal conversion test data.
     *
     * The data mirrors the JSON test cases that do not involve a custom
     * {@link Converter}.  Values that need special construction (e.g. {@link BigInteger})
     * are built directly in Java.
     */
    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// null → false
        Arguments.of(null, false), // Boolean literals
        Arguments.of(Boolean.TRUE, true), Arguments.of(Boolean.FALSE, false), // Numeric primitives
        Arguments.of(0, false), Arguments.of(123, true), Arguments.of(42L, true), Arguments.of(-7, true), Arguments.of(3.1415, true), // String literals (case‑insensitive)
        Arguments.of("true", true), Arguments.of("FALSE", false), Arguments.of("TrUe", true), // whitespace is not trimmed – still false
        Arguments.of(" false ", false), // empty string → false
        Arguments.of("", false), // numeric string not recognised → false
        Arguments.of("1", false), Arguments.of("0", false), // Unrecognised string
        Arguments.of("yes", false), // BigInteger / BigDecimal
        Arguments.of(BigInteger.ZERO, false), Arguments.of(new BigInteger("12345678901234567890"), true), Arguments.of(BigDecimal.ZERO, false), Arguments.of(new BigDecimal("2.71828"), true));
    }

    /**
     * Supplies source objects that the default {@link Converter} cannot handle,
     * expecting an {@link IllegalArgumentException}.
     */
    private static Stream<Arguments> exceptionalConversionProvider() {
        return Stream.of(// java.util.Date (unsupported)
        Arguments.of(Date.from(Instant.parse("2023-01-01T00:00:00Z")), IllegalArgumentException.class), // Array (unsupported)
        Arguments.of(new int[] { 1, 2, 3 }, IllegalArgumentException.class));
    }

    @Test
    void shouldConvertBooleanTrueToAtomicBoolean() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        // then
        assertNotNull(result, "Resulting AtomicBoolean must not be null");
        assertTrue(result.get(), "AtomicBoolean should contain true");
    }

    @Test
    void shouldConvertBooleanFalseToAtomicBoolean() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        // then
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should contain false");
    }

    @Test
    void shouldConvertStringTrueToAtomicBoolean() {
        // given
        String source = "true";
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        // then
        assertNotNull(result);
        assertTrue(result.get(), "String \"true\" should be converted to true");
    }

    @Test
    void shouldConvertStringFalseToAtomicBoolean() {
        // given
        String source = "false";
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        // then
        assertNotNull(result);
        assertFalse(result.get(), "String \"false\" should be converted to false");
    }

    @Test
    void shouldTreatNullSourceAsFalse() {
        // given
        Object source = null;
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        // then
        assertNotNull(result);
        assertFalse(result.get(), "Null source must be converted to false according to Converter contract");
    }

    @Test
    void shouldConvertNumericZeroToAtomicBooleanFalse() {
        // given
        Integer source = 0;
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        // then
        assertNotNull(result);
        assertFalse(result.get(), "Numeric zero should be converted to false");
    }

    @Test
    void shouldConvertNumericNonZeroToAtomicBooleanTrue() {
        // given
        Integer source = 42;
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        // then
        assertNotNull(result);
        assertTrue(result.get(), "Any non‑zero number should be converted to true");
    }

    /**
     * Parameterised test that checks the boolean value wrapped by the returned
     * {@link AtomicBoolean} for a wide range of source objects.
     *
     * The expected boolean is derived from the contract of {@code toBoolean}.
     */
    @ParameterizedTest(name = "[{index}] from={0} ⇒ expected={1}")
    @MethodSource("normalConversionProvider")
    void shouldConvertVariousSourcesToAtomicBoolean(Object from, boolean expected) {
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(from, converter);
        // then
        assertNotNull(result, "Result must never be null");
        assertEquals(expected, result.get(), () -> "Conversion of [" + from + "] should yield " + expected);
    }

    @Test
    void customConverterReturningTrueShouldForceTrue() {
        // given – a dummy source object and a mock converter that returns Boolean.TRUE
        Object source = new Object();
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Boolean.class))).thenReturn(Boolean.TRUE);
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, mockConverter);
        // then
        assertTrue(result.get(), "Custom converter returning true must produce AtomicBoolean(true)");
    }

    @Test
    void customConverterReturningFalseShouldForceFalse() {
        // given – a dummy source object and a mock converter that returns Boolean.FALSE
        Object source = new Object();
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Boolean.class))).thenReturn(Boolean.FALSE);
        // when
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, mockConverter);
        // then
        assertFalse(result.get(), "Custom converter returning false must produce AtomicBoolean(false)");
    }

    @Test
    void customConverterReturningNullShouldPropagateNullPointerException() {
        // given – a dummy source object and a mock converter that returns null
        Object source = new Object();
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Boolean.class))).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toAtomicBoolean(source, mockConverter), "A null Boolean result should cause NPE when unboxed");
    }

    @Test
    void customConverterThrowingRuntimeExceptionShouldPropagateIt() {
        // given – a dummy source object and a mock converter that throws RuntimeException
        Object source = new Object();
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Boolean.class))).thenThrow(new RuntimeException("converter failure"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CharacterConversions.toAtomicBoolean(source, mockConverter));
        assertEquals("converter failure", ex.getMessage());
    }

    @Test
    void customConverterThrowingCheckedExceptionShouldBeWrappedInRuntimeException() {
        // given – a dummy source object and a mock converter that throws a checked exception
        Object source = new Object();
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Boolean.class))).thenThrow(new java.io.IOException("checked IO failure"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CharacterConversions.toAtomicBoolean(source, mockConverter));
        assertTrue(ex.getCause() instanceof java.io.IOException, "Checked exception should be wrapped inside a RuntimeException");
    }

    @Test
    void customConverterReturningStringShouldResultInClassCastException() {
        // given – a dummy source object and a mock converter that returns a String
        Object source = new Object();
        Converter mockConverter = mock(Converter.class);
        // Force a compile‑time compatible return type by casting the String to Boolean.
        when(mockConverter.convert(any(), eq(Boolean.class))).thenReturn((Boolean) (Object) "notABoolean");
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toAtomicBoolean(source, mockConverter), "Returning a non‑Boolean should cause ClassCastException when unboxed");
    }

    @ParameterizedTest(name = "[{index}] from={0} ⇒ throws {1}")
    @MethodSource("exceptionalConversionProvider")
    void shouldThrowForUnsupportedSources(Object from, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> CharacterConversions.toAtomicBoolean(from, converter), () -> "Conversion of [" + from + "] should throw " + expectedException.getSimpleName());
    }
}
