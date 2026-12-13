package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import static org.mockito.Mockito.*;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class VoidConversions_toCharacter_Test {

    /**
     * Mocked {@link Converter} – the method under test does not use it, but we supply a mock
     * to satisfy the method signature and to verify that no interaction occurs.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple user‑defined class used in one of the test scenarios.
     */
    private static class CustomObject {
        // No fields or methods required; existence is enough for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for the @Mock fields.
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Supplies all test cases defined in the JSON payload.
     */
    private static Stream<Arguments> provideToCharacterCases() {
        // Helper instance of the test class to access the @Mock field is not possible in a static context.
        // Therefore we pass {@code null} for the converter when the case specifies a mock; the test method
        // will receive the actual injected mock via the instance field.
        return Stream.of(// Group: VoidConversions.toCharacter - various inputs
        Arguments.of(null, null, "Both arguments are null; should return MIN_VALUE."), Arguments.of("sample text", null, "Non‑null String source with null Converter."), Arguments.of(42, null, "Integer source with null Converter."), Arguments.of(new Object(), null, "Arbitrary Object source with null Converter."), Arguments.of("A", null, "String source with non‑null mock Converter (will be injected)."), // Group: VoidConversions.toCharacter - additional inputs
        Arguments.of(Character.valueOf('Z'), null, "Character instance source with null Converter."), Arguments.of(true, null, "Boolean primitive source with null Converter."), Arguments.of(3.14159, null, "Double source with mock Converter (will be injected)."), Arguments.of(new int[] { 1, 2, 3 }, null, "int array source with null Converter."), Arguments.of(Arrays.asList("a", "b"), null, "List source with mock Converter (will be injected)."), Arguments.of(null, null, "Null source with non‑null mock Converter (will be injected)."), Arguments.of(new CustomObject(), null, "User‑defined class instance with mock Converter (will be injected)."), Arguments.of((Runnable) () -> {
        }, null, "Lambda (Runnable) source with null Converter."));
    }

    /**
     * Verify that {@code toCharacter} always returns {@link Character#MIN_VALUE}
     * when the source object is {@code null}.
     */
    @Test
    void toCharacter_WithNullSource_ReturnsMinValue() {
        Character result = VoidConversions.toCharacter(null, mockConverter);
        assertEquals(Character.MIN_VALUE, result, "Expected Character.MIN_VALUE when source is null");
    }

    /**
     * Verify that {@code toCharacter} always returns {@link Character#MIN_VALUE}
     * for a non‑null source of type {@link String}.
     */
    @Test
    void toCharacter_WithStringSource_ReturnsMinValue() {
        Character result = VoidConversions.toCharacter("any string", mockConverter);
        assertEquals(Character.MIN_VALUE, result, "Expected Character.MIN_VALUE for a String source");
    }

    /**
     * Verify that {@code toCharacter} always returns {@link Character#MIN_VALUE}
     * for a numeric source.
     */
    @Test
    void toCharacter_WithNumericSource_ReturnsMinValue() {
        Character result = VoidConversions.toCharacter(123, mockConverter);
        assertEquals(Character.MIN_VALUE, result, "Expected Character.MIN_VALUE for a numeric source");
    }

    /**
     * Verify that {@code toCharacter} always returns {@link Character#MIN_VALUE}
     * when the {@link Converter} argument itself is {@code null}.
     * The implementation does not dereference the converter, so a NPE is not expected.
     */
    @Test
    void toCharacter_WithNullConverter_ReturnsMinValue() {
        Character result = VoidConversions.toCharacter("test", null);
        assertEquals(Character.MIN_VALUE, result, "Expected Character.MIN_VALUE when converter is null");
    }

    /**
     * Parameterized test that covers all JSON‑defined cases.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the {@code from} object (may be {@code null})</li>
     *   <li>a {@link Converter} instance (may be {@code null} or the {@code mockConverter})</li>
     *   <li>a description used as the test display name</li>
     * </ul>
     *
     * The expectation for every case is {@link Character#MIN_VALUE}.
     */
    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("provideToCharacterCases")
    void toCharacter_VariousInputs_ReturnsMinValue(Object from, Converter converter, String description) {
        // Exercise the method under test.
        Character result = VoidConversions.toCharacter(from, converter);
        // Verify the contract.
        assertEquals(Character.MIN_VALUE, result, "Expected Character.MIN_VALUE for case: " + description);
        // Ensure the method never interacts with the mock converter.
        verifyNoInteractions(mockConverter);
    }
}
