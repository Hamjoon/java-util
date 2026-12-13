package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toAtomicInteger_Test {

    /**
     * The Converter is not used by the method under test, but we provide a mock to satisfy the signature.
     */
    @Mock
    private Converter converter;

    /**
     * The Converter is not used by the method under test, but we provide a mock to satisfy the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple holder for parameterised test arguments.
     */
    private static final class ArgumentsHolder {

        final AtomicBoolean source;

        final int expected;

        final String description;

        ArgumentsHolder(AtomicBoolean source, int expected, String description) {
            this.source = source;
            this.expected = expected;
            this.description = description;
        }

        public AtomicBoolean getSource() {
            return source;
        }

        public int getExpected() {
            return expected;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * An AtomicBoolean whose {@code get()} method always throws {@link IllegalStateException}.
     */
    private static class ThrowingAtomicBoolean extends AtomicBoolean {

        ThrowingAtomicBoolean(boolean initialValue) {
            super(initialValue);
        }

//         @Override
//         public boolean get() {
//             throw new IllegalStateException("Forced exception from get()");
//         }
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for the normal true/false conversion cases
     * ------------------------------------------------------------- */
//     private static Stream<ArgumentsHolder> validBooleanProvider() {
//         return Stream.of(Arguments.of(new AtomicBoolean(true), 1, "true"), Arguments.of(new AtomicBoolean(false), 0, "false"));
//     }

    /**
     * Creates a Converter implementation that throws on any method call.
     */
    private static Converter createThrowingConverter() {
        // Mockito mock that throws UnsupportedOperationException for any invoked method
        return mock(Converter.class, invocation -> {
            throw new UnsupportedOperationException("Method not supported");
        });
    }

    @Test
    void toAtomicInteger_whenAtomicBooleanTrue_returnsOne() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result, "Result should never be null");
        assertEquals(1, result.get(), "AtomicBoolean true should map to AtomicInteger value 1");
    }

    @Test
    void toAtomicInteger_whenAtomicBooleanFalse_returnsZero() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.get(), "AtomicBoolean false should map to AtomicInteger value 0");
    }

    @Test
    void toAtomicInteger_whenSourceIsNotAtomicBoolean_throwsClassCastException() {
        // given
        Object source = "not an atomic boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toAtomicInteger(source, converter), "Passing a non‑AtomicBoolean should result in ClassCastException");
    }

    @Test
    void toAtomicInteger_whenSourceIsNull_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toAtomicInteger(source, converter), "Passing null should result in NullPointerException when the method attempts to call get()");
    }

    @ParameterizedTest(name = "toAtomicInteger when source is {2} should return {1}")
    @MethodSource("validBooleanProvider")
    void toAtomicInteger_validBooleanValues(AtomicBoolean source, int expected, String description) {
        // when
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(source, mockConverter);
        // then
        assertNotNull(result, "Result should never be null");
        assertEquals(expected, result.get(), "AtomicBoolean " + description + " should map to AtomicInteger value " + expected);
    }

    /* -------------------------------------------------------------
     *  Verify that the returned AtomicInteger is a new independent instance
     * ------------------------------------------------------------- */
    @Test
    void toAtomicInteger_returnsIndependentInstance() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(source, mockConverter);
        // mutate the original source after conversion
        source.set(false);
        // then
        assertEquals(1, result.get(), "The returned AtomicInteger must retain the original boolean value even after the source changes");
    }

    /* -------------------------------------------------------------
     *  Non‑null Converter is ignored – we use a Converter that would throw
     *  if any of its methods were called.
     * ------------------------------------------------------------- */
    @Test
    void toAtomicInteger_nonNullConverterIgnored_false() {
        Converter throwingConverter = createThrowingConverter();
        AtomicBoolean source = new AtomicBoolean(false);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(source, throwingConverter);
        assertNotNull(result);
        assertEquals(0, result.get(), "Even with a throwing Converter, false should map to 0");
    }

    @Test
    void toAtomicInteger_nonNullConverterIgnored_true() {
        Converter throwingConverter = createThrowingConverter();
        AtomicBoolean source = new AtomicBoolean(true);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(source, throwingConverter);
        assertNotNull(result);
        assertEquals(1, result.get(), "Even with a throwing Converter, true should map to 1");
    }

    /* -------------------------------------------------------------
     *  Behaviour when the source AtomicBoolean's get() throws
     * ------------------------------------------------------------- */
    @Test
    void toAtomicInteger_whenAtomicBooleanGetThrows_propagatesException() {
        AtomicBoolean throwing = mock(AtomicBoolean.class);
        when(throwing.get()).thenThrow(new IllegalStateException("Forced exception from get()"));
        assertThrows(IllegalStateException.class, () -> AtomicBooleanConversions.toAtomicInteger(throwing, mockConverter), "Exception from AtomicBoolean.get() must be propagated");
    }

    @Test
    void toAtomicInteger_whenAtomicBooleanGetThrows_andNonNullConverter_propagatesException() {
        AtomicBoolean throwing = mock(AtomicBoolean.class);
        when(throwing.get()).thenThrow(new IllegalStateException("Forced exception from get()"));
        Converter throwingConverter = createThrowingConverter();
        assertThrows(IllegalStateException.class, () -> AtomicBooleanConversions.toAtomicInteger(throwing, throwingConverter), "Exception from AtomicBoolean.get() must be propagated even when a Converter is supplied");
    }

    /* -------------------------------------------------------------
     *  Invalid source type handling
     * ------------------------------------------------------------- */
    @Test
    void toAtomicInteger_whenSourceIsPlainBoolean_throwsClassCastException() {
        Object source = Boolean.TRUE;
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toAtomicInteger(source, mockConverter), "Providing a plain Boolean should trigger a ClassCastException");
    }

    @Test
    void toAtomicInteger_whenSourceIsString_throwsClassCastException() {
        Object source = "some string";
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toAtomicInteger(source, mockConverter), "Providing a String should trigger a ClassCastException");
    }
}