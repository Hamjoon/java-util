package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class ThrowableConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // ---------- Throwable with a cause ----------
        IllegalArgumentException cause = new IllegalArgumentException("bad argument");
        RuntimeException withCause = new RuntimeException("runtime error", cause);

        Map<String, Object> resultWithCause = ThrowableConversions.toMap(withCause, null);

        // verify class and message entries
        assertEquals(RuntimeException.class.getName(), resultWithCause.get(ThrowableConversions.CLASS));
        assertEquals("runtime error", resultWithCause.get(ThrowableConversions.MESSAGE));

        // verify cause information is present
        assertEquals(IllegalArgumentException.class.getName(),
                resultWithCause.get(ThrowableConversions.CAUSE));
        assertEquals("bad argument",
                resultWithCause.get(ThrowableConversions.CAUSE_MESSAGE));

        // only the four expected entries should be present
        assertEquals(4, resultWithCause.size());

        // ---------- Throwable without a cause ----------
        NullPointerException withoutCause = new NullPointerException("null pointer");

        Map<String, Object> resultWithoutCause = ThrowableConversions.toMap(withoutCause, null);

        // verify class and message entries
        assertEquals(NullPointerException.class.getName(),
                resultWithoutCause.get(ThrowableConversions.CLASS));
        assertEquals("null pointer",
                resultWithoutCause.get(ThrowableConversions.MESSAGE));

        // cause related keys must be absent
        assertFalse(resultWithoutCause.containsKey(ThrowableConversions.CAUSE));
        assertFalse(resultWithoutCause.containsKey(ThrowableConversions.CAUSE_MESSAGE));

        // only the two expected entries should be present
        assertEquals(2, resultWithoutCause.size());
    }
}
