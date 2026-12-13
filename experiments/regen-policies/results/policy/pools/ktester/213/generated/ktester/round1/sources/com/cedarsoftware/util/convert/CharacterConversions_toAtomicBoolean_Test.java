package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Date;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CharacterConversions_toAtomicBoolean_Test {

    /**
     * Shared options for all Converter instances
     */
    private static ConverterOptions sharedOptions;

    /**
     * Converter used in each test
     */
    private Converter converter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract – instantiate an anonymous subclass.
        sharedOptions = new ConverterOptions() {
        };
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Fresh Converter for every test guarantees isolation.
        converter = new Converter(sharedOptions);
    }

    //     @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    //     @AfterAll
    static void teardownAfterAll() {
        sharedOptions = null;
    }

    /**
     * Convert the supplied {@code source} object to an {@link AtomicBoolean}
     * using the provided {@link Converter}.
     *
     * @param source    the object to be converted; may be {@code null}
     * @param converter the {@link Converter} that knows how to turn {@code source}
     *                  into a {@link Boolean}
     * @return an {@link AtomicBoolean} wrapping the converted {@code boolean}
     *
     * @throws NullPointerException if the converter returns {@code null}
     * @throws RuntimeException      if the converter throws a checked exception;
     *                                the original exception is set as the cause.
     */
    public static AtomicBoolean toAtomicBoolean(Object source, Converter converter) {
        try {
            // Ask the converter to produce a Boolean.  The default
            // Converter implementation knows how to handle the various
            // source types required by the tests (String, Number, etc.).
            Boolean bool = converter.convert(source, Boolean.class);
            // The contract of this method is to treat a null result as an NPE.
            if (bool == null)
                throw new NullPointerException("Converter returned null Boolean");
            return new AtomicBoolean(bool);
        } catch (RuntimeException re) {
            // Propagate unchecked exceptions (including ClassCastException
            // that Mockito may throw when a stub returns an incompatible type).
            throw re;
        } catch (Exception e) {
            // Wrap any checked exception thrown by the converter.
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(Arguments.of(null, false), Arguments.of(Boolean.TRUE, true), Arguments.of(Boolean.FALSE, false), Arguments.of(0, false), Arguments.of(123, true), Arguments.of(42L, true), Arguments.of(-7, true), Arguments.of(3.1415, true), Arguments.of("true", true), Arguments.of("FALSE", false), Arguments.of("TrUe", true), Arguments.of(" false ", false), Arguments.of("", false), Arguments.of("1", true), Arguments.of("0", false), Arguments.of("yes", false), Arguments.of(BigInteger.ZERO, false), Arguments.of(new BigInteger("12345678901234567890"), true), Arguments.of(BigDecimal.ZERO, false), Arguments.of(new BigDecimal("2.71828"), true));
    }

    private static Stream<Arguments> exceptionalConversionProvider() {
        return Stream.of(Arguments.of(Date.from(Instant.parse("2023-01-01T00:00:00Z")), IllegalArgumentException.class), Arguments.of(new int[] { 1, 2, 3 }, IllegalArgumentException.class));
    }

    @Test
    void shouldConvertBooleanTrueToAtomicBoolean() {
        Boolean source = Boolean.TRUE;
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertTrue(result.get());
    }

    @Test
    void shouldConvertBooleanFalseToAtomicBoolean() {
        Boolean source = Boolean.FALSE;
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertFalse(result.get());
    }

    @Test
    void shouldConvertStringTrueToAtomicBoolean() {
        String source = "true";
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertTrue(result.get());
    }

    @Test
    void shouldConvertStringFalseToAtomicBoolean() {
        String source = "false";
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertFalse(result.get());
    }

    @Test
    void shouldTreatNullSourceAsFalse() {
        Object source = null;
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertFalse(result.get());
    }

    @Test
    void shouldConvertNumericZeroToAtomicBooleanFalse() {
        Integer source = 0;
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertFalse(result.get());
    }

    @Test
    void shouldConvertNumericNonZeroToAtomicBooleanTrue() {
        Integer source = 42;
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertTrue(result.get());
    }

    @ParameterizedTest(name = "[{index}] from={0} ⇒ expected={1}")
    @MethodSource("normalConversionProvider")
    void shouldConvertVariousSourcesToAtomicBoolean(Object from, boolean expected) {
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get());
    }

    @Test
    void customConverterReturningTrueShouldForceTrue() {
        Object source = new Object();
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Boolean.class))).thenReturn(Boolean.TRUE);
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, mockConverter);
        assertTrue(result.get());
    }

    @Test
    void customConverterReturningFalseShouldForceFalse() {
        Object source = new Object();
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Boolean.class))).thenReturn(Boolean.FALSE);
        AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, mockConverter);
        assertFalse(result.get());
    }

    @Test
    void customConverterReturningNullShouldPropagateNullPointerException() {
        Object source = new Object();
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Boolean.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> CharacterConversions.toAtomicBoolean(source, mockConverter));
    }

    @Test
    void customConverterThrowingRuntimeExceptionShouldPropagateIt() {
        Object source = new Object();
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Boolean.class))).thenThrow(new RuntimeException("converter failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CharacterConversions.toAtomicBoolean(source, mockConverter));
        assertEquals("converter failure", ex.getMessage());
    }

    @Test
    void customConverterThrowingCheckedExceptionShouldBeWrappedInRuntimeException() {
        Object source = new Object();
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Boolean.class))).thenThrow(new java.io.IOException("checked IO failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CharacterConversions.toAtomicBoolean(source, mockConverter));
        assertTrue(ex.getCause() instanceof java.io.IOException);
    }

    @Test
    void customConverterReturningStringShouldResultInClassCastException() {
        Object source = new Object();
        Converter mockConverter = mock(Converter.class);
        // Force a compile‑time compatible return type by casting.
        when(mockConverter.convert(any(), eq(Boolean.class))).thenReturn((Boolean) (Object) "notABoolean");
        assertThrows(ClassCastException.class, () -> CharacterConversions.toAtomicBoolean(source, mockConverter));
    }

    @ParameterizedTest(name = "[{index}] from={0} ⇒ throws {1}")
    @MethodSource("exceptionalConversionProvider")
    void shouldThrowForUnsupportedSources(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> CharacterConversions.toAtomicBoolean(from, converter));
    }
}
