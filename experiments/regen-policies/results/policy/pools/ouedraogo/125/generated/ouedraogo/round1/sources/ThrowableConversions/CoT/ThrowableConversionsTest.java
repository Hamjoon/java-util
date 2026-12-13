package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.CAUSE;
import static com.cedarsoftware.util.convert.MapConversions.CAUSE_MESSAGE;
import static com.cedarsoftware.util.convert.MapConversions.CLASS;
import static com.cedarsoftware.util.convert.MapConversions.MESSAGE;
import static org.junit.Assert.*;

public class ThrowableConversionsTest {

    /** Helper to create a minimal Converter instance. */
    private static Converter newConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        return new Converter(new ConverterOptions());
    }

    /** 1. Basic conversion of a Throwable with only a message. */
    @Test
    public void testToMap_SimpleException() {
        Exception ex = new Exception("simple message");
        Map<String, Object> map = ThrowableConversions.toMap(ex, newConverter());

        assertNotNull("Resulting map must not be null", map);
        assertEquals("Class name must match", Exception.class.getName(), map.get(CLASS));
        assertEquals("Message must be stored", "simple message", map.get(MESSAGE));
        assertFalse("Cause key must not be present when there is no cause", map.containsKey(CAUSE));
        assertFalse("Cause message key must not be present when there is no cause", map.containsKey(CAUSE_MESSAGE));
    }

    /** 2. Conversion when the Throwable has a non‑null cause. */
    @Test
    public void testToMap_WithCause() {
        IllegalArgumentException cause = new IllegalArgumentException("inner cause");
        Exception ex = new Exception("outer message", cause);

        Map<String, Object> map = ThrowableConversions.toMap(ex, newConverter());

        assertEquals("Class name must match", Exception.class.getName(), map.get(CLASS));
        assertEquals("Message must be stored", "outer message", map.get(MESSAGE));

        // Cause information
        assertTrue("Cause class entry must be present", map.containsKey(CAUSE));
        assertTrue("Cause message entry must be present", map.containsKey(CAUSE_MESSAGE));
        assertEquals("Cause class name must be stored", IllegalArgumentException.class.getName(), map.get(CAUSE));
        assertEquals("Cause message must be stored", "inner cause", map.get(CAUSE_MESSAGE));
    }

    /** 3. Throwable with a null message and no cause. */
    @Test
    public void testToMap_NullMessage_NoCause() {
        Exception ex = new Exception((String) null); // message == null

        Map<String, Object> map = ThrowableConversions.toMap(ex, newConverter());

        assertEquals("Class name must match", Exception.class.getName(), map.get(CLASS));
        assertNull("Message should be null", map.get(MESSAGE));
        assertFalse("Cause key must not be present", map.containsKey(CAUSE));
        assertFalse("Cause message key must not be present", map.containsKey(CAUSE_MESSAGE));
    }

    /** 4. Throwable whose cause itself has a null message. */
    @Test
    public void testToMap_CauseWithNullMessage() {
        IllegalStateException cause = new IllegalStateException(); // message == null
        Exception ex = new Exception("outer", cause);

        Map<String, Object> map = ThrowableConversions.toMap(ex, newConverter());

        assertEquals("Class name must match", Exception.class.getName(), map.get(CLASS));
        assertEquals("Outer message must be stored", "outer", map.get(MESSAGE));

        assertTrue("Cause class entry must be present", map.containsKey(CAUSE));
        assertTrue("Cause message entry must be present", map.containsKey(CAUSE_MESSAGE));
        assertEquals("Cause class name must be stored", IllegalStateException.class.getName(), map.get(CAUSE));
        assertNull("Cause message should be null", map.get(CAUSE_MESSAGE));
    }

    /** 5. Passing a null Converter – the method does not use the converter, so it should still work. */
    @Test
    public void testToMap_NullConverter() {
        Exception ex = new Exception("msg");
        Map<String, Object> map = ThrowableConversions.toMap(ex, null);

        assertNotNull("Map must be created even when converter is null", map);
        assertEquals("Class name must match", Exception.class.getName(), map.get(CLASS));
        assertEquals("Message must be stored", "msg", map.get(MESSAGE));
        assertFalse("Cause key must not be present", map.containsKey(CAUSE));
    }

    /** 6. Supplying an object that is not a Throwable should result in a ClassCastException. */
    @Test(expected = ClassCastException.class)
    public void testToMap_InvalidFromObject() {
        String notAThrowable = "I am not a throwable";
        // This call must throw ClassCastException because of the cast inside toMap.
        ThrowableConversions.toMap(notAThrowable, newConverter());
    }

    /** 7. Verify that the returned map is an instance of CompactMap (the implementation used internally). */
    @Test
    public void testToMap_ReturnsCompactMapInstance() {
        Exception ex = new Exception("test");
        Map<String, Object> map = ThrowableConversions.toMap(ex, newConverter());

        assertTrue("Returned map should be an instance of CompactMap",
                map instanceof CompactMap);
    }
}
