package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static com.cedarsoftware.util.convert.MapConversions.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ThrowableConversions_toMap_Test {

    @Mock
    private Converter // not used by the method but required by signature
    converter;

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    /**
     * Dummy implementation of {@link Converter} used to verify that the method ignores the converter argument.
     */
//     private static class DummyConverter extends Converter {
        // No additional implementation needed; we simply need a concrete instance.
    }

    /**
     * Provides the data for {@link #toMap_successfulConversions}.
     */
    static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// group: toMap - throwable without cause
        Arguments.of("Converts a throwable that has no cause (IllegalArgumentException)", new IllegalArgumentException("invalid argument"), null, mapOf(CLASS, IllegalArgumentException.class.getName(), MESSAGE, "invalid argument")), Arguments.of("Converts a throwable whose getMessage() returns null (NullPointerException)", new NullPointerException(), null, mapOf(CLASS, NullPointerException.class.getName(), MESSAGE, null)), // group: toMap - throwable with cause and cause message
        Arguments.of("Converts a throwable that has a non‑null cause with its own message", new RuntimeException("outer", new IllegalStateException("inner")), null, mapOf(CLASS, RuntimeException.class.getName(), MESSAGE, "outer", CAUSE, IllegalStateException.class.getName(), CAUSE_MESSAGE, "inner")), // group: toMap - throwable with cause and null cause message
        Arguments.of("Converts a throwable whose cause exists but its getMessage() returns null", new Exception("top", new NullPointerException()), null, mapOf(CLASS, Exception.class.getName(), MESSAGE, "top", CAUSE, NullPointerException.class.getName(), CAUSE_MESSAGE, null)), // group: toMap - throwable with null message and cause message
        Arguments.of("Converts a throwable whose own message is null while its cause has a non‑null message", new IllegalArgumentException(null, new IllegalStateException("causeMsg")), null, mapOf(CLASS, IllegalArgumentException.class.getName(), MESSAGE, null, CAUSE, IllegalStateException.class.getName(), CAUSE_MESSAGE, "causeMsg")), // group: toMap - throwable with null messages both
        Arguments.of("Converts a throwable and its cause where both messages are null", new Exception(null, new NullPointerException()), null, mapOf(CLASS, Exception.class.getName(), MESSAGE, null, CAUSE, NullPointerException.class.getName(), CAUSE_MESSAGE, null)), // group: toMap - non-null converter ignored
        Arguments.of("Even when a non‑null Converter instance is supplied, the method does not use it", new RuntimeException("msg", new IllegalArgumentException("cause")), Mockito.mock(Converter.class), mapOf(CLASS, RuntimeException.class.getName(), MESSAGE, "msg", CAUSE, IllegalArgumentException.class.getName(), CAUSE_MESSAGE, "cause")));
    }

    /**
     * Provides the data for {@link #toMap_exceptions}.
     */
    static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// group: non-throwable input throws ClassCastException
        Arguments.of("Passing a non‑Throwable object should result in a ClassCastException", "just a string", null, ClassCastException.class), // group: null from throws NullPointerException (converter null)
        Arguments.of("Passing null as the 'from' argument should cause a NullPointerException (null converter)", null, null, NullPointerException.class), // group: null from throws NullPointerException (converter non‑null)
        Arguments.of("Passing null as the 'from' argument should cause a NullPointerException (non‑null converter)", null, Mockito.mock(Converter.class), NullPointerException.class));
    }

    /**
     * Simple utility to build a map literal without the verbosity of {@code Map.of(...)} (which does not allow null values).
     */
    private static Map<String, Object> mapOf(Object... keyValues) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    @Test
    void toMap_withoutCause_returnsClassAndMessageOnly() {
        // GIVEN
        String message = "simple error";
        Exception ex = new Exception(message);
        // WHEN
        Map<String, Object> result = ThrowableConversions.toMap(ex, converter);
        // THEN
        assertNotNull(result, "Result map should not be null");
        assertEquals(2, result.size(), "Map should contain exactly two entries when there is no cause");
        assertEquals(ex.getClass().getName(), result.get(CLASS), "Class name should be stored under key CLASS");
        assertEquals(message, result.get(MESSAGE), "Message should be stored under key MESSAGE");
        assertFalse(result.containsKey(CAUSE), "Map should not contain CAUSE key when there is no cause");
        assertFalse(result.containsKey(CAUSE_MESSAGE), "Map should not contain CAUSE_MESSAGE key when there is no cause");
    }

    @Test
    void toMap_withCause_includesCauseInformation() {
        // GIVEN
        String causeMsg = "root cause";
        Exception cause = new IllegalArgumentException(causeMsg);
        String topMsg = "higher level";
        Exception ex = new RuntimeException(topMsg, cause);
        // WHEN
        Map<String, Object> result = ThrowableConversions.toMap(ex, converter);
        // THEN
        assertNotNull(result, "Result map should not be null");
        assertEquals(4, result.size(), "Map should contain four entries when a cause is present");
        assertEquals(ex.getClass().getName(), result.get(CLASS), "Class name should be stored under key CLASS");
        assertEquals(topMsg, result.get(MESSAGE), "Message should be stored under key MESSAGE");
        assertEquals(cause.getClass().getName(), result.get(CAUSE), "Cause class name should be stored under key CAUSE");
        assertEquals(causeMsg, result.get(CAUSE_MESSAGE), "Cause message should be stored under key CAUSE_MESSAGE");
    }

    /* -------------------------------------------------------------
     *  Successful conversion tests (no exception expected)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("successfulConversionProvider")
    void toMap_successfulConversions(String description, Object from, Converter converter, Map<String, Object> expected) {
        // WHEN
        Map<String, Object> result = ThrowableConversions.toMap(from, converter);
        // THEN
        assertNotNull(result, "Result map must not be null");
        assertEquals(expected.size(), result.size(), "Result map size should match expected entries");
        // Verify each expected key/value pair
        expected.forEach((k, v) -> assertEquals(v, result.get(k), () -> "Unexpected value for key '" + k + "'"));
    }

    /* -------------------------------------------------------------
     *  Exception‑throwing tests
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionConversionProvider")
    void toMap_exceptions(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> ThrowableConversions.toMap(from, converter), "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}