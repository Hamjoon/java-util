package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
// Allows non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class VoidConversions_toCharacter_Test {

    /**
     * Shared {@link Converter} instance used for the “real” conversion tests.
     */
    private static Converter realConverter;

    /**
     * Mocked {@link Converter} – used to verify that the method does not interact with it.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple POJO used for the “custom object” test case.
     */
    private static class CustomObject {

        private final String name;

        CustomObject(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "CustomObject{name='" + name + "'}";
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Both converters are simple Mockito mocks – they do nothing unless explicitly stubbed.
        realConverter = Mockito.mock(Converter.class);
//         mockConverter = Mockito.mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        realConverter = null;
//         mockConverter = null;
    }

    /**
     * Supplies the arguments for {@link #toCharacter_behaviour(Object, Converter, char, String)}.
     * The data mirrors the JSON test cases provided in the task description.
     */
    Stream<Arguments> toCharacterArguments() {
        // A mock that throws on *any* interaction – used to prove the method never touches it.
        Converter throwingMock = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
        return Stream.of(// 1. Both arguments null
        Arguments.of(null, null, '\u0000', "Both arguments are null; method should safely return Character.MIN_VALUE without throwing."), // 2. Null source, non‑null mock converter
        Arguments.of(null, mockConverter, '\u0000', "Null source object with a non‑null Converter; method ignores the converter and returns Character.MIN_VALUE."), // 3. Integer source, null converter
        Arguments.of(123, null, '\u0000', "Integer source with null Converter; method should still return Character.MIN_VALUE."), // 4. String \"A\", mock converter
        Arguments.of("A", mockConverter, '\u0000', "String source representing a character; method does not perform conversion and returns Character.MIN_VALUE."), // 5. Unicode string \"Ω\", mock converter
        Arguments.of("Ω", mockConverter, '\u0000', "Unicode string source; method should still return Character.MIN_VALUE."), // 6. String \"Z\", mock converter
        Arguments.of("Z", mockConverter, '\u0000', "Another string source; confirms consistent return value."), // 7. String \"Z\", null converter
        Arguments.of("Z", null, '\u0000', "String source with null Converter; verifies method does not depend on the converter."), // 8. String \"Z\", throwing mock converter
        Arguments.of("Z", throwingMock, '\u0000', "Converter that would throw if used; since the method never calls it, it should still return Character.MIN_VALUE."), // 9. Boolean true, mock converter
        Arguments.of(Boolean.TRUE, mockConverter, '\u0000', "Boolean source; method ignores type and returns Character.MIN_VALUE."), // 10. Custom arbitrary object, mock converter
        Arguments.of(new CustomObject("object"), mockConverter, '\u0000', "Arbitrary custom object as source; method should still return Character.MIN_VALUE."));
    }

    @Test
    void toCharacter_returnsMinValue_whenSourceIsNull_andRealConverter() {
        Character result = VoidConversions.toCharacter(null, realConverter);
        assertEquals(Character.MIN_VALUE, result, "toCharacter should return Character.MIN_VALUE for a null source object");
    }

    @Test
    void toCharacter_returnsMinValue_whenSourceIsString_andRealConverter() {
        Character result = VoidConversions.toCharacter("any string", realConverter);
        assertEquals(Character.MIN_VALUE, result, "toCharacter should return Character.MIN_VALUE regardless of the source object");
    }

    @Test
    void toCharacter_returnsMinValue_whenSourceIsObject_andMockConverter() {
        // The mock is not expected to be used; we simply pass it in.
        Character result = VoidConversions.toCharacter(new Object(), mockConverter);
        assertEquals(Character.MIN_VALUE, result, "toCharacter should return Character.MIN_VALUE even when a mock Converter is supplied");
    }

    @Test
    void toCharacter_alwaysReturnsSameInstance() {
        // Repeated calls should yield the same primitive value (autoboxed Character).
        Character first = VoidConversions.toCharacter(123, realConverter);
        Character second = VoidConversions.toCharacter("xyz", mockConverter);
        assertEquals(first, second, "Multiple invocations should consistently return the same Character value");
    }

    /**
     * Parameterized test that iterates over all JSON‑defined scenarios.
     * Each scenario asserts that {@code VoidConversions.toCharacter} returns
     * {@code Character.MIN_VALUE} and never interacts with the supplied {@link Converter}.
     */
    @ParameterizedTest(name = "{index}: from={0}, converter={1} ⇒ expected='\\0' – {3}")
    @MethodSource("toCharacterArguments")
    void toCharacter_behaviour(Object from, Converter converter, char expected, String description) {
        // Act
        Character result = VoidConversions.toCharacter(from, converter);
        // Assert the returned value matches Character.MIN_VALUE
        assertEquals(expected, result.charValue(), () -> "Unexpected result for case: " + description);
        // Verify that the method never calls any method on the converter (if supplied)
        if (converter != null) {
            Mockito.verifyNoInteractions(converter);
        }
    }
}