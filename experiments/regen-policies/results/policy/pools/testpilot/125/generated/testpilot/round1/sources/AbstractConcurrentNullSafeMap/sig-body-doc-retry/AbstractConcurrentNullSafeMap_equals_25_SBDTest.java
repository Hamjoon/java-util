package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractConcurrentNullSafeMap_equals_25_SBDTest {

    @Test
    public void testEquals() {
        // ---------- set‑up first mock map ----------
        Map<String, Integer> backing1 = new HashMap<>();
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<String, Integer> map1 =
                mock(AbstractConcurrentNullSafeMap.class, CALLS_REAL_METHODS);

        // delegate the methods used by AbstractConcurrentNullSafeMap#equals
        when(map1.size()).thenAnswer(invocation -> backing1.size());
        when(map1.isEmpty()).thenAnswer(invocation -> backing1.isEmpty());
        when(map1.entrySet()).thenAnswer(invocation -> backing1.entrySet());
        when(map1.keySet()).thenAnswer(invocation -> backing1.keySet());
        when(map1.values()).thenAnswer(invocation -> backing1.values());
        when(map1.containsKey(any())).thenAnswer(invocation -> backing1.containsKey(invocation.getArgument(0)));
        when(map1.containsValue(any())).thenAnswer(invocation -> backing1.containsValue(invocation.getArgument(0)));
        when(map1.get(any())).thenAnswer(invocation -> backing1.get(invocation.getArgument(0)));
        when(map1.put(any(), any())).thenAnswer(invocation -> backing1.put(invocation.getArgument(0), invocation.getArgument(1)));
        when(map1.remove(any())).thenAnswer(invocation -> backing1.remove(invocation.getArgument(0)));
        when(map1.clear()).thenAnswer(invocation -> {
            backing1.clear();
            return null;
        });

        // ---------- set‑up second mock map ----------
        Map<String, Integer> backing2 = new HashMap<>();
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<String, Integer> map2 =
                mock(AbstractConcurrentNullSafeMap.class, CALLS_REAL_METHODS);

        when(map2.size()).thenAnswer(invocation -> backing2.size());
        when(map2.isEmpty()).thenAnswer(invocation -> backing2.isEmpty());
        when(map2.entrySet()).thenAnswer(invocation -> backing2.entrySet());
        when(map2.keySet()).thenAnswer(invocation -> backing2.keySet());
        when(map2.values()).thenAnswer(invocation -> backing2.values());
        when(map2.containsKey(any())).thenAnswer(invocation -> backing2.containsKey(invocation.getArgument(0)));
        when(map2.containsValue(any())).thenAnswer(invocation -> backing2.containsValue(invocation.getArgument(0)));
        when(map2.get(any())).thenAnswer(invocation -> backing2.get(invocation.getArgument(0)));
        when(map2.put(any(), any())).thenAnswer(invocation -> backing2.put(invocation.getArgument(0), invocation.getArgument(1)));
        when(map2.remove(any())).thenAnswer(invocation -> backing2.remove(invocation.getArgument(0)));
        when(map2.clear()).thenAnswer(invocation -> {
            backing2.clear();
            return null;
        });

        // ---------- populate both maps with identical data ----------
        map1.put("alpha", 1);
        map1.put("beta", null);
        map2.put("alpha", 1);
        map2.put("beta", null);

        // ---------- basic equality ----------
        assertTrue("Maps with identical entries should be equal", map1.equals(map2));
        assertTrue("Equality should be symmetric", map2.equals(map1));

        // ---------- compare with a standard HashMap ----------
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("alpha", 1);
        hashMap.put("beta", null);
        assertTrue("AbstractConcurrentNullSafeMap should be equal to a regular Map with same entries", map1.equals(hashMap));
        assertTrue("Regular Map should be equal to AbstractConcurrentNullSafeMap with same entries", hashMap.equals(map1));

        // ---------- inequality when sizes differ ----------
        map2.remove("beta"); // remove one entry from the second map
        assertFalse("Maps with different sizes must not be equal", map1.equals(map2));

        // ---------- inequality with null and unrelated object ----------
        assertFalse("Map must not be equal to null", map1.equals(null));
        assertFalse("Map must not be equal to an object of a different type", map1.equals("some string"));
    }
}
