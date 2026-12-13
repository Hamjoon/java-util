package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.ThrowableConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ThrowableConversionsTest {

    // Helper to create a minimal Converter instance – the method under test does not use it.
    private Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toMap_WithSimpleException_NoCause() {
        Exception e = new Exception("simple message");
        Map<String, Object> result = ThrowableConversions.toMap(e, createConverter());

        // Verify basic entries
        assertEquals(e.getClass().getName(), result.get(MapConversions.CLASS));
        assertEquals("simple message", result.get(MapConversions.MESSAGE));

        // No cause related entries should be present
        assertFalse(result.containsKey(MapConversions.CAUSE));
        assertFalse(result.containsKey(MapConversions.CAUSE_MESSAGE));

        // The concrete map implementation should be CompactLinkedMap
        assertTrue(result instanceof CompactLinkedMap);
    }

    @Test
    public void toMap_WithException_NullMessage_NoCause() {
        Exception e = new Exception((String) null);
        Map<String, Object> result = ThrowableConversions.toMap(e, createConverter());

        assertEquals(e.getClass().getName(), result.get(MapConversions.CLASS));
        assertNull(result.get(MapConversions.MESSAGE));

        assertFalse(result.containsKey(MapConversions.CAUSE));
        assertFalse(result.containsKey(MapConversions.CAUSE_MESSAGE));
    }

    @Test
    public void toMap_WithExceptionHavingCause() {
        Exception cause = new IllegalArgumentException("inner cause");
        Exception top = new RuntimeException("top level", cause);

        Map<String, Object> result = ThrowableConversions.toMap(top, createConverter());

        // Top‑level data
        assertEquals(RuntimeException.class.getName(), result.get(MapConversions.CLASS));
        assertEquals("top level", result.get(MapConversions.MESSAGE));

        // Cause data
        assertEquals(IllegalArgumentException.class.getName(), result.get(MapConversions.CAUSE));
        assertEquals("inner cause", result.get(MapConversions.CAUSE_MESSAGE));
    }

    @Test
    public void toMap_WithCauseHavingNullMessage() {
        Exception cause = new NullPointerException(); // message == null
        Exception top = new Exception("wrapper", cause);

        Map<String, Object> result = ThrowableConversions.toMap(top, createConverter());

        assertEquals(Exception.class.getName(), result.get(MapConversions.CLASS));
        assertEquals("wrapper", result.get(MapConversions.MESSAGE));

        assertEquals(NullPointerException.class.getName(), result.get(MapConversions.CAUSE));
        assertNull(result.get(MapConversions.CAUSE_MESSAGE));
    }

    @Test(expected = NullPointerException.class)
    public void toMap_NullThrowable_ThrowsNPE() {
        ThrowableConversions.toMap(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toMap_NonThrowableObject_ThrowsClassCastException() {
        // Passing a String forces the internal cast to fail
        ThrowableConversions.toMap("I am not a Throwable", createConverter());
    }
}
