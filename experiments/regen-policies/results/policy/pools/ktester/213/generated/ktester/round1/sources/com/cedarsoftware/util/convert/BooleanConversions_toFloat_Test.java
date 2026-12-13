package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toFloat_Test {

    /**
     * A mock {@link Converter} – not used by the method under test but required by the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple placeholder class used only to give the {@code Converter} parameter a
     * non‑null value in the valid test cases. The real {@link Converter} is mocked
     * by Mockito, but the method under test never interacts with it, so any
     * implementation is acceptable.
     */
//     private static final class MockConverterPlaceholder extends Converter {
        // No behaviour required – this class exists solely to satisfy the method signature.
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> validCases() {
        return Stream.of(// true with null converter
        arguments(Boolean.TRUE, null, 1.0f), // false with null converter
        arguments(Boolean.FALSE, null, 0.0f), // true with a non‑null (mock) converter
        arguments(Boolean.TRUE, mock(Converter.class), 1.0f), // false with a non‑null (mock) converter
        arguments(Boolean.FALSE, mock(Converter.class), 0.0f));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> invalidCases() {
        return Stream.of(// null source – causes NullPointerException due to autounboxing of null Boolean
        arguments(null, null, NullPointerException.class), // non‑Boolean String – ClassCastException on cast
        arguments("notABoolean", null, ClassCastException.class), // non‑Boolean Integer – ClassCastException on cast
        arguments(42, null, ClassCastException.class));
    }

    @Test
    void toFloat_whenTrue_returnsOne() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN
        Float result = BooleanConversions.toFloat(source, mockConverter);
        // THEN
        assertEquals(1.0f, result, "Boolean true should be converted to Float 1.0");
    }

    @Test
    void toFloat_whenFalse_returnsZero() {
        // GIVEN
        Boolean source = Boolean.FALSE;
        // WHEN
        Float result = BooleanConversions.toFloat(source, mockConverter);
        // THEN
        assertEquals(0.0f, result, "Boolean false should be converted to Float 0.0");
    }

    @Test
    void toFloat_whenNull_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toFloat(source, mockConverter), "Passing null should result in NullPointerException due to unboxing");
    }

    @Test
    void toFloat_whenNotBoolean_throwsClassCastException() {
        // GIVEN
        Object source = "not a boolean";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BooleanConversions.toFloat(source, mockConverter), "Passing a non‑Boolean object should cause ClassCastException");
    }

    /**
     * Parameterized test covering all valid conversion scenarios described in the
     * {@code toFloat_valid} group of the JSON test definition.
     *
     * The {@code converter} argument may be {@code null} or a mock – the method
     * ignores it entirely.
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1} → expected={2}")
    @MethodSource("validCases")
    void toFloat_validScenarios(Object from, Converter converter, float expected) {
        // WHEN
        Float result = BooleanConversions.toFloat(from, converter);
        // THEN
        assertEquals(expected, result, () -> "Conversion of " + from + " should yield " + expected);
    }

    /**
     * Parameterized test covering all invalid conversion scenarios described in the
     * {@code toFloat_invalid} group of the JSON test definition.
     *
     * Each case supplies the expected exception type.
     */
    @ParameterizedTest(name = "[{index}] from={0} → throws {2}")
    @MethodSource("invalidCases")
    void toFloat_invalidScenarios(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> BooleanConversions.toFloat(from, converter), () -> "Calling toFloat with from=" + from + " should throw " + expectedException.getSimpleName());
    }
}