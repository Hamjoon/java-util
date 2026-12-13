package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toBigDecimal_Test {

    /**
     * A Converter instance required by the method signature – it is not used internally.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in larger test suites.
        converter = null;
    }

    private static Stream<Arguments> normalFlowProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, BigDecimal.ONE), Arguments.of(Boolean.FALSE, BigDecimal.ZERO));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(// Integer
        Arguments.of(1), // String that looks like a boolean
        Arguments.of("true"), // Generic Object
        Arguments.of(new Object()));
    }

    @Test
    void toBigDecimal_true_returnsOne() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN
        BigDecimal result = BooleanConversions.toBigDecimal(source, converter);
        // THEN
        assertEquals(BigDecimal.ONE, result, "Converting Boolean.TRUE should yield BigDecimal.ONE");
    }

    @Test
    void toBigDecimal_false_returnsZero() {
        // GIVEN
        Boolean source = Boolean.FALSE;
        // WHEN
        BigDecimal result = BooleanConversions.toBigDecimal(source, converter);
        // THEN
        assertEquals(BigDecimal.ZERO, result, "Converting Boolean.FALSE should yield BigDecimal.ZERO");
    }

    @Test
    void toBigDecimal_null_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toBigDecimal(source, converter), "Passing null should result in NullPointerException because of the cast to Boolean");
    }

    @Test
    void toBigDecimal_nonBoolean_throwsClassCastException() {
        // GIVEN
        Object source = "not a boolean";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BooleanConversions.toBigDecimal(source, converter), "Passing a non‑Boolean object should cause a ClassCastException");
    }

    @ParameterizedTest(name = "toBigDecimal({0}) => {1}")
    @MethodSource("normalFlowProvider")
    void toBigDecimal_normalFlow(Object from, BigDecimal expected) {
        // WHEN
        BigDecimal result = BooleanConversions.toBigDecimal(from, converter);
        // THEN
        assertEquals(expected, result, () -> "Converting " + from + " should yield " + expected);
    }

    @ParameterizedTest(name = "toBigDecimal({0}) throws ClassCastException")
    @MethodSource("invalidTypeProvider")
    void toBigDecimal_invalidType_throwsClassCastException(Object from) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BooleanConversions.toBigDecimal(from, converter), () -> "Passing a non‑Boolean object (" + from.getClass().getSimpleName() + ") should cause a ClassCastException");
    }
}
