package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static com.cedarsoftware.util.convert.MapConversions.*;

import java.util.Map;

/**
 * JUnit‑4 test suite for {@link ThrowableConversions}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal conversion of a {@link Throwable} without a cause.</li>
 *   <li>Conversion when a cause is present (including cause message handling).</li>
 *   <li>Edge cases such as null messages, null cause messages, null {@code from} argument,
 *       and passing a non‑Throwable object.</li>
 * </ul>
 *
 * The {@code Converter} argument of {@code ThrowableConversions.toMap} is not used
 * by the implementation, therefore the tests pass {@code null} for simplicity.
 */
public class ThrowableConversionsTest {

    /* ---------------------------------------------------------------------- */
    /*  Basic conversion – Throwable with no cause                             */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToMap_BasicThrowable_NoCause() {
        Exception ex = new Exception("simple message");

        Map<String, Object> map = ThrowableConversions.toMap(ex, null);

        // Verify mandatory fields
        assertEquals(ex.getClass().getName(), map.get(CLASS));
        assertEquals("simple message", map.get(MESSAGE));

        // No cause information should be present
        assertFalse("Map should not contain CAUSE key", map.containsKey(CAUSE));
        assertFalse("Map should not contain CAUSE_MESSAGE key", map.containsKey(CAUSE_MESSAGE));

        // Exactly two entries expected
        assertEquals(2, map.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  Conversion when a cause is present                                      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToMap_WithCause() {
        IllegalArgumentException cause = new IllegalArgumentException("cause msg");
        RuntimeException ex = new RuntimeException("main msg", cause);

        Map<String, Object> map = ThrowableConversions.toMap(ex, null);

        // Main throwable data
        assertEquals(RuntimeException.class.getName(), map.get(CLASS));
        assertEquals("main msg", map.get(MESSAGE));

        // Cause data
        assertEquals(IllegalArgumentException.class.getName(), map.get(CAUSE));
        assertEquals("cause msg", map.get(CAUSE_MESSAGE));

        // Four entries expected (class, message, cause class, cause message)
        assertEquals(4, map.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge case – Throwable with a null message                               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToMap_NullMessage() {
        Exception ex = new Exception((String) null);

        Map<String, Object> map = ThrowableConversions.toMap(ex, null);

        assertEquals(ex.getClass().getName(), map.get(CLASS));
        assertNull("MESSAGE should be null when throwable message is null", map.get(MESSAGE));
        assertEquals(2, map.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge case – Cause present but its message is null                        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToMap_CauseWithNullMessage() {
        Exception cause = new Exception((String) null);
        Exception ex = new Exception("outer", cause);

        Map<String, Object> map = ThrowableConversions.toMap(ex, null);

        // Main throwable data
        assertEquals(Exception.class.getName(), map.get(CLASS));
        assertEquals("outer", map.get(MESSAGE));

        // Cause data
        assertEquals(Exception.class.getName(), map.get(CAUSE));
        assertNull("CAUSE_MESSAGE should be null when cause message is null",
                map.get(CAUSE_MESSAGE));

        assertEquals(4, map.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  Error scenario – passing an object that is not a Throwable              */
    /* ---------------------------------------------------------------------- */
    @Test(expected = ClassCastException.class)
    public void testToMap_NonThrowableArgument_ThrowsClassCastException() {
        Object notAThrowable = new Object();
        ThrowableConversions.toMap(notAThrowable, null);
    }

    /* ---------------------------------------------------------------------- */
    /*  Error scenario – passing null as the source object                        */
    /* ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToMap_NullFromArgument_ThrowsNullPointerException() {
        ThrowableConversions.toMap(null, null);
    }
}
