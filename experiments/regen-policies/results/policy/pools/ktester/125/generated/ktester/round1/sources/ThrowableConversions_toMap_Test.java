package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
// retained from the template
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ThrowableConversions_toMap_Test {

    /**
     * Shared Converter instance for all tests
     */
    private static Converter converter;

    /**
     * Simple checked exception used to verify handling of user‑defined subclasses.
     */
    static class MyCheckedException extends Exception {

        MyCheckedException(String msg) {
            super(msg);
        }
    }

    /**
     * Overrides {@code getCause()} to throw an IllegalStateException.
     */
    static class BadCauseException extends Exception {

        @Override
        public Throwable getCause() {
            throw new IllegalStateException("broken cause");
        }
    }

    /**
     * Overrides {@code getMessage()} to throw a RuntimeException.
     */
    static class BadMessageException extends Exception {

        @Override
        public String getMessage() {
            throw new RuntimeException("broken message");
        }
    }

    /**
     * Overrides both {@code getMessage()} and {@code getCause()} to throw RuntimeExceptions.
     */
    static class BadBothException extends Exception {

        @Override
        public String getMessage() {
            throw new RuntimeException("broken message");
        }

        @Override
        public Throwable getCause() {
            throw new RuntimeException("broken cause");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Converter needs a ConverterOptions instance – the default options are sufficient for this test.
        // Since ConverterOptions is abstract we create an anonymous subclass instance.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference
        converter = null;
    }

    private static Stream<Arguments> withoutCauseProvider() {
        return Stream.of(// Exception with a non‑null message
        Arguments.of(new Exception("error"), Map.of(CLASS, Exception.class.getName(), MESSAGE, "error")), // RuntimeException with a null message
        Arguments.of(new RuntimeException((String) null), Map.of(CLASS, RuntimeException.class.getName(), MESSAGE, null)), // Error subclass without a cause
        Arguments.of(new Error("fatal"), Map.of(CLASS, Error.class.getName(), MESSAGE, "fatal")), // Exception with an empty string message
        Arguments.of(new Exception(""), Map.of(CLASS, Exception.class.getName(), MESSAGE, "")));
    }

    private static Stream<Arguments> withCauseProvider() {
        return Stream.of(// Exception with a non‑null cause and both messages set
        Arguments.of(new Exception("top", new IllegalArgumentException("cause")), Map.of(CLASS, Exception.class.getName(), MESSAGE, "top", CAUSE, IllegalArgumentException.class.getName(), CAUSE_MESSAGE, "cause")), // Exception with null message and cause with null message
        Arguments.of(new Exception(null, new NullPointerException()), Map.of(CLASS, Exception.class.getName(), MESSAGE, null, CAUSE, NullPointerException.class.getName(), CAUSE_MESSAGE, null)), // Checked IOException with a FileNotFoundException cause
        Arguments.of(new IOException("io error", new FileNotFoundException("missing file")), Map.of(CLASS, IOException.class.getName(), MESSAGE, "io error", CAUSE, FileNotFoundException.class.getName(), CAUSE_MESSAGE, "missing file")), // Cause with empty message
        Arguments.of(new Exception("top", new IllegalArgumentException("")), Map.of(CLASS, Exception.class.getName(), MESSAGE, "top", CAUSE, IllegalArgumentException.class.getName(), CAUSE_MESSAGE, "")), // Nested cause chain – only the immediate cause should be recorded
        Arguments.of(new Exception("level1", new RuntimeException("level2", new IllegalStateException("root"))), Map.of(CLASS, Exception.class.getName(), MESSAGE, "level1", CAUSE, RuntimeException.class.getName(), CAUSE_MESSAGE, "level2")));
    }

    @Test
    void toMap_withoutCause() {
        // Arrange – an exception that has no cause
        IllegalArgumentException exception = new IllegalArgumentException("illegal argument");
        // Act
        Map<String, Object> result = ThrowableConversions.toMap(exception, converter);
        // Assert – basic fields are present, cause‑related fields are absent
        assertEquals(IllegalArgumentException.class.getName(), result.get(CLASS), "Class name should be stored");
        assertEquals("illegal argument", result.get(MESSAGE), "Message should be stored");
        assertFalse(result.containsKey(CAUSE), "Map must not contain CAUSE when there is none");
        assertFalse(result.containsKey(CAUSE_MESSAGE), "Map must not contain CAUSE_MESSAGE when there is none");
        // The map should contain exactly two entries
        assertEquals(2, result.size(), "Map size should be 2 when no cause is present");
    }

    @Test
    void toMap_withCause() {
        // Arrange – an exception that wraps another exception
        NullPointerException cause = new NullPointerException("null pointer");
        RuntimeException wrapper = new RuntimeException("wrapper", cause);
        // Act
        Map<String, Object> result = ThrowableConversions.toMap(wrapper, converter);
        // Assert – all expected keys are present with correct values
        assertEquals(RuntimeException.class.getName(), result.get(CLASS), "Wrapper class name should be stored");
        assertEquals("wrapper", result.get(MESSAGE), "Wrapper message should be stored");
        assertEquals(NullPointerException.class.getName(), result.get(CAUSE), "Cause class name should be stored");
        assertEquals("null pointer", result.get(CAUSE_MESSAGE), "Cause message should be stored");
        // The map should contain exactly four entries
        assertEquals(4, result.size(), "Map size should be 4 when a cause is present");
    }

    @ParameterizedTest(name = "[{index}] Throwable without cause: {0}")
    @MethodSource("withoutCauseProvider")
    void toMap_withoutCause_Various(Throwable throwable, Map<String, Object> expected) {
        // Act
        Map<String, Object> result = ThrowableConversions.toMap(throwable, null);
        // Assert – all expected entries are present and no extra keys exist
        assertEquals(expected.size(), result.size(), "Result map should contain exactly the expected number of entries");
        expected.forEach((k, v) -> assertEquals(v, result.get(k), () -> "Value for key '" + k + "' does not match"));
        // Ensure CAUSE related keys are absent when not expected
        if (!expected.containsKey(CAUSE)) {
            assertFalse(result.containsKey(CAUSE), "CAUSE key must be absent");
            assertFalse(result.containsKey(CAUSE_MESSAGE), "CAUSE_MESSAGE key must be absent");
        }
    }

    @ParameterizedTest(name = "[{index}] Throwable with cause: {0}")
    @MethodSource("withCauseProvider")
    void toMap_withCause_Various(Throwable throwable, Map<String, Object> expected) {
        // Act
        Map<String, Object> result = ThrowableConversions.toMap(throwable, null);
        // Assert – map must contain exactly the expected entries
        assertEquals(expected.size(), result.size(), "Result map should contain exactly the expected number of entries");
        expected.forEach((k, v) -> assertEquals(v, result.get(k), () -> "Value for key '" + k + "' does not match"));
    }

    @Test
    void toMap_nullThrowable_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ThrowableConversions.toMap(null, null), "Passing null should result in NullPointerException");
    }

    @Test
    void toMap_nonThrowableInput_throwsClassCastException() {
        Object notThrowable = new Object();
        assertThrows(ClassCastException.class, () -> ThrowableConversions.toMap(notThrowable, null), "Non‑Throwable input must cause ClassCastException");
    }

    @Test
    void toMap_customThrowableSubclass() {
        // Arrange
        MyCheckedException custom = new MyCheckedException("custom");
        // Act
        Map<String, Object> result = ThrowableConversions.toMap(custom, null);
        // Assert
        assertEquals(MyCheckedException.class.getName(), result.get(CLASS));
        assertEquals("custom", result.get(MESSAGE));
        assertEquals(2, result.size(), "Only CLASS and MESSAGE should be present");
    }

    @Test
    void toMap_throwableWithBadCause_throwsIllegalStateException() {
        BadCauseException bad = new BadCauseException();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ThrowableConversions.toMap(bad, null), "BadCauseException should propagate IllegalStateException from getCause()");
        assertEquals("broken cause", ex.getMessage());
    }

    @Test
    void toMap_throwableWithBadMessage_throwsRuntimeException() {
        BadMessageException bad = new BadMessageException();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ThrowableConversions.toMap(bad, null), "BadMessageException should propagate RuntimeException from getMessage()");
        assertEquals("broken message", ex.getMessage());
    }

    @Test
    void toMap_throwableWithBadBoth_throwsRuntimeExceptionFromMessageFirst() {
        BadBothException bad = new BadBothException();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ThrowableConversions.toMap(bad, null), "BadBothException should propagate RuntimeException from getMessage() before getCause()");
        assertEquals("broken message", ex.getMessage());
    }
}
