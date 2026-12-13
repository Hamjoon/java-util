package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentMap;
import org.mockito.Mockito;
import java.util.Set;
import java.util.Map;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#get(Object)}.
 */
public class AbstractConcurrentNullSafeMap_get_9_STest {

    @Test
    public void testGet() {
        // Arrange – create a mock delegate map and stub its behaviour
        @SuppressWarnings("unchecked")
        ConcurrentMap<String, Integer> mockDelegate = (ConcurrentMap<String, Integer>) Mockito.mock(ConcurrentMap.class);
        Mockito.when(mockDelegate.get("present")).thenReturn(123);   // present key
        // missing key returns null by default (no stubbing needed)

        // Concrete instance of the abstract class that forwards to the mock delegate
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>(mockDelegate) {
            @Override
            public Set<Map.Entry<String, Integer>> entrySet() {
                // For the purpose of this test we can simply delegate to the underlying map.
                return mockDelegate.entrySet();
            }
        };

        // Act & Assert – non‑null key that exists
        assertEquals(Integer.valueOf(123), map.get("present"));
        Mockito.verify(mockDelegate).get("present");

        // Act & Assert – non‑null key that does NOT exist
        assertNull(map.get("absent"));
        Mockito.verify(mockDelegate).get("absent");

        // Act & Assert – null key should be handled safely (no delegation, returns null)
        assertNull(map.get(null));
        Mockito.verify(mockDelegate, Mockito.never()).get(null);
    }
}
