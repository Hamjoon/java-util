package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toDouble_Test {

    /**
     * Supplies the arguments for {@link #toDouble_happyPath}.
     * Two {@code AtomicBoolean} values × two converter variations = four cases.
     */
    private static Stream<Arguments> provideAtomicBooleanAndConverter() {
        return Stream.of(// true with null converter
        Arguments.of(new AtomicBoolean(true), null, CommonValues.DOUBLE_ONE), // false with null converter
        Arguments.of(new AtomicBoolean(false), null, CommonValues.DOUBLE_ZERO), // true with a mock (non‑null) converter
        Arguments.of(new AtomicBoolean(true), Mockito.mock(Converter.class), CommonValues.DOUBLE_ONE), // false with a mock (non‑null) converter
        Arguments.of(new AtomicBoolean(false), Mockito.mock(Converter.class), CommonValues.DOUBLE_ZERO));
    }

    @Test
    void toDouble_returnsOneWhenAtomicBooleanTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // not used by the method
        Converter dummyConverter = null;
        // when
        Double result = AtomicBooleanConversions.toDouble(source, dummyConverter);
        // then
        assertEquals(CommonValues.DOUBLE_ONE, result, "Conversion of AtomicBoolean true should yield Double 1.0");
    }

    @Test
    void toDouble_returnsZeroWhenAtomicBooleanFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // not used by the method
        Converter dummyConverter = null;
        // when
        Double result = AtomicBooleanConversions.toDouble(source, dummyConverter);
        // then
        assertEquals(CommonValues.DOUBLE_ZERO, result, "Conversion of AtomicBoolean false should yield Double 0.0");
    }

    @Test
    void toDouble_throwsClassCastExceptionWhenSourceIsNotAtomicBoolean() {
        // given
        String notAtomic = "not an atomic boolean";
        Converter dummyConverter = null;
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toDouble(notAtomic, dummyConverter), "A non‑AtomicBoolean source should cause ClassCastException");
    }

    @Test
    void toDouble_throwsNullPointerExceptionWhenSourceIsNull() {
        // given
        Object nullSource = null;
        Converter dummyConverter = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toDouble(nullSource, dummyConverter), "A null source should cause NullPointerException when accessed");
    }

    /**
     * Parameterized “happy‑path” test covering:
     * <ul>
     *   <li>AtomicBoolean true → Double 1.0</li>
     *   <li>AtomicBoolean false → Double 0.0</li>
     * </ul>
     * Each boolean value is exercised with both a {@code null} converter and a
     * non‑null mock {@code Converter}.  The converter is ignored by the implementation,
     * so the expected result depends only on the boolean state.
     */
    @ParameterizedTest(name = "{index} => value={0}, converterIsNull={1}, expected={2}")
    @MethodSource("provideAtomicBooleanAndConverter")
    void toDouble_happyPath(AtomicBoolean source, Converter converter, Double expected) {
        // when
        Double result = AtomicBooleanConversions.toDouble(source, converter);
        // then
        assertEquals(expected, result, () -> "AtomicBoolean " + source.get() + " should convert to " + expected);
    }
}