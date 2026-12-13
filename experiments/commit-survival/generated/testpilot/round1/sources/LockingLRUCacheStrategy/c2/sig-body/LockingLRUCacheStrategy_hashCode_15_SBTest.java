package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_hashCode_15_SBTest {

    @Test
    public void testHashCode() {
        // Create a cache with a modest capacity (the exact value is not important for the test)
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(10);

        // 1. Verify the hash code of an empty cache.
        // According to the implementation the initial hashCode value is 1 and the loop does not run.
        int emptyHash = cache.hashCode();
        assertEquals("Empty cache should have hash code 1", 1, emptyHash);

        // 2. Add a single entry and compute the expected hash code manually.
        String key = "myKey";
        String value = "myValue";
        cache.put(key, value);

        // Manual calculation mirrors the algorithm in LockingLRUCacheStrategy#hashCode()
        int expected = 1;
        expected = 31 * expected + (key == null ? 0 : key.hashCode());
        expected = 31 * expected + (value == null ? 0 : value.hashCode());

        int actual = cache.hashCode();
        assertEquals("Hash code after adding one entry should match manual calculation", expected, actual);
        assertNotEquals("Hash code should differ from the empty cache hash code", emptyHash, actual);

        // 3. Add a second entry (including a null key/value) and verify that the hash changes.
        cache.put(null, null);
        int hashAfterSecondPut = cache.hashCode();
        assertNotEquals("Hash code should change after adding a second entry", actual, hashAfterSecondPut);

        // Manual calculation for two entries (order is head‑next → tail, i.e., most‑recently added first)
        // The second put puts the new node at the head, so iteration sees it first.
        int expectedTwo = 1;
        // second entry (null, null) is first in the iteration
        expectedTwo = 31 * expectedTwo + 0; // null key
        expectedTwo = 31 * expectedTwo + 0; // null value
        // first entry (myKey, myValue) follows
        expectedTwo = 31 * expectedTwo + key.hashCode();
        expectedTwo = 31 * expectedTwo + value.hashCode();

        assertEquals("Hash code after two puts should match manual calculation", expectedTwo, hashAfterSecondPut);
    }
}
