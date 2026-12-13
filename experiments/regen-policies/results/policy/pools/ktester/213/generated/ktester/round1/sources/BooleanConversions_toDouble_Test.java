package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toDouble_Test {

    @Mock
    Converter // supplied to the method – not used internally
    mockConverter;

    private static Stream<Arguments> nonBooleanInputs() {
        return Stream.of(// String
        Arguments.of("true"), // Integer
        Arguments.of(123));
    }

    @Test
    void toDouble_true_returnsOne() {
        // given
        Boolean source = true;
        // when
        Double result = BooleanConversions.toDouble(source, mockConverter);
        // then
        assertEquals(1.0, result, "Boolean true should be converted to Double 1.0");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toDouble_false_returnsZero() {
        // given
        Boolean source = false;
        // when
        Double result = BooleanConversions.toDouble(source, mockConverter);
        // then
        assertEquals(0.0, result, "Boolean false should be converted to Double 0.0");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toDouble_null_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toDouble(source, mockConverter), "Passing null should result in NullPointerException");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toDouble_nonBoolean_throwsClassCastException() {
        // given
        Object source = "not a boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toDouble(source, mockConverter), "Passing a non‑Boolean should result in ClassCastException");
    }

    /**
     * Providing a non‑null {@link Converter} must not affect the result.
     * The mock is used as a concrete non‑null instance.
     */
    @ParameterizedTest(name = "[{index}] from={0}")
    @CsvSource({ "true, 1.0", "false, 0.0" })
    void toDouble_converterIgnored(boolean boolValue, double expected) {
        // given
        Boolean source = boolValue;
        // when
        Double result = BooleanConversions.toDouble(source, mockConverter);
        // then
        assertEquals(expected, result, "Converter argument is ignored; result should match boolean value");
        verifyNoInteractions(mockConverter);
    }
}
