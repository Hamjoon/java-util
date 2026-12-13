package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class VoidConversions_toBoolean_Test {

    /**
     * Mocked {@link Converter} – the method under test should never invoke it.
     */
    @Mock
    Converter converter;

    /**
     * Mocked {@link Converter}. The method under test must never invoke it.
     */
    @Mock
    Converter converterMock;

    @AfterEach
    void teardownAfterEach() {
        // Verify that the method under test did not interact with the mock.
        // This guards against future changes that might start using the converter.
        org.mockito.Mockito.verifyNoInteractions(converter);
    }

    /**
     * Supplies the arguments for {@link #toBoolean_returnsFalse(Object, Converter, String)}.
     *
     * @return a stream of {@link Arguments} matching the JSON test cases.
     */
    static Stream<Arguments> toBooleanProvider() {
        // A generic mock that can stand in for any non‑null Converter required by the test data.
        Converter dummyConverter = Mockito.mock(Converter.class);
        return Stream.of(// 1. both arguments null
        Arguments.of(null, null, "When both arguments are null, the method should still return Boolean.FALSE."), // 2. String "true" with null converter
        Arguments.of("true", null, "Even if the source object is a String representing true, the method must ignore it and return Boolean.FALSE."), // 3. Boolean.TRUE with a non‑null converter
        Arguments.of(Boolean.TRUE, dummyConverter, "When a non‑null Converter implementation is supplied, the method still returns Boolean.FALSE and does not invoke the converter."), // 4. Numeric source with a non‑null converter
        Arguments.of(12345, dummyConverter, "For a numeric source object, the method should still return Boolean.FALSE, confirming no type‑specific logic exists."), // 5. Generic Object with null converter
        Arguments.of(new Object(), null, "When the source is a generic Object instance and converter is null, the method still returns Boolean.FALSE."), // 6. Null source with a non‑null converter
        Arguments.of(null, dummyConverter, "When the source is null but a non‑null Converter is supplied, the method ignores both arguments and returns Boolean.FALSE."), // 7. String "false" with a non‑null converter
        Arguments.of("false", dummyConverter, "Even if the string represents false, the method does not interpret it and returns Boolean.FALSE."), // 8. int array source with null converter
        Arguments.of(new int[] { 1, 2, 3 }, null, "An array source object does not affect the constant return value; Boolean.FALSE is returned."), // 9. Empty list source with a non‑null converter
        Arguments.of(Collections.emptyList(), dummyConverter, "An empty collection as source, together with a converter, still yields Boolean.FALSE."), // 10. Character source with a non‑null converter
        Arguments.of(Character.valueOf('Y'), dummyConverter, "A Character source value is ignored; the method returns Boolean.FALSE regardless of the converter."));
    }

    @Test
    void toBoolean_returnsFalse_forNullInput() {
        Boolean result = VoidConversions.toBoolean(null, converterMock);
        assertEquals(Boolean.FALSE, result, "toBoolean(null, ...) should return Boolean.FALSE");
    }

    @Test
    void toBoolean_returnsFalse_forNonNullObject() {
        Object someObject = new Object();
        Boolean result = VoidConversions.toBoolean(someObject, converterMock);
        assertEquals(Boolean.FALSE, result, "toBoolean(non‑null, ...) should return Boolean.FALSE");
    }

    @Test
    void toBoolean_returnsFalse_forVariousTypes() {
        // A selection of distinct source objects.
        Object[] sources = { "string", 123, true, new int[] { 1, 2, 3 }, new java.util.Date() };
        for (Object src : sources) {
            Boolean result = VoidConversions.toBoolean(src, converter);
            assertEquals(Boolean.FALSE, result, "toBoolean(" + src + ", ...) should return Boolean.FALSE");
        }
    }

    /**
     * Parameterized test that covers every scenario from the JSON specification.
     *
     * @param from        the source object passed to {@code toBoolean}
     * @param converter   the {@link Converter} instance (may be {@code null})
     * @param description a short description used as the test name
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("toBooleanProvider")
    void toBoolean_returnsFalse(Object from, Converter converter, String description) {
        // Act
        Boolean result = VoidConversions.toBoolean(from, converter);
        // Assert
        assertEquals(Boolean.FALSE, result, () -> "Expected Boolean.FALSE for case: " + description);
    }
}
