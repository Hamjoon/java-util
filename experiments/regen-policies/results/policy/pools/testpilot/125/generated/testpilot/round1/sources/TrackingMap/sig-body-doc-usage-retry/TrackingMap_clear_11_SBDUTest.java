package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Set;

/**
 * Fixed test for {@link TrackingMap#clear()}.
 * <p>
 * The original test failed because:
 * <ul>
 *   <li>The generic constructor could not be inferred – {@code TrackingMap} does not provide a no‑arg constructor,
 *       so we must supply the type arguments explicitly and pass a backing map.</li>
 *   <li>The method that exposes the set of keys read from the map is {@code getReadKeySet()} (not {@code getReadKeys()})
 *       in the version of {@code TrackingMap} used by the test harness.</li>
 * </ul>
 * This version supplies a concrete backing {@code HashMap} to the constructor and uses the correct accessor
 * for the read‑keys set.
 */
public class TrackingMap_clear_11_SBDUTest {

    @Test
    public void testClear() {
        // Arrange: create a TrackingMap with an explicit backing map and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<String, Integer>());
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Act: read a couple of keys so they are recorded in the read‑keys set
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Verify that the read‑keys set contains the accessed keys
        Set<String> readKeys = map.getReadKeySet();   // correct method name for this version
        assertTrue("Read‑keys should contain 'one'", readKeys.contains("one"));
        assertTrue("Read‑keys should contain 'two'", readKeys.contains("two"));
        assertEquals("Read‑keys size should be 2 before clear", 2, readKeys.size());

        // Act: clear the map
        map.clear();

        // Assert: the map is empty
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Map size should be 0 after clear", 0, map.size());

        // Assert: the read‑keys set has been cleared as well
        assertTrue("Read‑keys should be empty after clear", map.getReadKeySet().isEmpty());
    }
}
