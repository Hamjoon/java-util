package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ThrowableConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.CLASS;
import static com.cedarsoftware.util.convert.MapConversions.MESSAGE;
import static com.cedarsoftware.util.convert.MapConversions.CAUSE;
import static com.cedarsoftware.util.convert.MapConversions.CAUSE_MESSAGE;
import static org.junit.Assert.*;

public class ThrowableConversionsTest {

    /** Helper to create a minimal Converter instance required by the API. */
    private static Converter newConverter() {
        // ConverterOptions has a public no‑arg constructor (per the public API).
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMap_WithCauseAndAllMessages() {
        IllegalArgumentException cause = new IllegalArgumentException("cause message");
        RuntimeException throwable = new RuntimeException("main message", cause);

        Map<String, Object> map = ThrowableConversions.toMap(throwable, newConverter());

        // Expect four entries: class, message, cause class, cause message
        assertEquals("Map should contain 4 entries", 4, map.size());
        assertEquals(RuntimeException.class.getName(), map.get(CLASS));
        assertEquals("main message", map.get(MESSAGE));
        assertEquals(IllegalArgumentException.class.getName(), map.get(CAUSE));
        assertEquals("cause message", map.get(CAUSE_MESSAGE));
    }

    @Test
    public void testToMap_WithoutCause() {
        NullPointerException throwable = new NullPointerException("no cause");

        Map<String, Object> map = ThrowableConversions.toMap(throwable, newConverter());

        // Only class and message should be present
        assertEquals("Map should contain 2 entries", 2, map.size());
        assertEquals(NullPointerException.class.getName(), map.get(CLASS));
        assertEquals("no cause", map.get(MESSAGE));
        assertFalse("Map should not contain CAUSE key", map.containsKey(CAUSE));
        assertFalse("Map should not contain CAUSE_MESSAGE key", map.containsKey(CAUSE_MESSAGE));
    }

    @Test
    public void testToMap_NullThrowableMessage() {
        RuntimeException throwable = new RuntimeException((String) null);

        Map<String, Object> map = ThrowableConversions.toMap(throwable, newConverter());

        assertEquals("Map should contain 2 entries", 2, map.size());
        assertEquals(RuntimeException.class.getName(), map.get(CLASS));
        assertNull("Message should be null", map.get(MESSAGE));
    }

    @Test
    public void testToMap_CauseWithNullMessage() {
        IllegalStateException cause = new IllegalStateException((String) null);
        RuntimeException throwable = new RuntimeException("outer message", cause);

        Map<String, Object> map = ThrowableConversions.toMap(throwable, newConverter());

        assertEquals("Map should contain 4 entries", 4, map.size());
        assertEquals(RuntimeException.class.getName(), map.get(CLASS));
        assertEquals("outer message", map.get(MESSAGE));
        assertEquals(IllegalStateException.class.getName(), map.get(CAUSE));
        assertNull("Cause message should be null", map.get(CAUSE_MESSAGE));
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_InvalidFromObject_ThrowsClassCastException() {
        // Passing a non‑Throwable should result in a ClassCastException
        String notAThrowable = "I am not a Throwable";
        ThrowableConversions.toMap(notAThrowable, newConverter());
    }
}
