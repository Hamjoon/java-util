package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.NullSentinel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractConcurrentNullSafeMap_containsValue_8_SBTest {

    @Test
    public void testContainsValue() throws Exception {
        // Create a concrete instance of the abstract class (anonymous subclass)
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>() {};

        // Mock the internal map that the abstract class delegates to
        @SuppressWarnings("unchecked")
        Map<String, Object> internalMock = (Map<String, Object>) mock(Map.class);

        // Inject the mock into the private/protected field 'internalMap' via reflection
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, internalMock);

        // Define behaviour for the mock:
        // - When checking for the sentinel (null value) return true
        // - When checking for a regular value return false
        when(internalMock.containsValue(NullSentinel.NULL_VALUE)).thenReturn(true);
        when(internalMock.containsValue("regular")).thenReturn(false);

        // ---- Test null value handling ----
        boolean containsNull = map.containsValue(null);
        assertTrue("containsValue(null) should delegate to internalMap.containsValue(NullSentinel.NULL_VALUE) and return true",
                containsNull);
        // Verify that the internal map was queried with the sentinel
        verify(internalMock, times(1)).containsValue(NullSentinel.NULL_VALUE);

        // ---- Test non‑null value handling ----
        boolean containsRegular = map.containsValue("regular");
        assertFalse("containsValue(non‑null) should delegate to internalMap.containsValue(value) and return false",
                containsRegular);
        // Verify that the internal map was queried with the actual value
        verify(internalMock, times(1)).containsValue("regular");
    }
}
