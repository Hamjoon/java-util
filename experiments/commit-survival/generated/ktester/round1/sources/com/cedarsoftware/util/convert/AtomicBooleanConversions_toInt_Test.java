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
// <-- added import for creating mock instances
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toInt_Test {

    @Mock
    private Converter // not used by the method, but required by the signature
    mockConverter;

    /* --------------------------------------------------------------------- *
     *  Helper dummy converter – used only to provide a non‑null instance.
     *  The real Converter interface is not required for the test because
     *  the implementation under test ignores the argument.
     * --------------------------------------------------------------------- */
//     private static class DummyConverter implements Converter {
        // No behaviour needed; the class exists solely to satisfy the type system.
    }

    private static Stream<Arguments> provideNormalCases() {
        // true / false with null converter
        return Stream.of(Arguments.of(new AtomicBoolean(true), null, Integer.valueOf(1)), Arguments.of(new AtomicBoolean(false), null, Integer.valueOf(0)), // true / false with a non‑null (mock) converter
        Arguments.of(new AtomicBoolean(true), Mockito.mock(Converter.class), Integer.valueOf(1)), Arguments.of(new AtomicBoolean(false), Mockito.mock(Converter.class), Integer.valueOf(0)));
    }

    private static Stream<Arguments> provideExceptionalCases() {
        return Stream.of(// null source – NPE because the method dereferences the casted value
        Arguments.of(null, null, NullPointerException.class), // wrong type – ClassCastException during the cast
        Arguments.of(Boolean.TRUE, null, ClassCastException.class));
    }

    @Test
    void toInt_returnsOneWhenAtomicBooleanIsTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Integer result = AtomicBooleanConversions.toInt(source, mockConverter);
        // then
        assertEquals(Integer.valueOf(1), result, "AtomicBoolean true should be converted to Integer 1");
    }

    @Test
    void toInt_returnsZeroWhenAtomicBooleanIsFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Integer result = AtomicBooleanConversions.toInt(source, mockConverter);
        // then
        assertEquals(Integer.valueOf(0), result, "AtomicBoolean false should be converted to Integer 0");
    }

    @Test
    void toInt_throwsClassCastExceptionWhenSourceIsNotAtomicBoolean() {
        // given
        Object notAtomicBoolean = "not an atomic boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toInt(notAtomicBoolean, mockConverter), "Passing a non‑AtomicBoolean should result in ClassCastException");
    }

    /**
     * Verifies that {@code toInt} returns {@code 1} for {@code true}
     * and {@code 0} for {@code false}, regardless of whether the
     * {@code Converter} argument is {@code null} or a non‑null instance.
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}, expected={2}")
    @MethodSource("provideNormalCases")
    void toInt_normalCases(Object from, Converter converter, Integer expected) {
        // when
        Integer result = AtomicBooleanConversions.toInt(from, converter);
        // then
        assertEquals(expected, result, () -> String.format("AtomicBoolean %s should be converted to %d", ((AtomicBoolean) from).get(), expected));
    }

    /**
     * Verifies that the method throws the expected exception when the
     * source object is {@code null} or when it is not an {@code AtomicBoolean}.
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}, throws={2}")
    @MethodSource("provideExceptionalCases")
    void toInt_exceptionalCases(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> AtomicBooleanConversions.toInt(from, converter), () -> String.format("Expected %s when converting %s", expectedException.getSimpleName(), from == null ? "null" : from.getClass().getSimpleName()));
    }
}