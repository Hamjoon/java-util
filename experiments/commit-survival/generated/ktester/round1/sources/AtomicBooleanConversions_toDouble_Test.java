package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toDouble_Test {

    @Mock
    private Converter // Converter is not used by the method but required for signature
    mockConverter;

    private static Stream<Arguments> validAtomicBooleanProvider() {
        return Stream.of(Arguments.of("AtomicBoolean true → Double 1.0 (null Converter)", new AtomicBoolean(true), Double.valueOf(1.0), null), Arguments.of("AtomicBoolean false → Double 0.0 (null Converter)", new AtomicBoolean(false), Double.valueOf(0.0), null), Arguments.of("AtomicBoolean true → Double 1.0 (non‑null Converter ignored)", new AtomicBoolean(true), Double.valueOf(1.0), // the method ignores the converter, so null is fine
        null));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Null reference – NPE occurs when trying to call get() on a null cast result
        Arguments.of("null input should cause NullPointerException", null, NullPointerException.class), // Wrong reference types – cast fails, resulting in ClassCastException
        Arguments.of("Boolean (non‑Atomic) should cause ClassCastException", Boolean.TRUE, ClassCastException.class), Arguments.of("String input should cause ClassCastException", "some string", ClassCastException.class), Arguments.of("Integer input should cause ClassCastException", Integer.valueOf(42), ClassCastException.class), Arguments.of("Double input should cause ClassCastException", Double.valueOf(3.14), ClassCastException.class), Arguments.of("Plain Object input should cause ClassCastException", new Object(), ClassCastException.class));
    }

    @Test
    void toDouble_returnsOneWhenAtomicBooleanIsTrue() {
        // given
        AtomicBoolean atomicTrue = new AtomicBoolean(true);
        // when
        Double result = AtomicBooleanConversions.toDouble(atomicTrue, mockConverter);
        // then
        assertEquals(Double.valueOf(1.0), result, "Conversion of AtomicBoolean true should yield Double 1.0");
    }

    @Test
    void toDouble_returnsZeroWhenAtomicBooleanIsFalse() {
        // given
        AtomicBoolean atomicFalse = new AtomicBoolean(false);
        // when
        Double result = AtomicBooleanConversions.toDouble(atomicFalse, mockConverter);
        // then
        assertEquals(Double.valueOf(0.0), result, "Conversion of AtomicBoolean false should yield Double 0.0");
    }

    @Test
    void toDouble_throwsClassCastExceptionWhenInputIsNotAtomicBoolean() {
        // given
        Object notAtomic = "not an atomic boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toDouble(notAtomic, mockConverter), "Passing a non‑AtomicBoolean should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validAtomicBooleanProvider")
    void toDouble_validAtomicBooleanValues(String description, AtomicBoolean input, Double expected, Converter converter) {
        // when
        Double result = AtomicBooleanConversions.toDouble(input, converter);
        // then
        assertEquals(expected, result, description);
    }

    @Test
    void toDouble_reflectsCurrentAtomicBooleanState_afterMutation() {
        // given – start false, then change to true before conversion
        AtomicBoolean mutable = new AtomicBoolean(false);
        // mutate
        mutable.set(true);
        // when
        Double result = AtomicBooleanConversions.toDouble(mutable, mockConverter);
        // then
        assertEquals(Double.valueOf(1.0), result, "Method must read the value at invocation time; after mutation to true it should return 1.0");
    }

    @Test
    void toDouble_reflectsCurrentAtomicBooleanState_afterMutationToFalse() {
        // given – start true, then change to false before conversion
        AtomicBoolean mutable = new AtomicBoolean(true);
        // mutate
        mutable.set(false);
        // when
        Double result = AtomicBooleanConversions.toDouble(mutable, mockConverter);
        // then
        assertEquals(Double.valueOf(0.0), result, "Method must read the value at invocation time; after mutation to false it should return 0.0");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidInputProvider")
    void toDouble_invalidInputs_throwsExpectedException(String description, Object input, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> AtomicBooleanConversions.toDouble(input, null), description);
    }
}
