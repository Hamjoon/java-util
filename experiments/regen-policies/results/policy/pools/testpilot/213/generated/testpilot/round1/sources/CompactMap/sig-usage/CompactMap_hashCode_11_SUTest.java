package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CompactMap#hashCode()}.
 */
public class CompactMap_hashCode_11_SUTest {

    @Test
    public void testHashCode() {
        // Empty maps should have the same hash code and stay consistent
        CompactMap<String, Integer> emptyMap1 = new CompactMap<>();
        CompactMap<String, Integer> emptyMap2 = new CompactMap<>();
        assertEquals("Empty maps must be equal", emptyMap1, emptyMap2);
        assertEquals("Hash codes of empty maps must be equal", emptyMap1.hashCode(), emptyMap2.hashCode());

        // Populate two maps with identical content
        CompactMap<String, Integer> mapA = new CompactMap<>();
        CompactMap<String, Integer> mapB = new CompactMap<>();
        mapA.put("one", 1);
        mapA.put("two", 2);
        mapA.put("three", 3);

        mapB.put("three", 3);
        mapB.put("one", 1);
        mapB.put("two", 2); // insertion order differs on purpose

        // Verify logical equality and hash code equality
        assertEquals("Maps with same entries must be equal", mapA, mapB);
        assertEquals("Hash codes must be equal for equal maps", mapA.hashCode(), mapB.hashCode());

        // Change one entry in mapB and ensure hash codes diverge
        mapB.put("two", 22);
        assertNotEquals("Maps should no longer be equal after mutation", mapA, mapB);
        assertNotEquals("Hash codes must differ after mutation", mapA.hashCode(), mapB.hashCode());

        // Remove an entry from mapA and verify hash codes differ again
        mapA.remove("three");
        assertNotEquals("Maps with different sizes must have different hash codes", mapA.hashCode(), mapB.hashCode());

        // Re‑establish equality by making both maps contain the same single entry
        mapA.clear();
        mapB.clear();
        mapA.put("key", 42);
        mapB.put("key", 42);
        assertEquals("Maps with a single identical entry must be equal", mapA, mapB);
        assertEquals("Hash codes must match for identical single‑entry maps", mapA.hashCode(), mapB.hashCode());

        // Verify that hashCode is stable across multiple calls on the same instance
        int firstHash = mapA.hashCode();
        int secondHash = mapA.hashCode();
        assertEquals("hashCode should be stable across invocations", firstHash, secondHash);
    }
}
