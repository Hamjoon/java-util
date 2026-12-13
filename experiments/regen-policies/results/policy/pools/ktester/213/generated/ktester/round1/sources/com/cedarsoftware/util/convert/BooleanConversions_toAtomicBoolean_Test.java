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
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toAtomicBoolean_Test {

    /**
     * The Converter is a dependency of the static method, even though the current implementation does not use it.
     *  Providing a mock makes the test robust against future changes where the converter might be consulted.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A plain, non‑null {@link Converter} instance that does nothing.
     */
//     private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    /**
     * A {@link Converter} mock that throws on any interaction – used to ensure the
     *  method under test never touches the converter.
     */
    private static final Converter THROWING_CONVERTER = Mockito.mock(Converter.class, invocation -> {
        throw new IllegalStateException("Converter should not be used");
    });

    /**
     * A trivial implementation of {@link Converter}. It does nothing because the
     *  method under test never calls any of its methods.
     */
//     private static class DummyConverter extends Converter {
        // No behaviour required.
    }

    /**
     * A converter whose any method would throw an exception if invoked.
     *  The test verifies that {@code toAtomicBoolean} does not touch the converter.
     */
//     private static class ThrowingConverter extends Converter {
        // No behaviour required; if any method were called it would inherit the default
        // implementation (or could be overridden to throw), but the test ensures it is never used.
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(// true / false with a null converter
        Arguments.of(Boolean.TRUE, null, true), Arguments.of(Boolean.FALSE, null, false), // true / false with a regular (non‑null) converter
        Arguments.of(Boolean.TRUE, DUMMY_CONVERTER, true), Arguments.of(Boolean.FALSE, DUMMY_CONVERTER, false), // true / false with a converter that would throw if used
        Arguments.of(Boolean.TRUE, THROWING_CONVERTER, true), Arguments.of(Boolean.FALSE, THROWING_CONVERTER, false));
    }

    @Test
    void toAtomicBoolean_withTrue_returnsAtomicBooleanTrue() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertTrue(result.get(), "AtomicBoolean should contain true");
    }

    @Test
    void toAtomicBoolean_withFalse_returnsAtomicBooleanFalse() {
        // GIVEN
        Boolean source = Boolean.FALSE;
        // WHEN
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertFalse(result.get(), "AtomicBoolean should contain false");
    }

    @Test
    void toAtomicBoolean_withNull_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toAtomicBoolean(source, mockConverter), "Passing null should result in NPE because of autounboxing");
    }

    /**
     * Parameterised test covering all scenarios where a valid {@link Boolean}
     * is supplied and the method should return an {@link AtomicBoolean}
     * containing the same primitive value.
     *
     * <p>The test data includes:
     * <ul>
     *   <li>Boolean true / false</li>
     *   <li>Both a {@code null} converter and a concrete converter instance</li>
     *   <li>A converter that would throw if used (to ensure it is ignored)</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("provideSuccessfulConversions")
    void toAtomicBoolean_successful(Object from, Converter converter, boolean expectedValue) {
        // WHEN
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(from, converter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(expectedValue, result.get(), () -> "AtomicBoolean should contain " + expectedValue);
    }

    @Test
    void toAtomicBoolean_withNullFrom_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toAtomicBoolean(source, mockConverter), "Passing null should result in NPE because of autounboxing");
    }

    @Test
    void toAtomicBoolean_withNonBooleanFrom_throwsClassCastException() {
        // GIVEN
        Object source = "not a boolean";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BooleanConversions.toAtomicBoolean(source, mockConverter), "Casting a non‑Boolean should throw ClassCastException");
    }
}