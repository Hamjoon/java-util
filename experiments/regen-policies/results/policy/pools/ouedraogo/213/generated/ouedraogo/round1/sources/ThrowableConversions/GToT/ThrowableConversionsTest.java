package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;

/**
 * Tests for {@link ThrowableConversions}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic conversion of a Throwable with a cause</li>
 *   <li>conversion when the Throwable message is {@code null}</li>
 *   <li>conversion when the cause is {@code null}</li>
 *   <li>conversion when the cause’s message is {@code null}</li>
 *   <li>behaviour when {@code null} is supplied as the source object</li>
 *   <li>behaviour when a non‑Throwable source object is supplied</li>
 *   <li>behaviour when {@code null} is supplied as the {@link Converter}</li>
 * </ul>
 *
 * The {@link Converter} instance is created with a fresh {@link ConverterOptions}
 * because {@link ThrowableConversions#toMap(Object, Converter)} does not use the
 * converter at all – it merely needs a non‑null reference for the method signature.
 */
public class ThrowableConversionsTest {

    // ------------------------------------------------------------------------
    // Helper constants – the same keys that MapConversions defines.
    // These are duplicated here to keep the test independent of the actual
    // MapConversions implementation (the original class only exposes the
    // static final String fields).
    // ------------------------------------------------------------------------
    private static final String CLASS = "class";
    private static final String MESSAGE = "message";
    private static final String CAUSE = "cause";
    private static final String CAUSE_MESSAGE = "causeMessage";

    /** Small utility to create a {@link Converter} – the implementation does not matter for these tests. */
    private static Converter newConverter() {
        return new Converter(new ConverterOptions());
    }

    // ------------------------------------------------------------------------
    // 1. Normal case – Throwable with a non‑null message and a cause that also
    //    has a non‑null message.
    // ------------------------------------------------------------------------
    @Test
    public void testToMap_WithCauseAndMessages() {
        Exception cause = new IllegalArgumentException("illegal argument");
        RuntimeException ex = new RuntimeException("runtime problem", cause);

        Map<String, Object> map = ThrowableConversions.toMap(ex, newConverter());

        // Verify required keys
        assertThat(map, hasKey(CLASS));
        assertThat(map, hasKey(MESSAGE));
        assertThat(map, hasKey(CAUSE));
        assertThat(map, hasKey(CAUSE_MESSAGE));

        // Verify values
        assertEquals(RuntimeException.class.getName(), map.get(CLASS));
        assertEquals("runtime problem", map.get(MESSAGE));
        assertEquals(IllegalArgumentException.class.getName(), map.get(CAUSE));
        assertEquals("illegal argument", map.get(CAUSE_MESSAGE));
    }

    // ------------------------------------------------------------------------
    // 2. Throwable with a null message (but a non‑null cause).
    // ------------------------------------------------------------------------
    @Test
    public void testToMap_NullMessage() {
        Exception cause = new Exception("inner");
        Exception ex = new Exception(null, cause);

        Map<String, Object> map = ThrowableConversions.toMap(ex, newConverter());

        assertEquals(Exception.class.getName(), map.get(CLASS));
        assertNull(map.get(MESSAGE));               // original message is null
        assertEquals(Exception.class.getName(), map.get(CAUSE));
        assertEquals("inner", map.get(CAUSE_MESSAGE));
    }

    // ------------------------------------------------------------------------
    // 3. Throwable with a null cause (message present).
    // ------------------------------------------------------------------------
    @Test
    public void testToMap_NullCause() {
        Exception ex = new Exception("stand‑alone");

        Map<String, Object> map = ThrowableConversions.toMap(ex, newConverter());

        // Keys for cause should be absent
        assertThat(map, hasKey(CLASS));
        assertThat(map, hasKey(MESSAGE));
        assertFalse(map.containsKey(CAUSE));
        assertFalse(map.containsKey(CAUSE_MESSAGE));

        assertEquals(Exception.class.getName(), map.get(CLASS));
        assertEquals("stand‑alone", map.get(MESSAGE));
    }

    // ------------------------------------------------------------------------
    // 4. Throwable whose cause exists but its message is null.
    // ------------------------------------------------------------------------
    @Test
    public void testToMap_CauseWithNullMessage() {
        Exception cause = new Exception((String) null);
        Exception ex = new Exception("outer", cause);

        Map<String, Object> map = ThrowableConversions.toMap(ex, newConverter());

        assertEquals(Exception.class.getName(), map.get(CLASS));
        assertEquals("outer", map.get(MESSAGE));
        assertEquals(Exception.class.getName(), map.get(CAUSE));
        assertNull(map.get(CAUSE_MESSAGE));         // cause message is null
    }

    // ------------------------------------------------------------------------
    // 5. Source object is {@code null}. Expected: NullPointerException because
    //    the method immediately dereferences the casted value.
    // ------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToMap_NullSourceThrowsNPE() {
        ThrowableConversions.toMap(null, newConverter());
    }

    // ------------------------------------------------------------------------
    // 6. Source object is not a Throwable. Expected: ClassCastException.
    // ------------------------------------------------------------------------
    @Test(expected = ClassCastException.class)
    public void testToMap_NonThrowableSourceThrowsClassCastException() {
        Object notAThrowable = new Object();
        ThrowableConversions.toMap(notAThrowable, newConverter());
    }

    // ------------------------------------------------------------------------
    // 7. Converter argument is {@code null}. The method does not use the
    //    converter, so the conversion should still succeed.
    // ------------------------------------------------------------------------
    @Test
    public void testToMap_NullConverterIsIgnored() {
        Exception ex = new Exception("message");
        Map<String, Object> map = ThrowableConversions.toMap(ex, null);

        assertEquals(Exception.class.getName(), map.get(CLASS));
        assertEquals("message", map.get(MESSAGE));
        assertFalse(map.containsKey(CAUSE));
        assertFalse(map.containsKey(CAUSE_MESSAGE));
    }
}
