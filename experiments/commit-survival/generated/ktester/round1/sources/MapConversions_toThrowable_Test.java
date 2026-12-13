package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapConversions_toThrowable_Test {

    /**
     * A (mocked) {@link Converter} – the method under test does not invoke any behaviour on it.
     */
    private Converter converter;

    /**
     * Simple {@link Throwable} implementation that only provides a no‑arg constructor.
     * Used to verify the error path when the target class lacks the required constructors.
     */
    public static class MyThrowable extends Throwable {

        public MyThrowable() {
            super();
        }
    }

    /**
     * Simple exception with both (String) and (String,Throwable) constructors.
     */
    public static class MyException extends Exception {

        public MyException(String message) {
            super(message);
        }

        public MyException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Simple cause exception with both constructors.
     */
    public static class CauseException extends Exception {

        public CauseException(String message) {
            super(message);
        }

        public CauseException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Exception that lacks a (String,Throwable) constructor.
     */
    public static class MyExceptionNoCauseCtor extends Exception {

        public MyExceptionNoCauseCtor(String message) {
            super(message);
        }
    }

    /**
     * Exception that lacks a (String) constructor (only (String,Throwable) present).
     */
    public static class NoStringCtorException extends Exception {

        public NoStringCtorException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Cause class without a (String) constructor – only default constructor.
     */
    public static class CauseNoStringCtor extends Exception {

        public CauseNoStringCtor() {
            super();
        }
    }

    /**
     * Cause class whose (String) constructor deliberately throws an exception.
     */
    public static class CauseThrowsException extends Exception {

        public CauseThrowsException(String message) {
            super(message);
            throw new RuntimeException("Constructor failure");
        }
    }

    /**
     * Exception class whose (String) constructor deliberately throws an exception.
     */
    public static class ExceptionThrowsException extends Exception {

        public ExceptionThrowsException(String message) {
            super(message);
            throw new RuntimeException("Constructor failure");
        }
    }

    /**
     * Exception class that can be both the outer exception and its own cause.
     */
    public static class SelfCauseException extends Exception {

        public SelfCauseException(String message) {
            super(message);
        }

        public SelfCauseException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid accidental state sharing.
        converter = mock(Converter.class);
    }

    /**
     * Helper to build the map expected by {@code MapConversions.toThrowable}.
     */
    private static Map<String, Object> map(String className, String message, String causeClass, String causeMessage) {
        Map<String, Object> m = new HashMap<>();
        if (className != null)
            m.put(MapConversions.CLASS, className);
        if (message != null)
            m.put(MapConversions.MESSAGE, message);
        if (causeClass != null)
            m.put(MapConversions.CAUSE, causeClass);
        if (causeMessage != null)
            m.put(MapConversions.CAUSE_MESSAGE, causeMessage);
        return m;
    }

    private static Stream<Arguments> branchCoverageCases() {
        return Stream.of(// No cause information supplied
        Arguments.of("No cause information supplied", map(MyException.class.getName(), "simple message", null, null), MyException.class, "simple message", null, null), // Both causeClassName and causeMessage are present
        Arguments.of("Both causeClassName and causeMessage are present", map(MyException.class.getName(), "with cause", CauseException.class.getName(), "inner cause"), MyException.class, "with cause", CauseException.class, "inner cause"), // CAUSE key is an empty string – no cause should be created
        Arguments.of("Empty cause string", map(MyException.class.getName(), "empty cause", "", "ignored"), MyException.class, "empty cause", null, null), // CAUSE key is null – no cause should be created
        Arguments.of("Null cause", map(MyException.class.getName(), "null cause", null, "ignored"), MyException.class, "null cause", null, null), // Invalid exception class name
        Arguments.of("Invalid exception class name", map("non.existent.ExceptionClass", "won't matter", null, null), null, null, null, null), // Invalid cause class name
        Arguments.of("Invalid cause class name", map(MyException.class.getName(), "bad cause class", "non.existent.Cause", "ignored"), null, null, null, null), // Exception class lacks (String,Throwable) ctor when cause is present
        Arguments.of("Exception lacks (String,Throwable) ctor", map(MyExceptionNoCauseCtor.class.getName(), "has cause but no (String,Throwable) ctor", CauseException.class.getName(), "inner"), null, null, null, null), // Cause class lacks (String) ctor
        Arguments.of("Cause lacks (String) ctor", map(MyException.class.getName(), "cause without String ctor", CauseNoStringCtor.class.getName(), "ignored"), null, null, null, null));
    }

    @Test
    void shouldReconstructExceptionWithCause() {
        // GIVEN
        String exceptionClass = IllegalArgumentException.class.getName();
        String causeClass = IllegalStateException.class.getName();
        String message = "top level message";
        String causeMessage = "inner cause";
        Map<String, Object> source = map(exceptionClass, message, causeClass, causeMessage);
        // WHEN
        Throwable result = MapConversions.toThrowable(source, converter);
        // THEN
        assertTrue(result instanceof IllegalArgumentException, "Result should be an IllegalArgumentException");
        assertEquals(message, result.getMessage(), "Message must be propagated");
        assertNotNull(result.getCause(), "Cause must be set");
        assertTrue(result.getCause() instanceof IllegalStateException, "Cause should be IllegalStateException");
        assertEquals(causeMessage, result.getCause().getMessage(), "Cause message must be propagated");
    }

    @Test
    void shouldReconstructExceptionWithoutCause() {
        // GIVEN
        String exceptionClass = RuntimeException.class.getName();
        String message = "runtime only";
        Map<String, Object> source = map(exceptionClass, message, null, null);
        // WHEN
        Throwable result = MapConversions.toThrowable(source, converter);
        // THEN
        assertTrue(result instanceof RuntimeException, "Result should be a RuntimeException");
        assertEquals(message, result.getMessage(), "Message must be propagated");
        assertNull(result.getCause(), "Cause should be null when not supplied");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenClassNotFound() {
        // GIVEN
        String bogusClass = "com.example.DoesNotExist";
        Map<String, Object> source = map(bogusClass, "msg", null, null);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(source, converter));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception instance"), "Exception message should indicate reconstruction failure");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenNoSuitableConstructor() {
        // GIVEN a Throwable subclass with no (String) or (String,Throwable) constructors
        String className = MyThrowable.class.getName();
        Map<String, Object> source = map(className, "msg", null, null);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(source, converter));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception instance"), "Exception message should indicate reconstruction failure");
    }

    /**
     * Group: “MapConversions.toThrowable – branch coverage”
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("branchCoverageCases")
    void branchCoverageTests(String description, Map<String, Object> source, Class<? extends Throwable> expectedClass, String expectedMessage, Class<? extends Throwable> expectedCauseClass, String expectedCauseMessage) {
        if (expectedClass != null) {
            // Expect a successful reconstruction.
            Throwable result = MapConversions.toThrowable(source, converter);
            assertTrue(expectedClass.isInstance(result), description);
            assertEquals(expectedMessage, result.getMessage(), description);
            if (expectedCauseClass == null) {
                assertNull(result.getCause(), description);
            } else {
                assertNotNull(result.getCause(), description);
                assertTrue(expectedCauseClass.isInstance(result.getCause()), description);
                assertEquals(expectedCauseMessage, result.getCause().getMessage(), description);
            }
        } else {
            // Expect an IllegalArgumentException wrapping the failure.
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(source, converter), description);
            assertTrue(ex.getMessage().contains("Unable to reconstruct exception instance"), description);
        }
    }

    /**
     * Group: “MapConversions.toThrowable – missing CLASS key”
     */
    @Test
    void missingClassKey() {
        Map<String, Object> source = map(null, "no class", null, null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(source, converter));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception instance"));
    }

    /**
     * Group: “MapConversions.toThrowable – exception class without (String) ctor”
     */
    @Test
    void exceptionWithoutStringCtor() {
        Map<String, Object> source = map(NoStringCtorException.class.getName(), "msg", null, null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(source, converter));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception instance"));
    }

    /**
     * Group: “MapConversions.toThrowable – null message value”
     */
    @Test
    void nullMessageValue() {
        Map<String, Object> source = map(MyException.class.getName(), null, null, null);
        Throwable result = MapConversions.toThrowable(source, converter);
        assertTrue(result instanceof MyException);
        assertNull(result.getMessage());
        assertNull(result.getCause());
    }

    /**
     * Group: “MapConversions.toThrowable – null causeMessage with valid cause class”
     */
    @Test
    void nullCauseMessageWithValidCauseClass() {
        Map<String, Object> source = map(MyException.class.getName(), "outer", CauseException.class.getName(), null);
        Throwable result = MapConversions.toThrowable(source, converter);
        assertTrue(result instanceof MyException);
        assertEquals("outer", result.getMessage());
        assertNotNull(result.getCause());
        assertTrue(result.getCause() instanceof CauseException);
        assertNull(result.getCause().getMessage());
    }

    /**
     * Group: “MapConversions.toThrowable – same class used for cause and exception”
     */
    @Test
    void sameClassUsedForCauseAndException() {
        Map<String, Object> source = map(SelfCauseException.class.getName(), "outer", SelfCauseException.class.getName(), "inner");
        Throwable result = MapConversions.toThrowable(source, converter);
        assertTrue(result instanceof SelfCauseException);
        assertEquals("outer", result.getMessage());
        assertNotNull(result.getCause());
        assertTrue(result.getCause() instanceof SelfCauseException);
        assertEquals("inner", result.getCause().getMessage());
    }

    /**
     * Group: “MapConversions.toThrowable – non‑String CLASS value”
     */
//     @Test
//     void nonStringClassValue() {
//         Map<String, Object> source = map(12345, "msg", null, null);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(source, converter));
//         assertTrue(ex.getMessage().contains("Unable to reconstruct exception instance"));
//     }

    /**
     * Group: “MapConversions.toThrowable – from not a Map”
     */
    @Test
    void fromNotAMap() {
        assertThrows(ClassCastException.class, () -> MapConversions.toThrowable("just a string, not a map", converter));
    }

    /**
     * Group: “MapConversions.toThrowable – from null”
     */
    @Test
    void fromNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(null, converter));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception instance"));
    }

    /**
     * Group: “MapConversions.toThrowable – class not a Throwable subclass”
     */
    @Test
    void classNotThrowableSubclass() {
        Map<String, Object> source = map(String.class.getName(), "irrelevant", null, null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(source, converter));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception instance"));
    }

    /**
     * Group: “MapConversions.toThrowable – cause class not a Throwable subclass”
     */
    @Test
    void causeClassNotThrowableSubclass() {
        Map<String, Object> source = map(MyException.class.getName(), "outer", Integer.class.getName(), "ignored");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(source, converter));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception instance"));
    }

    /**
     * Group: “MapConversions.toThrowable – class name empty string”
     */
    @Test
    void emptyClassName() {
        Map<String, Object> source = map("", "msg", null, null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(source, converter));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception instance"));
    }

    /**
     * Group: “MapConversions.toThrowable – cause constructor throws exception”
     */
    @Test
    void causeConstructorThrowsException() {
        Map<String, Object> source = map(MyException.class.getName(), "outer", CauseThrowsException.class.getName(), "inner");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(source, converter));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception instance"));
    }

    /**
     * Group: “MapConversions.toThrowable – exception constructor throws exception”
     */
    @Test
    void exceptionConstructorThrowsException() {
        Map<String, Object> source = map(ExceptionThrowsException.class.getName(), "outer", null, null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toThrowable(source, converter));
        assertTrue(ex.getMessage().contains("Unable to reconstruct exception instance"));
    }
}