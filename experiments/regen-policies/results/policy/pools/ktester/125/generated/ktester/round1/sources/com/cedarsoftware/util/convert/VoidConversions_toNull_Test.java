package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class VoidConversions_toNull_Test {

    /**
     * Shared Converter instance used by the tests.
     */
    private static Converter sharedConverter;

    /**
     * Simple POJO used only for test readability.
     */
    private static final class DummyObject {

        private final String name;

        DummyObject(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "DummyObject{name='" + name + "'}";
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The method under test does not use the Converter, so a mock is sufficient.
        sharedConverter = Mockito.mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedConverter = null;
    }

    /**
     * Supplies a stream of argument pairs covering:
     * <ul>
     *   <li>non‑null source with a real converter</li>
     *   <li>null source with a real converter</li>
     *   <li>non‑null source with a {@code null} converter</li>
     *   <li>custom object source with a mocked converter (to verify no interaction)</li>
     * </ul>
     *
     * @return stream of arguments for the parameterized test
     */
    private static Stream<Arguments> provideSourceAndConverter() {
        Converter mockConverter = Mockito.mock(Converter.class);
        return Stream.of(// regular non‑null source with a non‑null (mock) converter
        arguments("some string", mockConverter), // null source with a non‑null (mock) converter
        arguments(null, mockConverter), // non‑null source with a null converter
        arguments(12345, null), // custom object source with a mock converter
        arguments(new DummyObject("dummy"), mockConverter));
    }

    @Test
    void toNullReturnsNullWhenSourceIsNonNullAndConverterIsProvided() {
        Object result = VoidConversions.toNull("some string", sharedConverter);
        assertNull(result, "VoidConversions.toNull should always return null");
    }

    @Test
    void toNullReturnsNullWhenSourceIsNullAndConverterIsProvided() {
        Object result = VoidConversions.toNull(null, sharedConverter);
        assertNull(result, "VoidConversions.toNull should always return null even for a null source");
    }

    @Test
    void toNullReturnsNullWhenConverterIsNull() {
        Object result = VoidConversions.toNull("any object", null);
        assertNull(result, "VoidConversions.toNull should return null even when the Converter argument is null");
    }

    /**
     * Parameterized test that verifies {@code VoidConversions.toNull} returns {@code null}
     * for every combination of source object and converter (including {@code null} values).
     *
     * @param source    the object passed as the first argument (may be {@code null})
     * @param converter the {@link Converter} instance passed as the second argument (may be {@code null})
     */
    @ParameterizedTest(name = "toNull returns null for source={0}, converter={1}")
    @MethodSource("provideSourceAndConverter")
    void toNullAlwaysReturnsNull(Object source, Converter converter) {
        Object result = VoidConversions.toNull(source, converter);
        assertNull(result, "VoidConversions.toNull should always return null");
    }

    /**
     * Additional verification that a mocked {@link Converter} is never interacted with.
     * This test runs after the parameterized test that uses the mock, ensuring the
     * mock remains untouched.
     */
    @Test
    void toNullDoesNotInteractWithConverter() {
        Converter mockConverter = Mockito.mock(Converter.class);
        VoidConversions.toNull(new DummyObject("verify"), mockConverter);
        // Verify that no method on the mock was called.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
