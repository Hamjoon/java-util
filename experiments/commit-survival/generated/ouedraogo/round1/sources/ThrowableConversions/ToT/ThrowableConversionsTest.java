package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.ThrowableConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.CAUSE;
import static com.cedarsoftware.util.convert.MapConversions.CAUSE_MESSAGE;
import static com.cedarsoftware.util.convert.MapConversions.CLASS;
import static com.cedarsoftware.util.convert.MapConversions.MESSAGE;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link ThrowableConversions}.
 *
 * The tests cover:
 * <ul>
 *   <li>Conversion of a simple {@link Exception} without a cause.</li>
 *   <li>Conversion of an {@link Exception} that has a cause.</li>
 *   <li>Handling of {@code null} messages on both the exception and its cause.</li>
 *   <li>Verification that the returned map is a {@link CompactLinkedMap}.</li>
 *   <li>Behaviour when a non‑{@link Throwable} instance is supplied (expected {@code ClassCastException}).</li>
 *   <li>That the {@link Converter} argument is ignored (null or a real instance works equally).</li>
 * </ul>
 */
public class ThrowableConversionsTest {

    /** Helper exception type to make the test data a little more realistic. */
    private static class MyException extends Exception {
        MyException(String message) {
            super(message);
        }

        MyException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Verify that a plain {@link Exception} (no cause) is converted to a map containing
     * only the class name and the exception message.
     */
    @Test
    public void testToMap_SimpleException_NoCause() {
        Exception ex = new Exception("simple error");
        // The converter argument is not used by the implementation; pass {@code null}
        Map<String, Object> result = ThrowableConversions.toMap(ex, null);

        // The concrete map implementation must be CompactLinkedMap
        assertTrue("Result map should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // Expected entries
        assertEquals("Class name must match", ex.getClass().getName(), result.get(CLASS));
        assertEquals("Message must match", ex.getMessage(), result.get(MESSAGE));

        // No cause information should be present
        assertFalse("Map must not contain CAUSE key", result.containsKey(CAUSE));
        assertFalse("Map must not contain CAUSE_MESSAGE key", result.containsKey(CAUSE_MESSAGE));
    }

    /**
     * Verify that an exception with a cause is converted correctly.
     * Both the cause's class name and its message must be present.
     */
    @Test
    public void testToMap_ExceptionWithCause() {
        IllegalArgumentException cause = new IllegalArgumentException("illegal argument");
        MyException ex = new MyException("wrapper exception", cause);

        // Pass a real Converter instance to prove the argument is ignored.
        Converter dummyConverter = new Converter(new ConverterOptions());
        Map<String, Object> result = ThrowableConversions.toMap(ex, dummyConverter);

        // Basic sanity checks
        assertTrue(result instanceof CompactLinkedMap);
        assertEquals(ex.getClass().getName(), result.get(CLASS));
        assertEquals(ex.getMessage(), result.get(MESSAGE));

        // Cause details
        assertEquals(cause.getClass().getName(), result.get(CAUSE));
        assertEquals(cause.getMessage(), result.get(CAUSE_MESSAGE));
    }

    /**
     * Verify handling of {@code null} messages on both the exception and its cause.
     * The map should contain the keys with {@code null} values where appropriate.
     */
    @Test
    public void testToMap_NullMessages() {
        NullPointerException cause = new NullPointerException(); // message == null
        MyException ex = new MyException(null, cause); // message == null

        Map<String, Object> result = ThrowableConversions.toMap(ex, null);

        assertTrue(result instanceof CompactLinkedMap);
        assertEquals(ex.getClass().getName(), result.get(CLASS));
        assertNull("Exception message should be null", result.get(MESSAGE));

        // Cause information must still be present even though its message is null
        assertEquals(cause.getClass().getName(), result.get(CAUSE));
        assertNull("Cause message should be null", result.get(CAUSE_MESSAGE));
    }

    /**
     * Confirm that passing an object that is not a {@link Throwable}
     * results in a {@link ClassCastException} as the method casts the argument.
     */
    @Test(expected = ClassCastException.class)
    public void testToMap_NonThrowableThrowsClassCastException() {
        String notAThrowable = "I am not a Throwable";
        // The method will attempt to cast the argument to Throwable and fail.
        ThrowableConversions.toMap(notAThrowable, null);
    }

    /**
     * Ensure that a {@code null} {@link Converter} does not cause a NPE.
     * The implementation does not use the converter, so any value (including null) is acceptable.
     */
    @Test
    public void testToMap_NullConverterIsAccepted() {
        Exception ex = new Exception("test");
        Map<String, Object> result = ThrowableConversions.toMap(ex, null);
        assertNotNull("Result map must not be null", result);
        assertEquals(ex.getClass().getName(), result.get(CLASS));
    }
}
