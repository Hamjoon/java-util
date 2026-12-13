package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toShort_Test {

    /**
     * Converter instance – not used by the method but required by the signature.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The converter argument is ignored by BooleanConversions.toShort, so a mock or null is sufficient.
        converter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Supplies combinations of Boolean values and different {@link Converter}
     * instances (null, real, mock) for the parameterized test above.
     */
    private static Stream<Arguments> provideBooleanAndConverter() {
        Converter mockConverter = Mockito.mock(Converter.class);
        return Stream.of(// Boolean.TRUE with various converters
        Arguments.of(Boolean.TRUE, CommonValues.SHORT_ONE, null), Arguments.of(Boolean.TRUE, CommonValues.SHORT_ONE, mockConverter), // Boolean.FALSE with various converters
        Arguments.of(Boolean.FALSE, CommonValues.SHORT_ZERO, null), Arguments.of(Boolean.FALSE, CommonValues.SHORT_ZERO, mockConverter));
    }

    @Test
    void toShort_True_ReturnsShortOne() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        Short result = BooleanConversions.toShort(source, converter);
        // then
        assertEquals(CommonValues.SHORT_ONE, result, "Converting Boolean.TRUE should yield CommonValues.SHORT_ONE");
    }

    @Test
    void toShort_False_ReturnsShortZero() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        Short result = BooleanConversions.toShort(source, converter);
        // then
        assertEquals(CommonValues.SHORT_ZERO, result, "Converting Boolean.FALSE should yield CommonValues.SHORT_ZERO");
    }

    @Test
    void toShort_Null_ThrowsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toShort(source, converter), "Passing null should throw NullPointerException");
    }

    @Test
    void toShort_NonBoolean_ThrowsClassCastException() {
        // given
        Object source = "true";
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toShort(source, converter), "Passing a non‑Boolean should throw ClassCastException");
    }

    /**
     * Parameterized test that verifies the {@code Converter} argument is ignored.
     * The expected Short value is derived from the Boolean input; the converter
     * can be {@code null}, a real instance, or a Mockito mock.
     */
    @ParameterizedTest(name = "from={0}, converter={2} => expected={1}")
    @MethodSource("provideBooleanAndConverter")
    void toShort_WithVariousConverters(Object from, Short expected, Converter conv) {
        // when
        Short result = BooleanConversions.toShort(from, conv);
        // then
        assertEquals(expected, result, () -> "Boolean " + from + " should be converted to Short " + expected);
    }
}
