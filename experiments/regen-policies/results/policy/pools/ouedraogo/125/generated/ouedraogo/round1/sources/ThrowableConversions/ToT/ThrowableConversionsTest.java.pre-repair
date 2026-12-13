package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.CLASS;
import static com.cedarsoftware.util.convert.MapConversions.CAUSE;
import static com.cedarsoftware.util.convert.MapConversions.CAUSE_MESSAGE;
import static com.cedarsoftware.util.convert.MapConversions.MESSAGE;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ThrowableConversionsTest {

    /**
     * Typical case – an exception with a non‑null message and no cause.
     * The resulting map must contain CLASS and MESSAGE entries and must **not**
     * contain CAUSE or CAUSE_MESSAGE.
     */
    @Test
    public void testToMap_WithMessage_NoCause() {
        // Arrange
        IllegalArgumentException ex = new IllegalArgumentException("invalid argument");
        // Converter is not used by the method, a null reference is sufficient.
        Converter converter = null;

        // Act
        Map<String, Object> result = ThrowableConversions.toMap(ex, converter);

        // Assert
        assertThat(result, is(notNullValue()));
        // The map is a CompactMap – we can safely cast to check its concrete type if desired.
        assertTrue(result instanceof CompactMap);
        // Verify mandatory entries
        assertEquals(IllegalArgumentException.class.getName(), result.get(CLASS));
        assertEquals("invalid argument", result.get(MESSAGE));
        // Verify that optional entries are absent
        assertFalse(result.containsKey(CAUSE));
        assertFalse(result.containsKey(CAUSE_MESSAGE));
    }

    /**
     * Edge case – an exception whose message is {@code null} but has a cause.
     * Both the cause class and cause message must be present; the top‑level
     * MESSAGE entry should be {@code null}.
     */
    @Test
    public void testToMap_NullMessage_WithCause() {
        // Arrange
        NullPointerException cause = new NullPointerException("inner null");
        RuntimeException ex = new RuntimeException(null, cause);

        // Act
        Map<String, Object> result = ThrowableConversions.toMap(ex, null);

        // Assert
        assertThat(result, is(notNullValue()));
        assertEquals(RuntimeException.class.getName(), result.get(CLASS));
        // Message from the outer exception is null
        assertTrue(result.containsKey(MESSAGE));
        assertNull(result.get(MESSAGE));

        // Cause information must be present
        assertEquals(NullPointerException.class.getName(), result.get(CAUSE));
        assertEquals("inner null", result.get(CAUSE_MESSAGE));
    }

    /**
     * Error scenario – passing {@code null} as the source object.
     * The method casts the argument to {@code Throwable} and therefore
     * should throw a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testToMap_NullSource_ThrowsNPE() {
        // Act
        ThrowableConversions.toMap(null, null);
        // Expect NPE
    }

    /**
     * Error scenario – passing an object that is not a {@code Throwable}.
     * A {@link ClassCastException} is expected because of the unchecked cast.
     */
    @Test(expected = ClassCastException.class)
    public void testToMap_NonThrowableSource_ThrowsClassCastException() {
        // Arrange
        String notAThrowable = "I am not an exception";

        // Act
        ThrowableConversions.toMap(notAThrowable, null);
        // Expect ClassCastException
    }

    /**
     * Additional verification – the returned map preserves insertion order.
     * The builder is instructed to use insertion order; we check that the
     * iterator yields keys in the expected sequence.
     */
    @Test
    public void testToMap_InsertionOrderPreserved() {
        // Arrange
        Exception cause = new Exception("cause message");
        Exception ex = new Exception("outer message", cause);

        // Act
        Map<String, Object> map = ThrowableConversions.toMap(ex, null);

        // Assert – order should be CLASS, MESSAGE, CAUSE, CAUSE_MESSAGE
        String[] expectedOrder = new String[]{CLASS, MESSAGE, CAUSE, CAUSE_MESSAGE};
        int index = 0;
        for (String key : map.keySet()) {
            assertEquals("Key order mismatch at position " + index, expectedOrder[index], key);
            index++;
        }
        assertEquals("Unexpected number of keys", expectedOrder.length, map.size());
    }
}
