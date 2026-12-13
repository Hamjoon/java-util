package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toByte_Test {

    /**
     * Converter is not used by the method under test, but we provide a mock for completeness.
     */
    @Mock
    Converter converter;

    /**
     * A custom {@link AtomicBoolean} that throws a {@link RuntimeException}
     * from its {@code get()} method. Used to verify that {@code toByte}
     * does not swallow unexpected exceptions.
     */
    private static final class BadAtomicBoolean extends AtomicBoolean {

//         @Override
//         public boolean get() {
//             throw new RuntimeException("Artificial failure in get()");
//         }
    }

    /**
     * Supplies true and false {@link AtomicBoolean} instances together with the expected bytes.
     */
    private static Stream<Arguments> provideAtomicBooleanValues() {
        return Stream.of(Arguments.of(new AtomicBoolean(true), CommonValues.BYTE_ONE), Arguments.of(new AtomicBoolean(false), CommonValues.BYTE_ZERO));
    }

    /**
     * Supplies objects that are not {@link AtomicBoolean}.
     */
    private static Stream<Arguments> provideInvalidSources() {
        return Stream.of(Arguments.of(Integer.valueOf(42)), Arguments.of("some string"));
    }

    @Test
    @DisplayName("toByte returns BYTE_ONE when AtomicBoolean is true")
    void testToByteTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        Byte result = AtomicBooleanConversions.toByte(source, converter);
        assertEquals(Byte.valueOf((byte) 1), result, "Expected BYTE_ONE (1) for true AtomicBoolean");
    }

    @Test
    @DisplayName("toByte returns BYTE_ZERO when AtomicBoolean is false")
    void testToByteFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        Byte result = AtomicBooleanConversions.toByte(source, converter);
        assertEquals(Byte.valueOf((byte) 0), result, "Expected BYTE_ZERO (0) for false AtomicBoolean");
    }

    @Test
    @DisplayName("toByte throws NullPointerException when source is null")
    void testToByteNullSource() {
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toByte(null, converter), "Expected NullPointerException when source is null");
    }

    @Test
    @DisplayName("toByte throws ClassCastException when source is not an AtomicBoolean")
    void testToByteInvalidSourceType() {
        Object notAtomic = new Object();
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toByte(notAtomic, converter), "Expected ClassCastException for non‑AtomicBoolean source");
    }

    /**
     * Verifies that {@code toByte} returns the correct constant for both
     * {@code true} and {@code false} {@link AtomicBoolean} values.
     *
     * @param source   the {@link AtomicBoolean} to convert
     * @param expected the expected {@link Byte} result (BYTE_ONE or BYTE_ZERO)
     */
    @ParameterizedTest(name = "toByte({0}) → {1}")
    @MethodSource("provideAtomicBooleanValues")
    @DisplayName("toByte returns correct constant for true/false AtomicBoolean")
    void testToByteTrueFalse(AtomicBoolean source, Byte expected) {
        // The converter argument is irrelevant; we deliberately pass the mock.
        Byte result = AtomicBooleanConversions.toByte(source, converter);
        assertEquals(expected, result, () -> "Expected " + expected + " for AtomicBoolean value " + source.get());
    }

    @Test
    @DisplayName("toByte propagates RuntimeException thrown by AtomicBoolean#get")
    void testToByteExceptionFromAtomicBooleanGet() {
        // Create a mock AtomicBoolean that throws when get() is invoked.
        AtomicBoolean bad = mock(AtomicBoolean.class);
        when(bad.get()).thenThrow(new RuntimeException("Artificial failure in get()"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> AtomicBooleanConversions.toByte(bad, converter), "Expected RuntimeException to propagate from AtomicBoolean#get()");
        assertEquals("Artificial failure in get()", ex.getMessage(), "Exception message should match the one thrown by the mock");
    }
}