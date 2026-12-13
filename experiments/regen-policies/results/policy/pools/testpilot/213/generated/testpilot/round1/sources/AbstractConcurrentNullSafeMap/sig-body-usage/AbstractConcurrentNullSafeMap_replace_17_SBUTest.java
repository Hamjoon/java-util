package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code replace(K, V, V)} method of {@link AbstractConcurrentNullSafeMap}.
 * The test covers:
 * <ul>
 *   <li>Replacing a non‑existent key (should return {@code false}).</li>
 *   <li>Replacing a {@code null} old value with a non‑null new value.</li>
 *   <li>Attempting to replace when the current value does not match the supplied old value.</li>
 *   <li>Replacing a non‑null old value with {@code null} (null‑safe handling).</li>
 * </ul>
 */
public class AbstractConcurrentNullSafeMap_replace_17_SBUTest {

    @Test
    public void testReplace() {
        // Concrete implementation of AbstractConcurrentNullSafeMap that supports null keys/values.
        ConcurrentMap<String, Integer> map = new ConcurrentHashMapNullSafe<>();

        // 1. Replacing a key that is not present must return false and leave the map unchanged.
        assertFalse("replace on absent key should return false", map.replace("absent", 1, 2));
        assertNull("absent key should still be missing", map.get("absent"));

        // 2. Put a null value and replace null -> 10.
        map.putIfAbsent("nullKey", null);
        assertTrue("replace(null,10) should succeed", map.replace("nullKey", null, 10));
        assertEquals("value after replace should be 10", Integer.valueOf(10), map.get("nullKey"));

        // 3. Attempt to replace when the current value does not equal the supplied old value.
        map.putIfAbsent("mismatch", 20);
        assertFalse("replace with wrong old value should fail", map.replace("mismatch", 30, 40));
        assertEquals("value must remain unchanged after failed replace", Integer.valueOf(20), map.get("mismatch"));

        // 4. Replace a non‑null value with null.
        map.putIfAbsent("toNull", 5);
        assertTrue("replace(5,null) should succeed", map.replace("toNull", 5, null));
        assertNull("value after replace should be null (masked by the map)", map.get("toNull"));
    }
}
