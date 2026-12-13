package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toAtomicInteger_Test {

    /**
     * Shared Converter instance – the method under test does not use it, but we provide a real one
     *  to keep the signature realistic.
     */
    private static Converter converter;

    /**
     * Shared real Converter instance – the method under test does not use it,
     *  but we provide a realistic object for the signature.
     */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter requires a ConverterOptions instance; use an anonymous concrete subclass.
        realConverter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    /**
     * Supplies the combinations required for the parameterized test above.
     */
    private static Stream<Arguments> booleanConversionProvider() {
        // A mock Converter – the method must ignore it.
        Converter mockConverter = mock(Converter.class);
        return Stream.of(// real converter cases
        Arguments.of(Boolean.TRUE, realConverter, 1), Arguments.of(Boolean.FALSE, realConverter, 0), // mock converter cases
        Arguments.of(Boolean.TRUE, mockConverter, 1), Arguments.of(Boolean.FALSE, mockConverter, 0));
    }

    @Test
    void toAtomicInteger_trueReturnsOne() {
        // given
        Boolean from = Boolean.TRUE;
        // when
        AtomicInteger result = BooleanConversions.toAtomicInteger(from, converter);
        // then
        assertNotNull(result);
        assertEquals(1, result.get());
    }

    @Test
    void toAtomicInteger_falseReturnsZero() {
        // given
        Boolean from = Boolean.FALSE;
        // when
        AtomicInteger result = BooleanConversions.toAtomicInteger(from, converter);
        // then
        assertNotNull(result);
        assertEquals(0, result.get());
    }

    @Test
    void toAtomicInteger_nullThrowsNullPointerException() {
        // given
        Object from = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toAtomicInteger(from, converter));
    }

    @Test
    void toAtomicInteger_nonBooleanThrowsClassCastException() {
        // given
        Object from = "not a boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toAtomicInteger(from, converter));
    }

    /**
     * Test that Boolean {@code true} and {@code false} are converted to the
     * expected {@link AtomicInteger} values, regardless of whether the
     * supplied {@link Converter} is a real instance or a mock.
     *
     * @param from          the Boolean input value
     * @param converter     the Converter instance to pass (real or mock)
     * @param expectedValue the expected integer value inside the AtomicInteger
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("booleanConversionProvider")
    void toAtomicInteger_booleanConversion(Boolean from, Converter converter, int expectedValue) {
        // when
        AtomicInteger result = BooleanConversions.toAtomicInteger(from, converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(expectedValue, result.get(), () -> "AtomicInteger value should be " + expectedValue + " for input " + from);
        // The method must not interact with the converter argument.
        // Verify only when the supplied converter is a Mockito mock.
        if (converter != null && mockingDetails(converter).isMock()) {
            verifyNoInteractions(converter);
        }
    }

    @Test
    void toAtomicInteger_nullInput_throwsNullPointerException() {
        // given
        Object from = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toAtomicInteger(from, realConverter), "Casting null to Boolean should throw NullPointerException");
    }

    @Test
    void toAtomicInteger_invalidType_throwsClassCastException() {
        // given
        Object from = "not a boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toAtomicInteger(from, realConverter), "Casting a non‑Boolean object should throw ClassCastException");
    }
}
