package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toAtomicInteger_Test {

//     @Mock
    private Converter // not used by the method, but required by the signature
    mockConverter;

    /**
     * A non‑null {@link Converter} instance required by the method signature.
     */
    private Converter converter;

    /**
     * Minimal dummy implementation of {@link Converter} used for tests that require a
     * non‑null instance but do not rely on any behaviour.
     */
//     private static class DummyConverter extends Converter {
        // No additional behaviour needed for the tests.
    }

    /**
     * Simple holder for parameterised test arguments.
     */
    private static final class ArgumentsHolder {

        final AtomicBoolean from;

        final Converter converter;

        final int expectedValue;

        final String description;

        ArgumentsHolder(AtomicBoolean from, Converter converter, int expectedValue, String description) {
            this.from = from;
            this.converter = converter;
            this.expectedValue = expectedValue;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setUp() {
        // Use the Mockito‑created mock as the non‑null converter.
        converter = mockConverter;
    }

    /* ------------------------------------------------------------
     *  Parameterized tests for true/false values with null converter
     * ------------------------------------------------------------ */
    private static Stream<ArgumentsHolder> trueFalseWithNullConverterProvider() {
        return Stream.of(new ArgumentsHolder(new AtomicBoolean(true), null, 1, "When source is true and converter is null, result should be 1"), new ArgumentsHolder(new AtomicBoolean(false), null, 0, "When source is false and converter is null, result should be 0"));
    }

    /* ------------------------------------------------------------
     *  Parameterized tests for true/false values with non‑null converter
     * ------------------------------------------------------------ */
    private static Stream<ArgumentsHolder> trueFalseWithNonNullConverterProvider() {
        // Create a Mockito mock for the converter; its behaviour is not exercised.
        Converter dummy = mock(Converter.class);
        return Stream.of(new ArgumentsHolder(new AtomicBoolean(true), dummy, 1, "When source is true and a non‑null converter is supplied, result should be 1"), new ArgumentsHolder(new AtomicBoolean(false), dummy, 0, "When source is false and a non‑null converter is supplied, result should be 0"));
    }

    @Test
    void toAtomicInteger_whenAtomicBooleanTrue_returnsAtomicIntegerWithOne() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(1, result.get(), "AtomicInteger value should be 1 for true");
    }

    @Test
    void toAtomicInteger_whenAtomicBooleanFalse_returnsAtomicIntegerWithZero() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(0, result.get(), "AtomicInteger value should be 0 for false");
    }

    @Test
    void toAtomicInteger_whenNullSource_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toAtomicInteger(source, converter), "Passing null should result in NullPointerException due to cast");
    }

    @Test
    void toAtomicInteger_whenWrongType_throwsClassCastException() {
        // given: not an AtomicBoolean
        Object source = Boolean.TRUE;
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toAtomicInteger(source, null), "Passing a non‑AtomicBoolean should cause ClassCastException");
    }

    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("trueFalseWithNullConverterProvider")
    void toAtomicInteger_withNullConverter_returnsExpectedValue(ArgumentsHolder holder) {
        // when
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(holder.from, holder.converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(holder.expectedValue, result.get(), "AtomicInteger value does not match expected for source " + holder.from.get());
    }

    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("trueFalseWithNonNullConverterProvider")
    void toAtomicInteger_withNonNullConverter_returnsExpectedValue(ArgumentsHolder holder) {
        // when
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(holder.from, holder.converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(holder.expectedValue, result.get(), "AtomicInteger value does not match expected for source " + holder.from.get());
    }

    /* ------------------------------------------------------------
     *  Immutability test – source mutated after conversion
     * ------------------------------------------------------------ */
    @Test
    void toAtomicInteger_immutabilityAfterSourceChange_trueRemainsOne() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(source, null);
        // mutate source after conversion
        source.set(false);
        // then
        assertEquals(1, result.get(), "Result should retain the original true value (1) even after source is changed");
    }

    @Test
    void toAtomicInteger_immutabilityAfterSourceChange_falseRemainsZero() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        AtomicInteger result = AtomicBooleanConversions.toAtomicInteger(source, null);
        // mutate source after conversion
        source.set(true);
        // then
        assertEquals(0, result.get(), "Result should retain the original false value (0) even after source is changed");
    }
}