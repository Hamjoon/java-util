package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class ThrowableConversions_toMap_1_SBTest {

    // Expected map keys used by ThrowableConversions.toMap
    private static final String KEY_CLASS = "class";
    private static final String KEY_MESSAGE = "message";
    private static final String KEY_CAUSE = "cause";
    private static final String KEY_CAUSE_MESSAGE = "causeMessage";

    @Test
    public void testToMap() {
        // ---------- Throwable with a cause ----------
        IllegalArgumentException cause = new IllegalArgumentException("bad argument");
        RuntimeException withCause = new RuntimeException("runtime error", cause);

        Map<String, Object> resultWithCause = ThrowableConversions.toMap(withCause, null);

        // verify class and message entries
        assertEquals(RuntimeException.class.getName(), resultWithCause.get(KEY_CLASS));
        assertEquals("runtime error", resultWithCause.get(KEY_MESSAGE));

        // verify cause information is present
        assertEquals(IllegalArgumentException.class.getName(),
                resultWithCause.get(KEY_CAUSE));
        assertEquals("bad argument",
                resultWithCause.get(KEY_CAUSE_MESSAGE));

        // only the four expected entries should be present
        assertEquals(4, resultWithCause.size());

        // ---------- Throwable without a cause ----------
        NullPointerException withoutCause = new NullPointerException("null pointer");

        Map<String, Object> resultWithoutCause = ThrowableConversions.toMap(withoutCause, null);

        // verify class and message entries
        assertEquals(NullPointerException.class.getName(),
                resultWithoutCause.get(KEY_CLASS));
        assertEquals("null pointer",
                resultWithoutCause.get(KEY_MESSAGE));

        // cause related keys must be absent
        assertFalse(resultWithoutCause.containsKey(KEY_CAUSE));
        assertFalse(resultWithoutCause.containsKey(KEY_CAUSE_MESSAGE));

        // only the two expected entries should be present
        assertEquals(2, resultWithoutCause.size());
    }
}
