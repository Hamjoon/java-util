package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toBigDecimal_Test {

    /**
     * Mocked Converter – the method under test does not call any Converter APIs.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> successfulConversionProvider() {
        // A mock that would throw on any method call – used to ensure the method never invokes it.
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new IllegalStateException("Converter should not be called");
        });
        return Stream.of(// Cached Boolean constants with a null converter
        Arguments.of(Boolean.TRUE, BigDecimal.ONE, null), Arguments.of(Boolean.FALSE, BigDecimal.ZERO, null), // Cached Boolean constants with a Mockito mock
        Arguments.of(Boolean.TRUE, BigDecimal.ONE, mock(Converter.class)), Arguments.of(Boolean.FALSE, BigDecimal.ZERO, mock(Converter.class)), // New Boolean instances (non‑cached) with a null converter
        Arguments.of(new Boolean(true), BigDecimal.ONE, null), Arguments.of(new Boolean(false), BigDecimal.ZERO, null), // New Boolean instances with a mock converter
        Arguments.of(new Boolean(true), BigDecimal.ONE, mock(Converter.class)), Arguments.of(new Boolean(false), BigDecimal.ZERO, mock(Converter.class)), // Boolean.valueOf(String) results
        Arguments.of(Boolean.valueOf("true"), BigDecimal.ONE, null), Arguments.of(Boolean.valueOf("false"), BigDecimal.ZERO, null), // Boolean.valueOf(String) with a mock converter
        Arguments.of(Boolean.valueOf("true"), BigDecimal.ONE, mock(Converter.class)), Arguments.of(Boolean.valueOf("false"), BigDecimal.ZERO, mock(Converter.class)), // Explicitly supplied throwing converter – should still work
        Arguments.of(Boolean.TRUE, BigDecimal.ONE, throwingConverter), Arguments.of(Boolean.FALSE, BigDecimal.ZERO, throwingConverter));
    }

    private static Stream<Arguments> exceptionalConversionProvider() {
        return Stream.of(// Wrong type – String
        Arguments.of("true", ClassCastException.class), // Wrong type – Integer
        Arguments.of(Integer.valueOf(1), ClassCastException.class));
    }

    @Test
    void toBigDecimal_whenTrue_returnsOne() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN
        BigDecimal result = BooleanConversions.toBigDecimal(source, mockConverter);
        // THEN
        assertEquals(BigDecimal.ONE, result, "true should be converted to BigDecimal.ONE");
        // Verify that the converter was never used.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toBigDecimal_whenFalse_returnsZero() {
        // GIVEN
        Boolean source = Boolean.FALSE;
        // WHEN
        BigDecimal result = BooleanConversions.toBigDecimal(source, mockConverter);
        // THEN
        assertEquals(BigDecimal.ZERO, result, "false should be converted to BigDecimal.ZERO");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toBigDecimal_whenNull_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toBigDecimal(source, mockConverter), "Passing null should result in NullPointerException because of the cast to Boolean");
        verifyNoInteractions(mockConverter);
    }

    /**
     * Parameterized test covering all scenarios where a {@link Boolean} (or a
     * Boolean‑producing factory method) should be converted to the correct
     * {@link BigDecimal}. The {@code converter} argument is varied between
     * {@code null}, a Mockito mock and a mock that would throw on any interaction.
     */
    @ParameterizedTest(name = "{index}: from={0}, converter={2} → expected={1}")
    @MethodSource("successfulConversionProvider")
    void toBigDecimal_successful(Object from, BigDecimal expected, Converter converter) {
        // WHEN
        BigDecimal result = BooleanConversions.toBigDecimal(from, converter);
        // THEN
        assertEquals(expected, result, () -> String.format("Conversion of %s should yield %s", from, expected));
        // The method must never touch the converter, regardless of its implementation.
        if (converter != null) {
            verifyNoInteractions(converter);
        }
    }

    @ParameterizedTest(name = "{index}: from={0} should throw {1}")
    @MethodSource("exceptionalConversionProvider")
    void toBigDecimal_invalidSource_throwsException(Object from, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> BooleanConversions.toBigDecimal(from, mockConverter), () -> String.format("Converting %s should throw %s", from, expectedException.getSimpleName()));
        verifyNoInteractions(mockConverter);
    }
}
