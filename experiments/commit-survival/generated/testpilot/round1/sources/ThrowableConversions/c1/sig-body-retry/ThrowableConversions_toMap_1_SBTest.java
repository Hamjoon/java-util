package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

public class ThrowableConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Exception with a cause
        IllegalArgumentException cause = new IllegalArgumentException("cause message");
        RuntimeException ex = new RuntimeException("main message", cause);

        Map result = ThrowableConversions.toMap(ex, null);

        assertEquals(RuntimeException.class.getName(), result.get("class"));
        assertEquals("main message", result.get("message"));
        assertEquals(IllegalArgumentException.class.getName(), result.get("cause"));
        assertEquals("cause message", result.get("causeMessage"));
        assertEquals(4, result.size());

        // Exception without a cause
        NullPointerException ex2 = new NullPointerException("no cause");
        Map result2 = ThrowableConversions.toMap(ex2, null);

        assertEquals(NullPointerException.class.getName(), result2.get("class"));
        assertEquals("no cause", result2.get("message"));
        assertFalse(result2.containsKey("cause"));
        assertFalse(result2.containsKey("causeMessage"));
        assertEquals(2, result2.size());
    }
}
