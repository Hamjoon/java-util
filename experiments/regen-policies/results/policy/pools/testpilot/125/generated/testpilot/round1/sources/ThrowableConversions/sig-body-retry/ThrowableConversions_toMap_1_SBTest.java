package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ThrowableConversions_toMap_1_SBTest {

    // Expected map keys used by ThrowableConversions.toMap
    private static final String KEY_CLASS = "class";
    private static final String KEY_MESSAGE = "message";
    private static final String KEY_CAUSE = "cause";
    private static final String KEY_CAUSE_MESSAGE = "causeMessage";

    @Test
    public void testToMap() {
        // ---------- case 1: throwable with a cause ----------
        Exception cause = new Exception("inner cause message");
        RuntimeException withCause = new RuntimeException("outer message", cause);

        // use a mock Converter – the implementation does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);
        Map<String, Object> resultWithCause = ThrowableConversions.toMap(withCause, mockConverter);

        // verify all expected entries are present
        assertEquals(RuntimeException.class.getName(), resultWithCause.get(KEY_CLASS));
        assertEquals("outer message", resultWithCause.get(KEY_MESSAGE));
        assertEquals(Exception.class.getName(), resultWithCause.get(KEY_CAUSE));
        assertEquals("inner cause message", resultWithCause.get(KEY_CAUSE_MESSAGE));
        assertEquals(4, resultWithCause.size());

        // ---------- case 2: throwable without a cause ----------
        IllegalArgumentException withoutCause = new IllegalArgumentException("no cause here");

        Map<String, Object> resultWithoutCause = ThrowableConversions.toMap(withoutCause, null);

        // verify only class and message are present
        assertEquals(IllegalArgumentException.class.getName(), resultWithoutCause.get(KEY_CLASS));
        assertEquals("no cause here", resultWithoutCause.get(KEY_MESSAGE));
        assertFalse(resultWithoutCause.containsKey(KEY_CAUSE));
        assertFalse(resultWithoutCause.containsKey(KEY_CAUSE_MESSAGE));
        assertEquals(2, resultWithoutCause.size());
    }
}
