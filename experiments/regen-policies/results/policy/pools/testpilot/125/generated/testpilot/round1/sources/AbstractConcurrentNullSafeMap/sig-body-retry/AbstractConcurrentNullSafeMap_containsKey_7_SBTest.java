package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentMap;

public class AbstractConcurrentNullSafeMap_containsKey_7_SBTest {

    @Test
    public void testContainsKey() throws Exception {
        // Create a Mockito mock that will act as the backing ConcurrentMap
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> mockInternal = (ConcurrentMap<Object, Object>) Mockito.mock(ConcurrentMap.class);

        // Instantiate the abstract class with the mock map via the required constructor
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>(mockInternal) {};

        // Obtain the maskNullKey method (used to replace null keys with a sentinel)
        Method maskMethod = AbstractConcurrentNullSafeMap.class.getDeclaredMethod("maskNullKey", Object.class);
        maskMethod.setAccessible(true);
        Object nullMask = maskMethod.invoke(map, (Object) null);

        // Default stub: any key not explicitly stubbed returns false
        Mockito.when(mockInternal.containsKey(Mockito.any())).thenReturn(false);
        // Specific stubs for present keys
        Mockito.when(mockInternal.containsKey("presentKey")).thenReturn(true);
        Mockito.when(mockInternal.containsKey(nullMask)).thenReturn(true);

        // Positive cases
        assertTrue("containsKey should return true for a present non‑null key", map.containsKey("presentKey"));
        assertTrue("containsKey should return true for a present null key", map.containsKey(null));

        // Negative case
        assertFalse("containsKey should return false for an absent key", map.containsKey("absentKey"));

        // Verify that the internal map was queried with the correctly masked keys
        Mockito.verify(mockInternal).containsKey("presentKey");
        Mockito.verify(mockInternal).containsKey(nullMask);
        Mockito.verify(mockInternal).containsKey("absentKey");
    }
}
