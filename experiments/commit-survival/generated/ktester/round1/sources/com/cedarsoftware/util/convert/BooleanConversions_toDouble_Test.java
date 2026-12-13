package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toDouble_Test {

    /**
     * Mocked Converter – the method under test does not use it.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> provideBooleanInputs() {
        return Stream.of(Arguments.of(Boolean.TRUE, CommonValues.DOUBLE_ONE), Arguments.of(Boolean.FALSE, CommonValues.DOUBLE_ZERO), Arguments.of(new Boolean(true), CommonValues.DOUBLE_ONE), Arguments.of(new Boolean(false), CommonValues.DOUBLE_ZERO));
    }

    @Test
    void toDouble_givenTrueBoolean_returnsOne() {
        // given
        Boolean input = Boolean.TRUE;
        // when
        Double result = BooleanConversions.toDouble(input, mockConverter);
        // then
        assertEquals(CommonValues.DOUBLE_ONE, result, "toDouble should return CommonValues.DOUBLE_ONE for Boolean.TRUE");
        // Verify that the converter was never touched.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toDouble_givenFalseBoolean_returnsZero() {
        // given
        Boolean input = Boolean.FALSE;
        // when
        Double result = BooleanConversions.toDouble(input, mockConverter);
        // then
        assertEquals(CommonValues.DOUBLE_ZERO, result, "toDouble should return CommonValues.DOUBLE_ZERO for Boolean.FALSE");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toDouble_givenNullBoolean_throwsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toDouble(input, mockConverter), "toDouble should throw NPE when the supplied object is null");
        verifyNoInteractions(mockConverter);
    }

    /**
     * Parameterised test covering:
     * <ul>
     *   <li>Boolean.TRUE (cached)</li>
     *   <li>Boolean.FALSE (cached)</li>
     *   <li>new Boolean(true) (non‑cached instance)</li>
     *   <li>new Boolean(false) (non‑cached instance)</li>
     * </ul>
     * The expected result is either {@link CommonValues#DOUBLE_ONE} or
     * {@link CommonValues#DOUBLE_ZERO} accordingly.
     */
    @ParameterizedTest(name = "{index}: from={0} → expected={1}")
    @MethodSource("provideBooleanInputs")
    void toDouble_givenBoolean_returnsExpected(Object from, Double expected) {
        // when
        Double result = BooleanConversions.toDouble(from, mockConverter);
        // then
        assertEquals(expected, result, () -> "toDouble should return " + expected + " for input " + from);
        verifyNoInteractions(mockConverter);
    }

    /* -------------------------------------------------------------
     *  Wrong type – should throw ClassCastException
     * ------------------------------------------------------------- */
    @Test
    void toDouble_givenNonBoolean_throwsClassCastException() {
        // given
        Object input = Integer.valueOf(42);
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toDouble(input, mockConverter), "toDouble should throw ClassCastException when the source is not a Boolean");
        verifyNoInteractions(mockConverter);
    }

    /* -------------------------------------------------------------
     *  Converter supplied but never used – even if it would throw
     * ------------------------------------------------------------- */
    @Test
    void toDouble_givenTrueBoolean_andThrowingConverter_returnsOne() {
        // given
        Boolean input = Boolean.TRUE;
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new IllegalStateException("Converter should not be called");
        });
        // when
        Double result = BooleanConversions.toDouble(input, throwingConverter);
        // then
        assertEquals(CommonValues.DOUBLE_ONE, result, "toDouble should ignore the converter and return ONE for Boolean.TRUE");
        // Verify that the converter was never invoked.
        verifyNoInteractions(throwingConverter);
    }

    @Test
    void toDouble_givenFalseBoolean_andThrowingConverter_returnsZero() {
        // given
        Boolean input = Boolean.FALSE;
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new IllegalStateException("Converter should not be called");
        });
        // when
        Double result = BooleanConversions.toDouble(input, throwingConverter);
        // then
        assertEquals(CommonValues.DOUBLE_ZERO, result, "toDouble should ignore the converter and return ZERO for Boolean.FALSE");
        verifyNoInteractions(throwingConverter);
    }
}