package com.cedarsoftware.util;

import org.junit.Test;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_replace_17_STest {

    /**
     * Provides a minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * using a {@link ConcurrentHashMap} as the backing store. This avoids the need for the
     * library‑provided {@code ConcurrentNullSafeHashMap} class, which is not present in
     * the current test environment.
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        @Override
        protected ConcurrentMap<K, V> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testReplace() {
        // Use the concrete implementation defined above
        AbstractConcurrentNullSafeMap<String, Integer> map = new TestConcurrentNullSafeMap<>();

        // 1. Simple successful replace
        map.put("a", 1);
        boolean replaced = map.replace("a", 1, 2);
        assertTrue("replace should succeed when old value matches", replaced);
        assertEquals(Integer.valueOf(2), map.get("a"));

        // 2. Replace fails when old value does not match
        boolean notReplaced = map.replace("a", 1, 3);
        assertFalse("replace should fail when old value does not match", notReplaced);
        assertEquals(Integer.valueOf(2), map.get("a"));

        // 3. Replace fails when key is absent
        boolean absent = map.replace("b", null, 5);
        assertFalse("replace should fail for absent key", absent);
        assertNull("no entry should be created for absent key", map.get("b"));

        // 4. Replace works when the current value is null
        map.put("c", null);
        boolean nullOld = map.replace("c", null, 10);
        assertTrue("replace should succeed when old value is null and matches", nullOld);
        assertEquals(Integer.valueOf(10), map.get("c"));

        // 5. Replace works when the new value is null
        map.put("d", 4);
        boolean nullNew = map.replace("d", 4, null);
        assertTrue("replace should succeed when new value is null", nullNew);
        assertNull("value should be replaced with null", map.get("d"));
    }
}
