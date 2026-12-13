package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ThrowableConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.*;

import static com.cedarsoftware.util.convert.MapConversions.*;
import static org.junit.Assert.*;

public class ThrowableConversionsTest {

    /**
     * Verify that a throwable without a cause produces a map containing only CLASS and MESSAGE
     * entries, in the insertion order defined by the implementation (LinkedHashMap).
     */
    @Test
    public void testToMapWithoutCause() {
        IllegalArgumentException ex = new IllegalArgumentException("bad argument");

        Map<String, Object> map = ThrowableConversions.toMap(ex, null);

        // Expected keys and values
        assertEquals("Map should contain exactly two entries", 2, map.size());
        assertEquals("Class name should be stored under CLASS key",
                IllegalArgumentException.class.getName(), map.get(CLASS));
        assertEquals("Message should be stored under MESSAGE key",
                "bad argument", map.get(MESSAGE));

        // Verify order of insertion (LinkedHashMap preserves order)
        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList(CLASS, MESSAGE), keys);
    }

    /**
     * Verify that a throwable with a non‑null cause adds CAUSE and CAUSE_MESSAGE entries,
     * and that the order of entries matches the implementation.
     */
    @Test
    public void testToMapWithCause() {
        NullPointerException cause = new NullPointerException("null pointer");
        RuntimeException ex = new RuntimeException("runtime failure", cause);

        Map<String, Object> map = ThrowableConversions.toMap(ex, null);

        assertEquals("Map should contain four entries", 4, map.size());

        // Primary exception information
        assertEquals(RuntimeException.class.getName(), map.get(CLASS));
        assertEquals("runtime failure", map.get(MESSAGE));

        // Cause information
        assertEquals(NullPointerException.class.getName(), map.get(CAUSE));
        assertEquals("null pointer", map.get(CAUSE_MESSAGE));

        // Verify insertion order
        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList(CLASS, MESSAGE, CAUSE, CAUSE_MESSAGE), keys);
    }

    /**
     * Verify handling of null messages for both the throwable and its cause.
     */
    @Test
    public void testToMapWithNullMessages() {
        Exception cause = new Exception();               // message == null
        Exception ex = new Exception(null, cause);       // message == null

        Map<String, Object> map = ThrowableConversions.toMap(ex, null);

        assertEquals(4, map.size());

        // Primary exception
        assertEquals(Exception.class.getName(), map.get(CLASS));
        assertNull("Primary message should be null", map.get(MESSAGE));

        // Cause
        assertEquals(Exception.class.getName(), map.get(CAUSE));
        assertNull("Cause message should be null", map.get(CAUSE_MESSAGE));
    }

    /**
     * Verify that providing a non‑null Converter instance does not influence the result.
     */
    @Test
    public void testToMapWithConverterArgument() {
        // Minimal, valid Converter instance (options can be empty)
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        IllegalStateException ex = new IllegalStateException("illegal state");

        Map<String, Object> map = ThrowableConversions.toMap(ex, converter);

        assertEquals(2, map.size());
        assertEquals(IllegalStateException.class.getName(), map.get(CLASS));
        assertEquals("illegal state", map.get(MESSAGE));
    }

    /**
     * Verify that a throwable whose cause is itself (cyclic cause) does not cause an infinite loop.
     * The method only inspects the immediate cause, so it should safely handle the cycle.
     */
    @Test
    public void testToMapWithCyclicCause() {
        Exception ex = new Exception("top level");
        // Introduce a cycle: set the cause to itself via reflection (allowed for test purposes)
        try {
            java.lang.reflect.Field causeField = Throwable.class.getDeclaredField("cause");
            causeField.setAccessible(true);
            causeField.set(ex, ex);
        } catch (Exception e) {
            fail("Failed to create cyclic cause for test: " + e);
        }

        Map<String, Object> map = ThrowableConversions.toMap(ex, null);

        // Even though the cause is the same instance, the method only checks for non‑null
        assertEquals(4, map.size());
        assertEquals(Exception.class.getName(), map.get(CLASS));
        assertEquals("top level", map.get(MESSAGE));
        assertEquals(Exception.class.getName(), map.get(CAUSE));
        assertEquals("top level", map.get(CAUSE_MESSAGE));
    }
}
