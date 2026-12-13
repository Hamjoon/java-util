package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toByte_Test {

    @Mock
    private Converter // Converter is not used by the method, a mock is sufficient
    mockConverter;

    /**
     * Provides combinations of {@link AtomicBoolean} values and the expected {@link Byte}
     * result according to {@link CommonValues#BYTE_ONE} and {@link CommonValues#BYTE_ZERO}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> normalConversionProvider() {
        return Stream.of(arguments(new AtomicBoolean(true), CommonValues.BYTE_ONE), arguments(new AtomicBoolean(false), CommonValues.BYTE_ZERO));
    }

    @Test
    void toByte_returnsOneWhenAtomicBooleanTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Byte result = AtomicBooleanConversions.toByte(source, mockConverter);
        // then
        assertEquals(CommonValues.BYTE_ONE, result, "Expected BYTE_ONE when AtomicBoolean is true");
    }

    @Test
    void toByte_returnsZeroWhenAtomicBooleanFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Byte result = AtomicBooleanConversions.toByte(source, mockConverter);
        // then
        assertEquals(CommonValues.BYTE_ZERO, result, "Expected BYTE_ZERO when AtomicBoolean is false");
    }

    @Test
    void toByte_throwsNullPointerExceptionWhenSourceIsNull() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toByte(source, mockConverter), "Expected NullPointerException when source is null");
    }

    @Test
    void toByte_throwsClassCastExceptionWhenSourceIsNotAtomicBoolean() {
        // given
        Object source = "not an atomic boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toByte(source, mockConverter), "Expected ClassCastException when source is not an AtomicBoolean");
    }

    @ParameterizedTest(name = "toByte({0}) should return {1}")
    @MethodSource("normalConversionProvider")
    void toByte_returnsExpectedByteForAtomicBoolean(AtomicBoolean source, Byte expected) {
        // when
        Byte result = AtomicBooleanConversions.toByte(source, mockConverter);
        // then
        assertEquals(expected, result, () -> "Expected " + expected + " when AtomicBoolean is " + source.get());
    }

    @Test
    void toByte_ignoresConverterEvenIfItThrows() {
        // given: a Converter mock that throws on any method invocation.
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Byte result = AtomicBooleanConversions.toByte(source, throwingConverter);
        // then
        assertEquals(CommonValues.BYTE_ONE, result, "Even a throwing Converter must be ignored; result should be BYTE_ONE.");
    }
}
