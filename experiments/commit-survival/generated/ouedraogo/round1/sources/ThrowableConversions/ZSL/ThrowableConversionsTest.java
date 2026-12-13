package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.util.Iterator;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.CAUSE;
import static com.cedarsoftware.util.convert.MapConversions.CAUSE_MESSAGE;
import static com.cedarsoftware.util.convert.MapConversions.CLASS;
import static com.cedarsoftware.util.convert.MapConversions.MESSAGE;
import static org.junit.Assert.*;

public class ThrowableConversionsTest {

    /** Helper method to create a generic Converter – the implementation is not used by ThrowableConversions. */
    private static Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor according to the supplied API.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapWithoutCause() {
        Exception ex = new Exception("simple message");
        Map<String, Object> map = ThrowableConversions.toMap(ex, createConverter());

        // Verify map type
        assertTrue("Result should be a CompactLinkedMap", map instanceof CompactLinkedMap);

        // Required entries
        assertEquals(Exception.class.getName(), map.get(CLASS));
        assertEquals("simple message", map.get(MESSAGE));

        // No cause information should be present
        assertFalse("Map should not contain CAUSE key", map.containsKey(CAUSE));
        assertFalse("Map should not contain CAUSE_MESSAGE key", map.containsKey(CAUSE_MESSAGE));
    }

    @Test
    public void testToMapWithCause() {
        IllegalArgumentException cause = new IllegalArgumentException("cause details");
        Exception ex = new Exception("top level", cause);

        Map<String, Object> map = ThrowableConversions.toMap(ex, createConverter());

        // Verify required entries
        assertEquals(Exception.class.getName(), map.get(CLASS));
        assertEquals("top level", map.get(MESSAGE));

        // Verify cause entries
        assertEquals(IllegalArgumentException.class.getName(), map.get(CAUSE));
        assertEquals("cause details", map.get(CAUSE_MESSAGE));
    }

    @Test
    public void testToMapWithNullMessageAndNullCauseMessage() {
        // Cause with null message
        RuntimeException cause = new RuntimeException((String) null);
        // Exception with null message and a cause that also has null message
        Exception ex = new Exception(null, cause);

        Map<String, Object> map = ThrowableConversions.toMap(ex, createConverter());

        // Message fields should be null
        assertNull("MESSAGE should be null", map.get(MESSAGE));
        assertNull("CAUSE_MESSAGE should be null", map.get(CAUSE_MESSAGE));

        // Class names must still be present
        assertEquals(Exception.class.getName(), map.get(CLASS));
        assertEquals(RuntimeException.class.getName(), map.get(CAUSE));
    }

    @Test(expected = ClassCastException.class)
    public void testToMapInvalidInputThrowsClassCastException() {
        // Pass a non‑Throwable object; the method casts without checking.
        String notAThrowable = "I am not an exception";
        ThrowableConversions.toMap(notAThrowable, createConverter());
    }

    @Test
    public void testReturnedMapIsMutable() {
        Exception ex = new Exception("mutable test");
        Map<String, Object> map = ThrowableConversions.toMap(ex, createConverter());

        // The map should allow put/remove operations
        map.put("extraKey", 12345);
        assertEquals(12345, map.get("extraKey"));

        map.remove(MESSAGE);
        assertFalse("MESSAGE key should have been removed", map.containsKey(MESSAGE));
    }

    @Test
    public void testInsertionOrderPreserved() {
        IllegalStateException cause = new IllegalStateException("state broken");
        Exception ex = new Exception("outer", cause);

        Map<String, Object> map = ThrowableConversions.toMap(ex, createConverter());

        // Expected order based on the implementation: CLASS, MESSAGE, CAUSE, CAUSE_MESSAGE
        String[] expectedOrder = {CLASS, MESSAGE, CAUSE, CAUSE_MESSAGE};

        Iterator<String> keyIter = map.keySet().iterator();
        int index = 0;
        while (keyIter.hasNext() && index < expectedOrder.length) {
            assertEquals("Key order mismatch at position " + index,
                    expectedOrder[index], keyIter.next());
            index++;
        }
        assertEquals("All expected keys should have been iterated", expectedOrder.length, index);
    }

    /** Custom exception subclass to ensure class name handling works for non‑standard types. */
    private static class MyCustomException extends Exception {
        MyCustomException(String msg) { super(msg); }
    }

    @Test
    public void testCustomExceptionClassName() {
        MyCustomException custom = new MyCustomException("custom message");
        Map<String, Object> map = ThrowableConversions.toMap(custom, createConverter());

        assertEquals(MyCustomException.class.getName(), map.get(CLASS));
        assertEquals("custom message", map.get(MESSAGE));
    }

    @Test
    public void testConverterParameterMayBeNull() {
        Exception ex = new Exception("null converter test");
        // The converter argument is not used; passing null should not cause NPE.
        Map<String, Object> map = ThrowableConversions.toMap(ex, null);
        assertEquals(Exception.class.getName(), map.get(CLASS));
        assertEquals("null converter test", map.get(MESSAGE));
    }
}
