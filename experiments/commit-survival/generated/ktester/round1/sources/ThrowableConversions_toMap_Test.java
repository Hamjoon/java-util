package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ThrowableConversions_toMap_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    // Custom exception defined for the test (simulating a user‑defined subclass)
    static class MyException extends Exception {

        MyException(String msg) {
            super(msg);
        }
    }

    @Test
    void toMap_withoutCause_returnsClassAndMessageOnly() {
        // GIVEN
        String message = "simple error";
        Exception ex = new Exception(message);
        // WHEN
        Map<String, Object> result = ThrowableConversions.toMap(ex, mockConverter);
        // THEN
        assertNotNull(result, "Result map should not be null");
        assertEquals(2, result.size(), "Map should contain exactly two entries when no cause is present");
        assertEquals(ex.getClass().getName(), result.get(CLASS), "Class name should be recorded");
        assertEquals(message, result.get(MESSAGE), "Message should be recorded");
        assertFalse(result.containsKey(CAUSE), "Cause key must not be present");
        assertFalse(result.containsKey(CAUSE_MESSAGE), "Cause message key must not be present");
    }

    @Test
    void toMap_withCause_includesCauseInformation() {
        // GIVEN
        String causeMessage = "root cause";
        IllegalArgumentException cause = new IllegalArgumentException(causeMessage);
        RuntimeException wrapper = new RuntimeException("wrapper message", cause);
        // WHEN
        Map<String, Object> result = ThrowableConversions.toMap(wrapper, mockConverter);
        // THEN
        assertNotNull(result, "Result map should not be null");
        // Expect four entries: CLASS, MESSAGE, CAUSE, CAUSE_MESSAGE
        assertEquals(4, result.size(), "Map should contain four entries when a cause is present");
        assertEquals(wrapper.getClass().getName(), result.get(CLASS), "Wrapper class name should be recorded");
        assertEquals(wrapper.getMessage(), result.get(MESSAGE), "Wrapper message should be recorded");
        assertEquals(cause.getClass().getName(), result.get(CAUSE), "Cause class name should be recorded");
        assertEquals(causeMessage, result.get(CAUSE_MESSAGE), "Cause message should be recorded");
    }

    @Test
    void toMap_nullThrowable_throwsNullPointerException() {
        // GIVEN
        Throwable from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ThrowableConversions.toMap(from, null), "Passing null as the 'from' argument should throw NullPointerException");
    }

    @Test
    void toMap_invalidType_throwsClassCastException() {
        // GIVEN
        Object notThrowable = new Object();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ThrowableConversions.toMap(notThrowable, null), "Passing a non‑Throwable should trigger a ClassCastException");
    }

    @Test
    void toMap_throwableWithNullMessage_mapsNullMessageOnly() {
        // GIVEN
        // message == null
        Exception ex = new Exception();
        // WHEN
        Map<String, Object> result = ThrowableConversions.toMap(ex, null);
        // THEN
        assertEquals(2, result.size(), "Map should contain CLASS and MESSAGE entries");
        assertEquals(ex.getClass().getName(), result.get(CLASS));
        assertNull(result.get(MESSAGE), "MESSAGE entry should be null when throwable message is null");
        assertFalse(result.containsKey(CAUSE));
        assertFalse(result.containsKey(CAUSE_MESSAGE));
    }

    @Test
    void toMap_causeWithNullMessage_includesNullCauseMessage() {
        // GIVEN
        // null message
        IllegalArgumentException cause = new IllegalArgumentException();
        RuntimeException wrapper = new RuntimeException("top level", cause);
        // WHEN
        Map<String, Object> result = ThrowableConversions.toMap(wrapper, null);
        // THEN
        assertEquals(4, result.size(), "Map should contain CLASS, MESSAGE, CAUSE and CAUSE_MESSAGE");
        assertEquals(wrapper.getClass().getName(), result.get(CLASS));
        assertEquals(wrapper.getMessage(), result.get(MESSAGE));
        assertEquals(cause.getClass().getName(), result.get(CAUSE));
        assertNull(result.get(CAUSE_MESSAGE), "CAUSE_MESSAGE should be null when cause's message is null");
    }

    @Test
    void toMap_customThrowableSubclass_recordsFullyQualifiedClassName() {
        // GIVEN
        MyException custom = new MyException("custom");
        // WHEN
        Map<String, Object> result = ThrowableConversions.toMap(custom, null);
        // THEN
        assertEquals(2, result.size());
        assertEquals(MyException.class.getName(), result.get(CLASS));
        assertEquals("custom", result.get(MESSAGE));
    }

    @Test
    void toMap_nonNullConverterArgument_isIgnored() {
        // GIVEN
        IllegalStateException ex = new IllegalStateException("state error");
        // WHEN
        Map<String, Object> result = ThrowableConversions.toMap(ex, mockConverter);
        // THEN
        assertEquals(2, result.size());
        assertEquals(ex.getClass().getName(), result.get(CLASS));
        assertEquals("state error", result.get(MESSAGE));
    }

    @Test
    void toMap_deeperCauseChain_recordsOnlyImmediateCause() {
        // GIVEN
        IllegalArgumentException root = new IllegalArgumentException("root cause");
        RuntimeException level2 = new RuntimeException("level2", root);
        Exception level1 = new Exception("level1", level2);
        // WHEN
        Map<String, Object> result = ThrowableConversions.toMap(level1, null);
        // THEN
        assertEquals(4, result.size(), "Only immediate cause should be recorded");
        assertEquals(Exception.class.getName(), result.get(CLASS));
        assertEquals("level1", result.get(MESSAGE));
        assertEquals(RuntimeException.class.getName(), result.get(CAUSE));
        assertEquals("level2", result.get(CAUSE_MESSAGE));
        // No entry for the deeper cause (root) – method does not traverse further
    }

    @Test
    void toMap_throwableWithGetMessageThrowingException_propagatesException() {
        // GIVEN
        Throwable badMessage = new Throwable() {

            @Override
            public String getMessage() {
                throw new IllegalStateException("Message failure");
            }
        };
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> ThrowableConversions.toMap(badMessage, null), "Exception from getMessage() should propagate");
        assertEquals("Message failure", thrown.getMessage());
    }

    @Test
    void toMap_throwableWithGetCauseThrowingException_propagatesException() {
        // GIVEN
        Throwable badCause = new Throwable() {

            @Override
            public synchronized Throwable getCause() {
                throw new RuntimeException("Cause failure");
            }
        };
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ThrowableConversions.toMap(badCause, null), "Exception from getCause() should propagate");
        assertEquals("Cause failure", thrown.getMessage());
    }
}
