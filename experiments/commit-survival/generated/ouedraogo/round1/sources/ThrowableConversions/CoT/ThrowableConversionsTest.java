package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.CLASS;
import static com.cedarsoftware.util.convert.MapConversions.MESSAGE;
import static com.cedarsoftware.util.convert.MapConversions.CAUSE;
import static com.cedarsoftware.util.convert.MapConversions.CAUSE_MESSAGE;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ThrowableConversionsTest {

    // Helper to create a minimal Converter instance (the method under test does not use it)
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    /**
     * Verify that a simple Throwable (no cause, non‑null message) is converted to a map
     * containing the expected keys and values.
     */
    @Test
    public void testToMapSimpleThrowable() {
        Exception ex = new Exception("simple message");
        Converter converter = createConverter();

        Map result = ThrowableConversions.toMap(ex, converter);

        // Result should be a CompactLinkedMap (or at least a Map)
        assertThat(result, instanceOf(CompactLinkedMap.class));

        // Expected entries
        assertEquals(ex.getClass().getName(), result.get(CLASS));
        assertEquals("simple message", result.get(MESSAGE));

        // No cause related entries
        assertFalse(result.containsKey(CAUSE));
        assertFalse(result.containsKey(CAUSE_MESSAGE));
    }

    /**
     * Verify that when the Throwable has a cause, the cause class name and cause message
     * are added to the map.
     */
    @Test
    public void testToMapWithCause() {
        IllegalArgumentException cause = new IllegalArgumentException("inner cause");
        RuntimeException ex = new RuntimeException("outer message", cause);
        Converter converter = createConverter();

        Map result = ThrowableConversions.toMap(ex, converter);

        // Basic entries
        assertEquals(RuntimeException.class.getName(), result.get(CLASS));
        assertEquals("outer message", result.get(MESSAGE));

        // Cause entries
        assertEquals(IllegalArgumentException.class.getName(), result.get(CAUSE));
        assertEquals("inner cause", result.get(CAUSE_MESSAGE));
    }

    /**
     * Verify that a Throwable with a null message is handled correctly (null is stored).
     */
    @Test
    public void testToMapNullMessage() {
        Exception ex = new Exception((String) null);
        Converter converter = createConverter();

        Map result = ThrowableConversions.toMap(ex, converter);

        assertEquals(ex.getClass().getName(), result.get(CLASS));
        assertNull(result.get(MESSAGE));
    }

    /**
     * Verify that passing a null Converter does not cause a NullPointerException
     * because the method does not use the converter argument.
     */
    @Test
    public void testToMapNullConverter() {
        Exception ex = new Exception("msg");
        // converter is null on purpose
        Map result = ThrowableConversions.toMap(ex, null);

        assertEquals(ex.getClass().getName(), result.get(CLASS));
        assertEquals("msg", result.get(MESSAGE));
    }

    /**
     * Verify that passing a null 'from' argument results in a ClassCastException
     * (the method casts the argument to Throwable without a null check).
     */
    @Test(expected = ClassCastException.class)
    public void testToMapNullFromThrowsClassCastException() {
        ThrowableConversions.toMap(null, createConverter());
    }

    /**
     * Verify that passing an object that is not a Throwable results in a ClassCastException.
     */
    @Test(expected = ClassCastException.class)
    public void testToMapInvalidFromThrowsClassCastException() {
        String notAThrowable = "I am not a throwable";
        ThrowableConversions.toMap(notAThrowable, createConverter());
    }

    /**
     * Verify that the returned map is mutable and modifications do not affect the original throwable.
     */
    @Test
    public void testReturnedMapIsMutable() {
        Exception ex = new Exception("test");
        Converter converter = createConverter();

        Map result = ThrowableConversions.toMap(ex, converter);
        int originalSize = result.size();

        // Modify the map
        result.put("extraKey", "extraValue");

        assertEquals(originalSize + 1, result.size());
        assertEquals("extraValue", result.get("extraKey"));
    }
}
