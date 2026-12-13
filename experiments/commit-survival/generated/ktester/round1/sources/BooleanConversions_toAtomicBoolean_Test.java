package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toAtomicBoolean_Test {

    @Mock
    private Converter // not used by the method under test
    mockConverter;

    /**
     * Provides a stream of arguments representing each test scenario.
     *
     * @return arguments: (from, converter, expectedBooleanValue, expectedException, description)
     */
    private static Stream<Arguments> provideToAtomicBooleanScenarios() {
        return Stream.of(// Standard true with null converter
        arguments(Boolean.TRUE, null, true, null, "Standard case: source Boolean true, converter null"), // Standard false with null converter
        arguments(Boolean.FALSE, null, false, null, "Standard case: source Boolean false, converter null"), // Null source → NPE
        arguments(null, null, null, NullPointerException.class, "Edge case: source null should trigger NullPointerException"), // Invalid type → ClassCastException
        arguments("notABoolean", null, null, ClassCastException.class, "Error case: source is a String, not a Boolean"), // True with a non‑null (mock) converter
        arguments(Boolean.TRUE, mockConverterInstance(), true, null, "Standard case with non‑null Converter: source true"), // False with a non‑null (mock) converter
        arguments(Boolean.FALSE, mockConverterInstance(), false, null, "Standard case with non‑null Converter: source false"));
    }

    /**
     * Helper that returns a dummy {@link Converter} instance.
     * Since the method under test ignores the converter, a simple mock is sufficient.
     */
    private static Converter mockConverterInstance() {
        // The test class already has a @Mock field, but static context cannot use it.
        // Create a fresh mock via Mockito.
        return org.mockito.Mockito.mock(Converter.class);
    }

    @Test
    @DisplayName("toAtomicBoolean returns true when source Boolean is true")
    void toAtomicBoolean_TrueValue() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting AtomicBoolean should not be null");
        assertTrue(result.get(), "AtomicBoolean should contain true");
    }

    @Test
    @DisplayName("toAtomicBoolean returns false when source Boolean is false")
    void toAtomicBoolean_FalseValue() {
        // GIVEN
        Boolean source = Boolean.FALSE;
        // WHEN
        AtomicBoolean result = BooleanConversions.toAtomicBoolean(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting AtomicBoolean should not be null");
        assertFalse(result.get(), "AtomicBoolean should contain false");
    }

    @Test
    @DisplayName("toAtomicBoolean throws NullPointerException when source is null")
    void toAtomicBoolean_NullValue() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toAtomicBoolean(source, mockConverter), "Casting null to Boolean should cause NPE during autounboxing");
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("provideToAtomicBooleanScenarios")
    @DisplayName("toAtomicBoolean parameterized scenarios")
    void toAtomicBoolean_Parameterized(Object from, Converter converter, Boolean expectedValue, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            // Expect an exception (NPE or CCE)
            assertThrows(expectedException, () -> BooleanConversions.toAtomicBoolean(from, converter), description);
        } else {
            // Expect a successful conversion
            AtomicBoolean result = BooleanConversions.toAtomicBoolean(from, converter);
            assertNotNull(result, description + " – result must not be null");
            assertEquals(expectedValue, result.get(), description + " – AtomicBoolean should contain the expected value");
        }
    }
}
