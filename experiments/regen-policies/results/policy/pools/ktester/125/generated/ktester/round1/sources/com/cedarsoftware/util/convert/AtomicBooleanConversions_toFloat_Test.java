package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toFloat_Test {

    /**
     * Converter instance – not used by the method but required by the signature.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class does not have a no‑arg constructor, but the conversion
        // logic does not depend on the Converter implementation.  Using a mock
        // avoids the need to construct a real instance with ConverterOptions.
        converter = Mockito.mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference
        converter = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> normalBehaviourWithNullConverter() {
        return Stream.of(arguments(new AtomicBoolean(true), CommonValues.FLOAT_ONE), arguments(new AtomicBoolean(false), CommonValues.FLOAT_ZERO));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> normalBehaviourWithNonNullConverter() {
        return Stream.of(arguments(new AtomicBoolean(true), CommonValues.FLOAT_ONE), arguments(new AtomicBoolean(false), CommonValues.FLOAT_ZERO));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> errorHandlingCases() {
        return Stream.of(// Null source – the cast succeeds but get() on null triggers NPE
        arguments(null, NullPointerException.class), // Wrong type – the cast itself throws ClassCastException
        arguments("some string", ClassCastException.class));
    }

    @Test
    void toFloat_returnsOneWhenAtomicBooleanIsTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Float result = AtomicBooleanConversions.toFloat(source, converter);
        // then
        assertEquals(CommonValues.FLOAT_ONE, result, "AtomicBoolean true should be converted to FLOAT_ONE");
    }

    @Test
    void toFloat_returnsZeroWhenAtomicBooleanIsFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Float result = AtomicBooleanConversions.toFloat(source, converter);
        // then
        assertEquals(CommonValues.FLOAT_ZERO, result, "AtomicBoolean false should be converted to FLOAT_ZERO");
    }

    @Test
    void toFloat_throwsNullPointerExceptionWhenSourceIsNull() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toFloat(source, converter), "Passing null should result in NullPointerException");
    }

    @Test
    void toFloat_throwsClassCastExceptionWhenSourceIsNotAtomicBoolean() {
        // given
        Object source = "not an AtomicBoolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toFloat(source, converter), "Passing a non‑AtomicBoolean should result in ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Normal behaviour – converter argument is null
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("normalBehaviourWithNullConverter")
    void toFloat_normalBehaviour_nullConverter(AtomicBoolean from, Float expected) {
        // when
        Float result = AtomicBooleanConversions.toFloat(from, null);
        // then
        assertEquals(expected, result, () -> "AtomicBoolean " + from.get() + " should be converted to " + expected);
    }

    /* --------------------------------------------------------------
     *  Normal behaviour – a non‑null Converter instance is supplied
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} with non‑null converter → expected={1}")
    @MethodSource("normalBehaviourWithNonNullConverter")
    void toFloat_normalBehaviour_nonNullConverter(AtomicBoolean from, Float expected) {
        // when
        Float result = AtomicBooleanConversions.toFloat(from, converter);
        // then
        assertEquals(expected, result, () -> "AtomicBoolean " + from.get() + " should be converted to " + expected + " even when a Converter is provided");
    }

    /* --------------------------------------------------------------
     *  Error handling – null source or wrong type
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} → expect {1}")
    @MethodSource("errorHandlingCases")
    void toFloat_errorHandling(Object from, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> AtomicBooleanConversions.toFloat(from, null), () -> "Calling toFloat with from=" + from + " should throw " + expectedException.getSimpleName());
    }
}
