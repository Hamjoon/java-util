package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toInt_Test {

    /**
     * A real {@link Converter} instance – the conversion logic does not depend on it.
     */
    private Converter converter;

    /**
     * A real {@link Converter} instance – the conversion logic does not depend on it.
     */
    private Converter realConverter;

    /**
     * A Mockito mock of {@link Converter} used for the “non‑null converter” test case.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple holder class to transport test arguments without exposing private fields.
     */
    private static final class ArgumentsHolder {

        final Object from;

        final Converter converter;

        // used for successful conversions
        final int expectedInt;

        // used for exceptional cases
        final Class<? extends Throwable> expectedException;

        // Constructor for successful conversion cases
        ArgumentsHolder(Object from, Converter converter, int expectedInt) {
            this.from = from;
            this.converter = converter;
            this.expectedInt = expectedInt;
            this.expectedException = null;
        }

        // Constructor for exception cases
        ArgumentsHolder(Object from, Converter converter, Class<? extends Throwable> expectedException) {
            this.from = from;
            this.converter = converter;
            this.expectedInt = -1;
            this.expectedException = expectedException;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The conversion logic does not depend on the Converter implementation,
        // so a simple Mockito mock is sufficient.
        realConverter = Mockito.mock(Converter.class);
    }

    /**
     * Parameter source for true‑boolean cases (converter may be null or real).
     */
    private static Stream<ArgumentsHolder> trueBooleanProvider() {
        return Stream.of(// from = Boolean.TRUE, converter = null
        new ArgumentsHolder(Boolean.TRUE, null, 1), // from = Boolean.TRUE, converter = a mock instance
        new ArgumentsHolder(Boolean.TRUE, Mockito.mock(Converter.class), 1), // from = Boolean.TRUE, converter = the @Mock field (will be injected by JUnit)
        // This entry will be replaced at runtime by the test method; we keep it for completeness.
        new ArgumentsHolder(Boolean.TRUE, null, 1));
    }

    /**
     * Parameter source for false‑boolean cases (converter may be null or real).
     */
    private static Stream<ArgumentsHolder> falseBooleanProvider() {
        return Stream.of(new ArgumentsHolder(Boolean.FALSE, null, 0), new ArgumentsHolder(Boolean.FALSE, Mockito.mock(Converter.class), 0));
    }

    /**
     * Parameter source for exceptional cases.
     */
    private static Stream<ArgumentsHolder> exceptionProvider() {
        return Stream.of(// null input should throw NPE regardless of converter value (null here)
        new ArgumentsHolder(null, null, NullPointerException.class), // non‑boolean input should throw ClassCastException
        new ArgumentsHolder(Integer.valueOf(5), null, ClassCastException.class));
    }

    @Test
    void toInt_givenTrueBoolean_returnsOne() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN
        Integer result = BooleanConversions.toInt(source, realConverter);
        // THEN
        assertEquals(Integer.valueOf(1), result, "Boolean.TRUE should be converted to Integer 1");
    }

    @Test
    void toInt_givenFalseBoolean_returnsZero() {
        // GIVEN
        Boolean source = Boolean.FALSE;
        // WHEN
        Integer result = BooleanConversions.toInt(source, realConverter);
        // THEN
        assertEquals(Integer.valueOf(0), result, "Boolean.FALSE should be converted to Integer 0");
    }

    @Test
    void toInt_givenNull_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toInt(source, realConverter), "Passing null should result in a NullPointerException because of the cast to Boolean");
    }

    @Test
    void toInt_givenNonBoolean_throwsClassCastException() {
        // GIVEN
        Object source = "not a boolean";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BooleanConversions.toInt(source, realConverter), "Passing a non‑Boolean object should result in a ClassCastException");
    }

    @Test
    void toInt_givenTrueBoolean_andMockConverter_returnsOne() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN
        Integer result = BooleanConversions.toInt(source, mockConverter);
        // THEN
        assertEquals(Integer.valueOf(1), result, "Even when a mock Converter is supplied, the method must still return 1 for Boolean.TRUE");
    }

    @ParameterizedTest(name = "[{index}] Boolean.TRUE with converter={1}")
    @MethodSource("trueBooleanProvider")
    void toInt_trueBoolean_variations(ArgumentsHolder holder) {
        // WHEN
        Integer result = BooleanConversions.toInt(holder.from, holder.converter);
        // THEN
        assertEquals(Integer.valueOf(holder.expectedInt), result);
    }

    @ParameterizedTest(name = "[{index}] Boolean.FALSE with converter={1}")
    @MethodSource("falseBooleanProvider")
    void toInt_falseBoolean_variations(ArgumentsHolder holder) {
        // WHEN
        Integer result = BooleanConversions.toInt(holder.from, holder.converter);
        // THEN
        assertEquals(Integer.valueOf(holder.expectedInt), result);
    }

    @ParameterizedTest(name = "[{index}] Exception case: from={0}")
    @MethodSource("exceptionProvider")
    void toInt_exception_cases(ArgumentsHolder holder) {
        // WHEN / THEN
        assertThrows(holder.expectedException, () -> BooleanConversions.toInt(holder.from, holder.converter));
    }
}
