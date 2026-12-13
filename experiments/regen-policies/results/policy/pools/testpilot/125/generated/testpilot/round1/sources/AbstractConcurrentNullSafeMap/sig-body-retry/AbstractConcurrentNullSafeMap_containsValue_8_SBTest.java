package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractConcurrentNullSafeMap_containsValue_8_SBTest {

    @Test
    public void testContainsValue() throws Exception {
        // Create a concrete instance of the abstract class (anonymous subclass)
        // The abstract class requires a ConcurrentMap in its constructor.
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {};

        // Mock the internal map that the abstract class delegates to
        @SuppressWarnings("unchecked")
        Map<String, Object> internalMock = (Map<String, Object>) mock(Map.class);

        // Inject the mock into the private field 'internalMap' via reflection
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, internalMock);

        // ---- Test null value handling ----
        // For the null case we simply make the mock return true for any argument.
        when(internalMock.containsValue(any())).thenReturn(true);

        boolean containsNull = map.containsValue(null);
        assertTrue("containsValue(null) should delegate to internalMap.containsValue(sentinel) and return true",
                containsNull);

        // Capture the argument passed to internalMap.containsValue for the null case.
        ArgumentCaptor<Object> nullCaptor = ArgumentCaptor.forClass(Object.class);
        verify(internalMock, times(1)).containsValue(nullCaptor.capture());
        Object sentinelUsed = nullCaptor.getValue();
        assertNotNull("The sentinel object used for null values should not be null", sentinelUsed);
        // The sentinel should be a distinct object (not the original null or a regular value)
        assertNotEquals("The sentinel should not be equal to a regular string", "regular", sentinelUsed);

        // Reset mock interactions before the next test
        reset(internalMock);

        // ---- Test non‑null value handling ----
        // Define behaviour for the mock: return false when the exact value "regular" is queried.
        when(internalMock.containsValue("regular")).thenReturn(false);

        boolean containsRegular = map.containsValue("regular");
        assertFalse("containsValue(non‑null) should delegate to internalMap.containsValue(value) and return false",
                containsRegular);

        // Verify that the internal map was queried with the actual value
        verify(internalMock, times(1)).containsValue("regular");
    }
}
