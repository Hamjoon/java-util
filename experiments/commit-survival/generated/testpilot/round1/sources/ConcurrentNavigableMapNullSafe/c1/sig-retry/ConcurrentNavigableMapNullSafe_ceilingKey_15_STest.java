package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConcurrentNavigableMapNullSafe_ceilingKey_15_STest {

    @Test
    public void testCeilingKey() {
        // Arrange – create a mock underlying map and stub its behavior
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMap<Integer, String> mockMap = mock(ConcurrentNavigableMap.class);
        when(mockMap.ceilingKey(5)).thenReturn(5);   // exact match
        when(mockMap.ceilingKey(7)).thenReturn(10);  // next higher key

        // The class under test – wraps the mock map
        ConcurrentNavigableMapNullSafe<Integer, String> wrapper =
                new ConcurrentNavigableMapNullSafe<Integer, String>(mockMap);

        // Act & Assert – normal (non‑null) keys are delegated correctly
        assertEquals(Integer.valueOf(5), wrapper.ceilingKey(5));
        assertEquals(Integer.valueOf(10), wrapper.ceilingKey(7));

        // Act & Assert – a null key must not be delegated and should return null
        assertNull(wrapper.ceilingKey(null));

        // Verify delegation behaviour
        verify(mockMap).ceilingKey(5);
        verify(mockMap).ceilingKey(7);
        verify(mockMap, never()).ceilingKey(null);
    }
}
