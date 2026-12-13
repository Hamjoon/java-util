package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class MapConversions_toThrowable_40_SBTest {

    @Test
    public void testToThrowable() {
        // ----- Scenario 1: exception with a cause -----
        Map<String, Object> withCause = new CompactLinkedMap<>();
        withCause.put(MapConversions.CLASS, IllegalArgumentException.class.getName());
        withCause.put(MapConversions.MESSAGE, "top level");
        withCause.put(MapConversions.CAUSE, NullPointerException.class.getName());
        withCause.put(MapConversions.CAUSE_MESSAGE, "null cause");

        Throwable resultWithCause = MapConversions.toThrowable(withCause, null);

        assertTrue("Result should be an IllegalArgumentException",
                resultWithCause instanceof IllegalArgumentException);
        assertEquals("Message of the top‑level exception is incorrect",
                "top level", resultWithCause.getMessage());

        Throwable cause = resultWithCause.getCause();
        assertNotNull("Cause should not be null", cause);
        assertTrue("Cause should be a NullPointerException",
                cause instanceof NullPointerException);
        assertEquals("Message of the cause exception is incorrect",
                "null cause", cause.getMessage());

        // ----- Scenario 2: exception without a cause -----
        Map<String, Object> withoutCause = new CompactLinkedMap<>();
        withoutCause.put(MapConversions.CLASS, IllegalStateException.class.getName());
        withoutCause.put(MapConversions.MESSAGE, "no cause here");

        Throwable resultWithoutCause = MapConversions.toThrowable(withoutCause, null);

        assertTrue("Result should be an IllegalStateException",
                resultWithoutCause instanceof IllegalStateException);
        assertEquals("Message of the exception without cause is incorrect",
                "no cause here", resultWithoutCause.getMessage());
        assertNull("Cause should be null when not supplied", resultWithoutCause.getCause());
    }
}
