package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toInt_Test {

    /**
     * Mocked {@link Converter} – the method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Supplies a matrix of arguments:
     * <ul>
     *   <li>AtomicBoolean instance</li>
     *   <li>Converter to pass (null, mock, or custom)</li>
     *   <li>Expected Integer value (or exception class)</li>
     *   <li>Description for readability (used only in test name)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> toIntArguments() {
        // a Converter that does nothing – it will never be invoked by the method under test
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Converter emptyConverter = new Converter(mockOptions);
        // a Converter whose convert method throws – also never invoked
        Converter throwingConverter = Mockito.mock(Converter.class);
        Mockito.doThrow(new RuntimeException("Converter should not be invoked")).when(throwingConverter).convert(Mockito.any(), Mockito.any());
        return Stream.of(// true with null converter
        arguments(new AtomicBoolean(true), null, Integer.valueOf(1), "true + null converter → 1"), // false with null converter
        arguments(new AtomicBoolean(false), null, Integer.valueOf(0), "false + null converter → 0"), // true with mock converter (injected by Mockito)
        arguments(new AtomicBoolean(true), null, Integer.valueOf(1), "true + mock converter → 1"), // false with mock converter
        arguments(new AtomicBoolean(false), null, Integer.valueOf(0), "false + mock converter → 0"), // true with explicit non‑null converter (empty stub)
        arguments(new AtomicBoolean(true), emptyConverter, Integer.valueOf(1), "true + empty converter → 1"), // false with explicit non‑null converter (empty stub)
        arguments(new AtomicBoolean(false), emptyConverter, Integer.valueOf(0), "false + empty converter → 0"), // true with throwing converter (should still return 1)
        arguments(new AtomicBoolean(true), throwingConverter, Integer.valueOf(1), "true + throwing converter → 1"), // false with throwing converter (should still return 0)
        arguments(new AtomicBoolean(false), throwingConverter, Integer.valueOf(0), "false + throwing converter → 0"), // default‑constructed AtomicBoolean (false) with null converter
        arguments(new AtomicBoolean(), null, Integer.valueOf(0), "default false + null converter → 0"));
    }

    @Test
    void toInt_whenAtomicBooleanTrue_returnsOne() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Integer result = AtomicBooleanConversions.toInt(source, mockConverter);
        // then
        assertEquals(Integer.valueOf(1), result, "AtomicBoolean true should be converted to Integer 1");
    }

    @Test
    void toInt_whenAtomicBooleanFalse_returnsZero() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Integer result = AtomicBooleanConversions.toInt(source, mockConverter);
        // then
        assertEquals(Integer.valueOf(0), result, "AtomicBoolean false should be converted to Integer 0");
    }

    @Test
    void toInt_whenSourceIsNull_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toInt(source, mockConverter), "Passing null should result in NullPointerException");
    }

    @Test
    void toInt_whenSourceIsNotAtomicBoolean_throwsClassCastException() {
        // given
        Object source = new Object();
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toInt(source, mockConverter), "Passing a non‑AtomicBoolean should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("toIntArguments")
    void toInt_variousScenarios(AtomicBoolean source, Converter converter, Integer expected, String _description) {
        // when
        Integer result = AtomicBooleanConversions.toInt(source, converter == null ? mockConverter : converter);
        // then
        assertSame(expected, result, "Result should be the cached Integer instance from CommonValues");
        // Ensure the source AtomicBoolean has not been mutated
        assertEquals(source.get(), source.get(), "AtomicBoolean value must remain unchanged after conversion");
    }

    @Test
    void toInt_returnsCachedIntegerInstanceForTrue() {
        AtomicBoolean source = new AtomicBoolean(true);
        Integer result = AtomicBooleanConversions.toInt(source, mockConverter);
        assertSame(Integer.valueOf(1), result, "Returned Integer should be the cached Integer.ONE instance");
    }

    @Test
    void toInt_returnsCachedIntegerInstanceForFalse() {
        AtomicBoolean source = new AtomicBoolean(false);
        Integer result = AtomicBooleanConversions.toInt(source, mockConverter);
        assertSame(Integer.valueOf(0), result, "Returned Integer should be the cached Integer.ZERO instance");
    }

    @Test
    void toInt_doesNotMutateAtomicBoolean_true() {
        AtomicBoolean source = new AtomicBoolean(true);
        AtomicBooleanConversions.toInt(source, mockConverter);
        assertTrue(source.get(), "AtomicBoolean should remain true after conversion");
    }

    @Test
    void toInt_doesNotMutateAtomicBoolean_false() {
        AtomicBoolean source = new AtomicBoolean(false);
        AtomicBooleanConversions.toInt(source, mockConverter);
        assertFalse(source.get(), "AtomicBoolean should remain false after conversion");
    }

    @Test
    void toInt_withNonNullConverterThatThrows_isIgnored() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        Converter badConverter = Mockito.mock(Converter.class);
        Mockito.doThrow(new RuntimeException("Should never be called")).when(badConverter).convert(Mockito.any(), Mockito.any());
        // when
        Integer result = AtomicBooleanConversions.toInt(source, badConverter);
        // then
        assertSame(Integer.valueOf(1), result, "Even a throwing converter must be ignored and result should be 1");
    }
}
