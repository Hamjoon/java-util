package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class MapConversions_toThrowable_40_SBTest {

    @Test
    public void testToThrowable() {
        // ----- Test with a cause -------------------------------------------------
        CompactLinkedMap<String, Object> mapWithCause = new CompactLinkedMap<>();
        mapWithCause.put(MapConversions.CLASS, IllegalArgumentException.class.getName());
        mapWithCause.put(MapConversions.MESSAGE, "main exception message");
        mapWithCause.put(MapConversions.CAUSE, RuntimeException.class.getName());
        mapWithCause.put(MapConversions.CAUSE_MESSAGE, "underlying cause message");

        Throwable resultWithCause = MapConversions.toThrowable(mapWithCause, null);

        assertTrue("Result should be an IllegalArgumentException", resultWithCause instanceof IllegalArgumentException);
        assertEquals("main exception message", resultWithCause.getMessage());

        Throwable cause = resultWithCause.getCause();
        assertNotNull("Cause should not be null", cause);
        assertTrue("Cause should be a RuntimeException", cause instanceof RuntimeException);
        assertEquals("underlying cause message", cause.getMessage());

        // ----- Test without a cause -----------------------------------------------
        CompactLinkedMap<String, Object> mapWithoutCause = new CompactLinkedMap<>();
        mapWithoutCause.put(MapConversions.CLASS, IllegalArgumentException.class.getName());
        mapWithoutCause.put(MapConversions.MESSAGE, "exception without cause");
        // No CAUSE or CAUSE_MESSAGE entries

        Throwable resultWithoutCause = MapConversions.toThrowable(mapWithoutCause, null);

        assertTrue("Result should be an IllegalArgumentException", resultWithoutCause instanceof IllegalArgumentException);
        assertEquals("exception without cause", resultWithoutCause.getMessage());
        assertNull("Cause should be null when not provided", resultWithoutCause.getCause());
    }
}
