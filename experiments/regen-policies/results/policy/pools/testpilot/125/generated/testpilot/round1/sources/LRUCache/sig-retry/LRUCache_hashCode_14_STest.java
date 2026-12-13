package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_hashCode_14_STest {

    @Test
    public void testHashCode() {
        // Create two empty caches with the same capacity and verify they have the same hash code
        LRUCache<String, Integer> emptyCache1 = new LRUCache<>(5);
        LRUCache<String, Integer> emptyCache2 = new LRUCache<>(5);
        assertEquals("Empty caches should have identical hash codes",
                emptyCache1.hashCode(), emptyCache2.hashCode());

        // Populate both caches with identical entries in the SAME order
        // (LRUCache's hashCode is order‑sensitive, so the insertion order must match)
        emptyCache1.put("one", 1);
        emptyCache1.put("two", 2);
        emptyCache1.put("three", 3);

        emptyCache2.put("one", 1);
        emptyCache2.put("two", 2);
        emptyCache2.put("three", 3);

        int hashWithSameEntries1 = emptyCache1.hashCode();
        int hashWithSameEntries2 = emptyCache2.hashCode();
        assertEquals("Caches with identical content and order should have the same hash code",
                hashWithSameEntries1, hashWithSameEntries2);

        // Change one cache and verify the hash code changes
        emptyCache2.put("four", 4);
        int hashAfterModification = emptyCache2.hashCode();
        assertNotEquals("Hash code should change after modifying the cache",
                hashWithSameEntries1, hashAfterModification);

        // Verify that removing an entry also changes the hash code
        emptyCache1.remove("two");
        int hashAfterRemoval = emptyCache1.hashCode();
        assertNotEquals("Hash code should change after removing an entry",
                hashWithSameEntries1, hashAfterRemoval);
    }
}
