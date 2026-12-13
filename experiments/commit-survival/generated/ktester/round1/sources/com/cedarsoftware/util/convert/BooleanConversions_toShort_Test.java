package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toShort_Test {

    /**
     * Mocked Converter – not used by the method under test but required as a parameter.
     */
    @Mock
    private Converter converter;

    /**
     * Mocked Converter – not used by the method under test but required as a parameter.
     */
    @Mock
    private Converter mockConverter;

    /* -----------------------------------------------------------
     *  Helper holder for parameterised tests
     * ----------------------------------------------------------- */
    private static class ArgumentsHolder {

        final Boolean from;

        final Converter converter;

        final Short expected;

        ArgumentsHolder(Boolean from, Converter converter, Short expected) {
            this.from = from;
            this.converter = converter;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return "ArgumentsHolder[from=" + from + ", converter=" + (converter == null ? "null" : converter.getClass().getSimpleName()) + ", expected=" + expected + "]";
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock to avoid cross‑test interference (good practice, though not strictly required here).
        // MockitoExtension handles mock reset automatically, but we clear the reference for clarity.
        converter = null;
    }

    /**
     * Parameter source for boolean inputs combined with three converter variants:
     * <ul>
     *   <li>{@code null} – the method should still work.</li>
     *   <li>a regular Mockito mock (dummy) – ignored.</li>
     *   <li>a mock that throws on any method call – still ignored.</li>
     * </ul>
     */
    private static Stream<ArgumentsHolder> booleanAndConverterProvider() {
        // dummy mock (created locally; the @Mock fields are injected by Mockito for the test instance)
        Converter dummy = Mockito.mock(Converter.class);
        // throwing mock – any interaction throws RuntimeException
        Converter throwing = Mockito.mock(Converter.class);
        Mockito.doThrow(new RuntimeException("Should not be called")).when(throwing).toString();
        return Stream.of(new ArgumentsHolder(Boolean.TRUE, null, CommonValues.SHORT_ONE), new ArgumentsHolder(Boolean.TRUE, dummy, CommonValues.SHORT_ONE), new ArgumentsHolder(Boolean.TRUE, throwing, CommonValues.SHORT_ONE), new ArgumentsHolder(Boolean.FALSE, null, CommonValues.SHORT_ZERO), new ArgumentsHolder(Boolean.FALSE, dummy, CommonValues.SHORT_ZERO), new ArgumentsHolder(Boolean.FALSE, throwing, CommonValues.SHORT_ZERO));
    }

    @Test
    void toShort_whenTrue_returnsShortOne() {
        // given
        Boolean input = Boolean.TRUE;
        // when
        Short result = BooleanConversions.toShort(input, converter);
        // then
        assertEquals(CommonValues.SHORT_ONE, result, "Boolean true should be converted to SHORT_ONE");
    }

    @Test
    void toShort_whenFalse_returnsShortZero() {
        // given
        Boolean input = Boolean.FALSE;
        // when
        Short result = BooleanConversions.toShort(input, converter);
        // then
        assertEquals(CommonValues.SHORT_ZERO, result, "Boolean false should be converted to SHORT_ZERO");
    }

    @Test
    void toShort_whenNull_throwsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toShort(input, mockConverter), "Passing null should result in NullPointerException because of the cast to Boolean");
    }

    @ParameterizedTest(name = "toShort({0}, converter={1}) → {2}")
    @MethodSource("booleanAndConverterProvider")
    void toShort_booleanValues_returnExpectedShort(ArgumentsHolder holder) {
        // when
        Short result = BooleanConversions.toShort(holder.from, holder.converter);
        // then
        assertEquals(holder.expected, result, () -> "Boolean " + holder.from + " should map to " + holder.expected);
    }

    @Test
    void toShort_whenStringNotBoolean_throwsClassCastException() {
        // given
        Object input = "not a boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toShort(input, mockConverter), "A non‑boolean String should cause ClassCastException");
    }

    @Test
    void toShort_whenIntegerNotBoolean_throwsClassCastException() {
        // given
        Object input = Integer.valueOf(123);
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toShort(input, mockConverter), "A non‑boolean Integer should cause ClassCastException");
    }
}
