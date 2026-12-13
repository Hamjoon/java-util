package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toString_Test {

    @Mock
    private Converter // Mockito will initialize this mock
    mockConverter;

    /**
     * Simple {@link Converter} implementation used to verify that a non‑null
     * converter does not affect the result.
     */
//     static class DummyConverter extends Converter {
        // No additional implementation needed for the tests
    }

    /**
     * Simple dummy class used in a few tests.
     */
    class Dummy {

        @Override
        public String toString() {
            return "DummyObject";
        }
    }

    /**
     * Test helper with a custom {@code toString()} implementation.
     */
    static class CharacterConversionsTestHelper {

        @Override
        public String toString() {
            return "custom";
        }
    }

    /**
     * Object whose {@code toString()} deliberately throws the supplied exception.
     */
    static class ExceptionThrowingObject {

        private final Class<? extends RuntimeException> exceptionClass;

        private final String message;

        ExceptionThrowingObject(Class<? extends RuntimeException> exceptionClass, String message) {
            this.exceptionClass = exceptionClass;
            this.message = message;
        }

        @Override
        public String toString() {
            try {
                RuntimeException ex = exceptionClass.getConstructor(String.class).newInstance(message);
                throw ex;
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Minimal concrete implementation of {@link ConverterOptions}.
     * The real library may provide a default implementation; for the
     * purpose of these tests an empty subclass is sufficient.
     */
//     private static class SimpleConverterOptions extends ConverterOptions {
        // No additional configuration required for the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the Mockito annotations for @Mock fields
        MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the Converter mock was not interacted with,
        // because CharacterConversions.toString does not use it.
        verifyNoInteractions(mockConverter);
    }

    private static Stream<Arguments> basicScenariosProvider() {
        Date epoch = new Date(0);
        return Stream.of(// Both from and converter are null → literal "null"
        arguments(null, null, "null", "Both `from` and `converter` are null; concatenation yields the literal \"null\"."), // String input should be returned unchanged
        arguments("hello", null, "hello", "When `from` is already a `String`, the method should return the same string unchanged."), // Integer wrapper
        arguments(Integer.valueOf(123), null, "123", "A numeric wrapper (`Integer`) is converted to its textual representation."), // Date object – use runtime value to avoid locale issues
        arguments(new Date(0), null, epoch.toString(), "The `Date` object's `toString()` is used; the exact format depends on the default locale."), // Custom object overriding toString()
        arguments(new CharacterConversionsTestHelper(), null, "custom", "An object that overrides `toString()` to return \"custom\" should produce that exact string."), // Non‑null Converter instance (should be ignored)
        arguments("test", dummyConverter(), "test", "A non‑null `Converter` instance is supplied, but `toString` does not use it."));
    }

    private static Stream<Arguments> primitiveWrapperProvider() {
        return Stream.of(arguments(Boolean.TRUE, "true", "Boolean wrapper `Boolean.TRUE` is concatenated, resulting in the string \"true\"."), arguments(Character.valueOf('c'), "c", "Character wrapper is converted to its single‑character string representation."), arguments(Double.valueOf(45.67), "45.67", "Double wrapper yields its decimal textual representation."), arguments(Float.valueOf(12.34f), "12.34", "Float wrapper is converted to string, preserving the decimal format."), arguments(Byte.valueOf((byte) 5), "5", "Byte wrapper yields the integer string representation."), arguments(Short.valueOf((short) 7), "7", "Short wrapper yields its decimal string."), arguments(Long.valueOf(123456789L), "123456789", "Long wrapper produces its decimal textual representation."));
    }

    private static Stream<Arguments> exceptionScenariosProvider() {
        return Stream.of(arguments(new ExceptionThrowingObject(RuntimeException.class, "runtime error"), RuntimeException.class), arguments(new ExceptionThrowingObject(NullPointerException.class, "null pointer"), NullPointerException.class), arguments(new ExceptionThrowingObject(IllegalStateException.class, "illegal state"), IllegalStateException.class));
    }

    /**
     * Helper that creates a minimal, non‑null {@link Converter} instance.
     * The actual behaviour of the converter is irrelevant for the
     * {@code CharacterConversions.toString} tests – the method should ignore it.
     */
//     private static Converter dummyConverter() {
//         return new Converter(new SimpleConverterOptions());
//     }

    @Test
    void toString_WithStringInput_ReturnsSameString() {
        // given
        String input = "hello world";
        // when
        String result = CharacterConversions.toString(input, mockConverter);
        // then
        assertEquals("hello world", result);
    }

    @Test
    void toString_WithIntegerInput_ReturnsStringRepresentation() {
        // given
        Integer input = 42;
        // when
        String result = CharacterConversions.toString(input, mockConverter);
        // then
        assertEquals("42", result);
    }

    @Test
    void toString_WithNullInput_ReturnsLiteralNullString() {
        // given
        Object input = null;
        // when
        String result = CharacterConversions.toString(input, mockConverter);
        // then
        assertEquals("null", result);
    }

    @Test
    void toString_WithCustomObject_UsesObjectToString() {
        // given
        Dummy input = new Dummy();
        // when
        String result = CharacterConversions.toString(input, mockConverter);
        // then
        assertEquals("DummyObject", result);
    }

    @Test
    void toString_WithBooleanInput_ReturnsStringRepresentation() {
        // given
        Boolean input = Boolean.TRUE;
        // when
        String result = CharacterConversions.toString(input, mockConverter);
        // then
        assertEquals("true", result);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicScenariosProvider")
    void toString_BasicScenarios(Object from, Converter converter, String expected, String description) {
        // when
        String result = CharacterConversions.toString(from, converter);
        // then
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("primitiveWrapperProvider")
    void toString_PrimitiveWrappers(Object from, String expected, String description) {
        // when
        String result = CharacterConversions.toString(from, null);
        // then
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] expects {1}")
    @MethodSource("exceptionScenariosProvider")
    void toString_ExceptionScenarios(Object from, Class<? extends Throwable> expectedException) {
        // then
        assertThrows(expectedException, () -> CharacterConversions.toString(from, null), "The exception thrown by the object's toString() must propagate unchanged.");
    }
}