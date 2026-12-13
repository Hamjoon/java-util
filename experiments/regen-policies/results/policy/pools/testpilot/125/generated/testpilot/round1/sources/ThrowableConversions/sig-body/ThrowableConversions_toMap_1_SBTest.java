package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.ThrowableConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ThrowableConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // ---------- case 1: throwable with a cause ----------
        Exception cause = new Exception("inner cause message");
        RuntimeException withCause = new RuntimeException("outer message", cause);

        // use a mock Converter – the implementation does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);
        Map<String, Object> resultWithCause = ThrowableConversions.toMap(withCause, mockConverter);

        // verify all expected entries are present
        assertEquals(RuntimeException.class.getName(), resultWithCause.get(ThrowableConversions.CLASS));
        assertEquals("outer message", resultWithCause.get(ThrowableConversions.MESSAGE));
        assertEquals(Exception.class.getName(), resultWithCause.get(ThrowableConversions.CAUSE));
        assertEquals("inner cause message", resultWithCause.get(ThrowableConversions.CAUSE_MESSAGE));
        assertEquals(4, resultWithCause.size());

        // ---------- case 2: throwable without a cause ----------
        IllegalArgumentException withoutCause = new IllegalArgumentException("no cause here");

        Map<String, Object> resultWithoutCause = ThrowableConversions.toMap(withoutCause, null);

        // verify only class and message are present
        assertEquals(IllegalArgumentException.class.getName(), resultWithoutCause.get(ThrowableConversions.CLASS));
        assertEquals("no cause here", resultWithoutCause.get(ThrowableConversions.MESSAGE));
        assertFalse(resultWithoutCause.containsKey(ThrowableConversions.CAUSE));
        assertFalse(resultWithoutCause.containsKey(ThrowableConversions.CAUSE_MESSAGE));
        assertEquals(2, resultWithoutCause.size());
    }
}
