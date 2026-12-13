package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoidConversions_toBoolean_Test {

    /**
     * Mocked {@link Converter} – the method under test does not use it,
     *  but it is required by the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple user‑defined class used in one of the test cases.
     */
    private static final class CustomObject {
        // No behaviour – just a distinct type.
    }

    /**
     * Creates a {@link Converter} mock that throws on *any* method invocation.
     *  The {@code toBoolean} implementation never calls the converter,
     *  so the test should complete without an exception.
     */
    private static Converter createThrowingConverterMock() {
        return mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
    }

    private static Stream<Arguments> group1Provider() {
        return Stream.of(// Both arguments are null
        Arguments.of("Both arguments are null – method should still return Boolean.FALSE.", null, null), // Non‑null source, null converter
        Arguments.of("Non‑null source object with a null converter – result must be Boolean.FALSE.", new Object(), null), // Null source, mocked converter
        Arguments.of("Null source object with a (mocked) Converter – method ignores the converter and returns Boolean.FALSE.", null, mock(Converter.class)), // Integer source, mocked converter
        Arguments.of("Source is an Integer, converter is provided – still returns Boolean.FALSE.", Integer.valueOf(42), mock(Converter.class)), // String that looks like a boolean
        Arguments.of("Source is a String that looks like a boolean value, but method is hard‑coded to return Boolean.FALSE.", "true", mock(Converter.class)));
    }

    private static Stream<Arguments> group2Provider() {
        return Stream.of(// Boolean.TRUE source, null converter
        Arguments.of("Source is a Boolean true primitive wrapper; method must still return the constant Boolean.FALSE.", Boolean.TRUE, null), // Boolean.FALSE source, null converter
        Arguments.of("Source is a Boolean false primitive wrapper; method must still return Boolean.FALSE.", Boolean.FALSE, null), // String "false", null converter
        Arguments.of("Source is a String that looks like a false boolean value; method ignores content and returns Boolean.FALSE.", "false", null), // int array, null converter
        Arguments.of("Source is an int array; method must still return Boolean.FALSE.", new int[] { 1, 2, 3 }, null), // Empty list, null converter
        Arguments.of("Source is an empty List; method must still return Boolean.FALSE.", java.util.Collections.emptyList(), null), // Custom object with mocked converter
        Arguments.of("Source is a user‑defined object with a mocked Converter; method never invokes the converter and returns Boolean.FALSE.", new CustomObject(), mock(Converter.class)), // Long source with a converter that throws if called
        Arguments.of("Source is a Long; the supplied Converter throws if called, but toBoolean never calls it, so the method still returns Boolean.FALSE without exception.", 42L, createThrowingConverterMock()));
    }

    @Test
    void toBoolean_returnsFalse_whenInputIsNull() {
        // GIVEN
        Object input = null;
        // WHEN
        Boolean result = VoidConversions.toBoolean(input, mockConverter);
        // THEN
        assertSame(Boolean.FALSE, result, "Expected Boolean.FALSE for null input");
    }

    @Test
    void toBoolean_returnsFalse_whenInputIsNonNull() {
        // GIVEN
        Object input = "any non‑null value";
        // WHEN
        Boolean result = VoidConversions.toBoolean(input, mockConverter);
        // THEN
        assertSame(Boolean.FALSE, result, "Expected Boolean.FALSE for non‑null input");
    }

    @Test
    void toBoolean_returnsFalse_withDifferentConverterInstances() {
        // GIVEN
        Object input = 123;
        // Create a second mock Converter to ensure the method does not depend on a specific instance.
        Converter anotherMock = org.mockito.Mockito.mock(Converter.class);
        // WHEN
        Boolean result1 = VoidConversions.toBoolean(input, mockConverter);
        Boolean result2 = VoidConversions.toBoolean(input, anotherMock);
        // THEN
        assertSame(Boolean.FALSE, result1, "First call should return Boolean.FALSE");
        assertSame(Boolean.FALSE, result2, "Second call should also return Boolean.FALSE");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("group1Provider")
    void toBoolean_alwaysReturnsFalse_Group1(String description, Object from, Converter converter) {
        // WHEN
        Boolean result = VoidConversions.toBoolean(from, converter);
        // THEN
        assertSame(Boolean.FALSE, result, () -> "Expected Boolean.FALSE for case: " + description);
        // The method must not interact with the converter (if one was supplied)
        if (converter != null) {
            verifyNoInteractions(converter);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("group2Provider")
    void toBoolean_alwaysReturnsFalse_Group2(String description, Object from, Converter converter) {
        // WHEN
        Boolean result = VoidConversions.toBoolean(from, converter);
        // THEN
        assertSame(Boolean.FALSE, result, () -> "Expected Boolean.FALSE for case: " + description);
        // Verify that the converter (if any) was never used.
        if (converter != null) {
            verifyNoInteractions(converter);
        }
    }
}
