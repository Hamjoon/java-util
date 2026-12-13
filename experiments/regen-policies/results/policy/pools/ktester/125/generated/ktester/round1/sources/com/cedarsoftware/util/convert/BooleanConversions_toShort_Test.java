package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toShort_Test {

    /**
     * Mocked Converter – not used by the method under test.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> booleanValuesProvider() {
        return Stream.of(// toShort_true
        Arguments.of(Boolean.TRUE, (short) 1), // toShort_false
        Arguments.of(Boolean.FALSE, (short) 0));
    }

    private static Stream<Arguments> converterIgnoredProvider() {
        // We use the same mock for the non‑null converter case; the behavior is irrelevant.
        Converter dummyConverter = org.mockito.Mockito.mock(Converter.class);
        return Stream.of(// null converter
        Arguments.of(Boolean.TRUE, null, (short) 1), // non‑null dummy
        Arguments.of(Boolean.TRUE, dummyConverter, (short) 1));
    }

    @Test
    @DisplayName("toShort returns 1 when source Boolean is true")
    void toShort_true_returnsOne() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        Short result = BooleanConversions.toShort(source, mockConverter);
        // then
        assertEquals(Short.valueOf((short) 1), result, "Conversion of Boolean.TRUE should yield Short value 1");
    }

    @Test
    @DisplayName("toShort returns 0 when source Boolean is false")
    void toShort_false_returnsZero() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        Short result = BooleanConversions.toShort(source, mockConverter);
        // then
        assertEquals(Short.valueOf((short) 0), result, "Conversion of Boolean.FALSE should yield Short value 0");
    }

    @Test
    @DisplayName("toShort throws NullPointerException when source is null")
    void toShort_null_throwsNPE() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toShort(source, mockConverter), "Passing null should result in NullPointerException due to Boolean unboxing");
    }

    @Test
    @DisplayName("toShort throws ClassCastException when source is not a Boolean")
    void toShort_nonBoolean_throwsClassCastException() {
        // given
        Object source = "not a boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toShort(source, mockConverter), "Passing a non‑Boolean object should result in ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Group: toShort_true / toShort_false
     *  -------------------------------------------------------------- */
    @ParameterizedTest(name = "toShort({0}) should return Short {1}")
    @MethodSource("booleanValuesProvider")
    @DisplayName("toShort returns appropriate Short for Boolean values")
    void toShort_booleanValues(Boolean source, short expected) {
        // when
        Short result = BooleanConversions.toShort(source, mockConverter);
        // then
        assertEquals(Short.valueOf(expected), result, () -> "Conversion of Boolean " + source + " should yield Short value " + expected);
    }

    /* --------------------------------------------------------------
     *  Group: toShort_nullFrom
     *  -------------------------------------------------------------- */
    @Test
    @DisplayName("toShort throws NullPointerException when source is null")
    void toShort_nullFrom_throwsNPE() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toShort(source, mockConverter), "Passing null should result in NullPointerException due to Boolean unboxing");
    }

    /* --------------------------------------------------------------
     *  Group: toShort_invalidType
     *  -------------------------------------------------------------- */
    @Test
    @DisplayName("toShort throws ClassCastException when source is not a Boolean")
    void toShort_invalidType_throwsClassCastException() {
        // given
        // a String, not a Boolean
        Object source = "true";
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toShort(source, mockConverter), "Passing a non‑Boolean object should result in ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Group: toShort_converterIgnored
     *  -------------------------------------------------------------- */
    @ParameterizedTest(name = "toShort({0}, converter={1}) returns {2}")
    @MethodSource("converterIgnoredProvider")
    @DisplayName("Converter argument is ignored")
    void toShort_converterIgnored(Boolean source, Converter converter, short expected) {
        // when
        Short result = BooleanConversions.toShort(source, converter);
        // then
        assertEquals(Short.valueOf(expected), result, "Result must depend only on the Boolean value, not on the Converter");
    }
}
