package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Iterator;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.CLASS;
import static com.cedarsoftware.util.convert.MapConversions.CAUSE;
import static com.cedarsoftware.util.convert.MapConversions.CAUSE_MESSAGE;
import static com.cedarsoftware.util.convert.MapConversions.MESSAGE;
import static org.junit.Assert.*;

public class ThrowableConversionsTest {

    /**
     * Helper to create a dummy {@link Converter}. The {@code toMap} implementation does not
     * use the converter, but the method signature requires it.
     */
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toMap_withoutCause_containsClassAndMessageOnly() {
        Exception ex = new Exception("top‑level message");
        Map<String, Object> map = ThrowableConversions.toMap(ex, dummyConverter());

        // basic content
        assertEquals("java.lang.Exception", map.get(CLASS));
        assertEquals("top‑level message", map.get(MESSAGE));

        // no cause information should be present
        assertFalse(map.containsKey(CAUSE));
        assertFalse(map.containsKey(CAUSE_MESSAGE));

        // map type should be a CompactMap (builder produces it)
        assertTrue(map instanceof CompactMap);
    }

    @Test
    public void toMap_withCause_includesCauseDetails() {
        IllegalArgumentException cause = new IllegalArgumentException("inner cause");
        Exception outer = new Exception("outer message", cause);

        Map<String, Object> map = ThrowableConversions.toMap(outer, dummyConverter());

        // outer exception data
        assertEquals("java.lang.Exception", map.get(CLASS));
        assertEquals("outer message", map.get(MESSAGE));

        // cause data
        assertEquals("java.lang.IllegalArgumentException", map.get(CAUSE));
        assertEquals("inner cause", map.get(CAUSE_MESSAGE));
    }

    @Test
    public void toMap_nullMessageAndNullCauseMessage_handledGracefully() {
        NullPointerException cause = new NullPointerException(); // message == null
        RuntimeException ex = new RuntimeException(null, cause); // outer message == null

        Map<String, Object> map = ThrowableConversions.toMap(ex, dummyConverter());

        assertEquals("java.lang.RuntimeException", map.get(CLASS));
        assertNull(map.get(MESSAGE));

        assertEquals("java.lang.NullPointerException", map.get(CAUSE));
        assertNull(map.get(CAUSE_MESSAGE));
    }

    @Test
    public void toMap_preservesInsertionOrder() {
        // The builder used in ThrowableConversions requests insertion order.
        // Verify that the iterator over the keys follows the order in which entries are put.
        Exception ex = new Exception("msg", new IllegalStateException("state"));
        Map<String, Object> map = ThrowableConversions.toMap(ex, dummyConverter());

        Iterator<String> it = map.keySet().iterator();

        assertEquals(CLASS, it.next());
        assertEquals(MESSAGE, it.next());
        assertEquals(CAUSE, it.next());
        assertEquals(CAUSE_MESSAGE, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void toMap_nullConverter_doesNotThrow() {
        Exception ex = new Exception("no‑converter");
        // The method never dereferences the converter, so passing null must be safe.
        Map<String, Object> map = ThrowableConversions.toMap(ex, null);
        assertEquals("java.lang.Exception", map.get(CLASS));
        assertEquals("no‑converter", map.get(MESSAGE));
    }

    @Test(expected = ClassCastException.class)
    public void toMap_nonThrowableArgument_throwsClassCastException() {
        // The method casts the first argument to Throwable without checking.
        String notAThrowable = "I am not an exception";
        ThrowableConversions.toMap(notAThrowable, dummyConverter());
    }
}
