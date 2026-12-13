package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoidConversions_toBoolean_Test {

    /**
     * Mocked {@link Converter} – the method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple custom class used in one of the test scenarios.
     */
    private static final class CustomObject {
        // No behaviour required – the class exists solely to act as a distinct object type.
    }

    /**
     * Supplies all test scenarios described in the JSON specification.
     *
     * @return a stream of arguments for the parameterized test
     */
    Stream<Arguments> provideToBooleanCases() {
        // Converter that would return true if it were called – we simply use a mock because the method never calls it.
        Converter converterThatWouldReturnTrueIfCalled = mockConverter;
        // Converter that would throw an exception if called.
        Converter converterThatThrowsIfUsed = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
        // Converter that would return true if called – again a plain mock is sufficient.
        Converter converterThatReturnsTrueIfCalled = mockConverter;
        // Converter that would throw a RuntimeException if called.
        Converter converterThatThrowsRuntimeExceptionIfCalled = mock(Converter.class, invocation -> {
            throw new RuntimeException("Runtime exception from converter");
        });
        // Spy converter – we use a mock and later verify that no interactions occurred.
        Converter converterSpy = mock(Converter.class);
        // A generic mock converter used for many cases.
        Converter genericMock = mockConverter;
        return Stream.of(// 1. Both arguments are null.
        Arguments.of(null, null, "Both arguments are null – the method should safely handle nulls and still return Boolean.FALSE."), // 2. Integer with null converter.
        Arguments.of(123, null, "A non‑null Integer is supplied with a null Converter; the method ignores the value and returns Boolean.FALSE."), // 3. String with a mock converter.
        Arguments.of("some string", genericMock, "A String and a mock Converter are passed – the method does not invoke the converter and must still return Boolean.FALSE."), // 4. Boolean.TRUE with a converter that could return true.
        Arguments.of(Boolean.TRUE, converterThatWouldReturnTrueIfCalled, "Even when the source object is a Boolean true and the Converter could convert it to true, the implementation returns the constant Boolean.FALSE."), // 5. Custom object with a converter that would throw if used.
        Arguments.of(new CustomObject(), converterThatThrowsIfUsed, "A custom object and a Converter that would throw an exception if invoked are supplied. Since the method never calls the converter, no exception is thrown and Boolean.FALSE is returned."), // 6. Any value with any converter – verify reference equality.
        Arguments.of("any value", genericMock, "Verify that the method returns the shared constant Boolean.FALSE object, not a new Boolean instance."), // 7. Empty string with null converter.
        Arguments.of("", null, "Empty string with a null Converter – the method must still return the shared Boolean.FALSE constant."), // 8. Empty array with a mock converter.
        Arguments.of(new Object[0], genericMock, "An empty array and a mock Converter – verifies that array values are ignored and Boolean.FALSE is returned."), // 9. Non‑empty list with a converter that would return true if called.
        Arguments.of(java.util.List.of(1, 2, 3), converterThatReturnsTrueIfCalled, "A non‑empty list with a Converter that would return true if invoked – the method never calls the converter and must still return Boolean.FALSE."), // 10. Enum constant with null converter.
        Arguments.of(java.time.DayOfWeek.MONDAY, null, "An enum constant (DayOfWeek.MONDAY) with a null Converter – ensures enum values do not affect the constant return value."), // 11. Double value with null converter.
        Arguments.of(3.14159, null, "A Double value with a null Converter – tests handling of floating‑point numbers."), // 12. Boolean.TRUE with a converter that would throw a RuntimeException if used.
        Arguments.of(Boolean.TRUE, converterThatThrowsRuntimeExceptionIfCalled, "Boolean true with a Converter that would throw an exception if used – confirms the method never invokes the converter."), // 13. Generic object with a spy converter (verify zero interactions).
        Arguments.of(new Object(), converterSpy, "A generic object with a spy Converter that records invocation – after the call the spy should show zero interactions, proving the method does not call the converter."), // 14. Both arguments null except the Converter is a throwing stub.
        Arguments.of(null, converterThatThrowsIfUsed, "Both arguments null except the Converter is a throwing stub – the method must ignore the converter and still return Boolean.FALSE without throwing."));
    }

    @Test
    void toBoolean_returnsFalse_whenSourceIsNull() {
        Boolean result = VoidConversions.toBoolean(null, mockConverter);
        assertSame(Boolean.FALSE, result, "Expected Boolean.FALSE for null source");
    }

    @Test
    void toBoolean_returnsFalse_whenSourceIsBooleanTrue() {
        Boolean result = VoidConversions.toBoolean(Boolean.TRUE, mockConverter);
        assertSame(Boolean.FALSE, result, "Expected Boolean.FALSE for Boolean.TRUE source");
    }

    @Test
    void toBoolean_returnsFalse_whenSourceIsBooleanFalse() {
        Boolean result = VoidConversions.toBoolean(Boolean.FALSE, mockConverter);
        assertSame(Boolean.FALSE, result, "Expected Boolean.FALSE for Boolean.FALSE source");
    }

    @Test
    void toBoolean_returnsFalse_whenSourceIsString() {
        Boolean result = VoidConversions.toBoolean("true", mockConverter);
        assertSame(Boolean.FALSE, result, "Expected Boolean.FALSE for String source");
    }

    @Test
    void toBoolean_returnsFalse_whenSourceIsNumber() {
        Boolean result = VoidConversions.toBoolean(1, mockConverter);
        assertSame(Boolean.FALSE, result, "Expected Boolean.FALSE for numeric source");
    }

    @Test
    void toBoolean_returnsFalse_whenSourceIsObject() {
        Object someObject = new Object();
        Boolean result = VoidConversions.toBoolean(someObject, mockConverter);
        assertSame(Boolean.FALSE, result, "Expected Boolean.FALSE for generic Object source");
    }

    /**
     * Parameterized test that runs the same assertions for every entry defined in
     * {@link #provideToBooleanCases()}.
     *
     * @param from        the source object passed to {@code toBoolean}
     * @param converter   the {@link Converter} instance passed to {@code toBoolean}
     * @param description textual description of the scenario (used as the assertion message)
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideToBooleanCases")
    void toBoolean_alwaysReturnsFalse(Object from, Converter converter, String description) {
        // Act
        Boolean result = VoidConversions.toBoolean(from, converter);
        // Assert that the exact constant instance is returned.
        assertSame(Boolean.FALSE, result, description);
        // Verify that the method never interacts with the supplied converter (if any).
        if (converter != null) {
            verifyNoInteractions(converter);
        }
    }
}
