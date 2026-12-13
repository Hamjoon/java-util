package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentMap;

public class AbstractConcurrentNullSafeMap_containsKey_7_SBTest {

    @Test
    public void testContainsKey() throws Exception {
        // Create an anonymous concrete instance of the abstract class
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>() {};

        // Replace the internal map with a Mockito mock so we can verify interactions
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, String> mockInternal = (ConcurrentMap<Object, String>) Mockito.mock(ConcurrentMap.class);
        internalMapField.set(map, mockInternal);

        // Obtain the maskNullKey method (used to replace null keys with a sentinel)
        Method maskMethod = AbstractConcurrentNullSafeMap.class.getDeclaredMethod("maskNullKey", Object.class);
        maskMethod.setAccessible(true);
        Object nullMask = maskMethod.invoke(map, (Object) null);

        // Stub the mock to return true for specific keys and false otherwise
        Mockito.when(mockInternal.containsKey("presentKey")).thenReturn(true);
        Mockito.when(mockInternal.containsKey(nullMask)).thenReturn(true);
        Mockito.when(mockInternal.containsKey(Mockito.any())).thenReturn(false); // default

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
