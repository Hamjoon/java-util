package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;

public class AbstractConcurrentNullSafeMap_hashCode_26_SBDTest {

    @Test
    public void testHashCode() {
        // Create a mock that calls real methods for hashCode()
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<String, Integer> map =
                (AbstractConcurrentNullSafeMap<String, Integer>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);

        // Prepare a deterministic entry set
        Set<Map.Entry<String, Integer>> entries = new HashSet<>();
        entries.add(new AbstractMap.SimpleEntry<>("a", 1));   // both non‑null
        entries.add(new AbstractMap.SimpleEntry<>(null, 2)); // null key
        entries.add(new AbstractMap.SimpleEntry<>("c", null)); // null value

        // Stub entrySet() to return our prepared set
        Mockito.when(map.entrySet()).thenReturn(entries);

        // Manually compute the expected hash code according to the implementation:
        // h = Σ (keyHash ^ valueHash)
        // "a".hashCode() = 97, 1.hashCode() = 1  => 97 ^ 1 = 96
        // null key => 0, 2.hashCode() = 2      => 0 ^ 2 = 2
        // "c".hashCode() = 99, null value => 0 => 99 ^ 0 = 99
        // Total = 96 + 2 + 99 = 197
        int expectedHash = 197;

        // Verify that the real hashCode() produces the expected result
        assertEquals("Hash code should be the sum of keyHash ^ valueHash for each entry",
                expectedHash, map.hashCode());
    }
}
