package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThreadedLRUCacheStrategy_entrySet_10_SBTest {

    @Test
    public void testEntrySet() {
        // Arrange – create a cache and populate it with a few entries.
        // The ThreadedLRUCacheStrategy requires a maximum size; we use a small
        // value that is sufficient for the test.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10);
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Act – obtain the entry set.
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // -----------------------------------------------------------------
        // 1. Verify that the set contains exactly the entries we added.
        // -----------------------------------------------------------------
        assertEquals("Entry set size should match number of inserted items", 3, entrySet.size());

        // Convert to a map for easy assertions.
        Map<String, Integer> asMap = entrySet.stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        assertThat(asMap, allOf(
                hasEntry("one",   1),
                hasEntry("two",   2),
                hasEntry("three", 3)
        ));

        // -----------------------------------------------------------------
        // 2. Verify that the returned set is unmodifiable.
        // -----------------------------------------------------------------
        try {
            entrySet.add(new AbstractMap.SimpleEntry<>("four", 4));
            fail("Expected UnsupportedOperationException when adding to entrySet");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            entrySet.remove(entrySet.iterator().next());
            fail("Expected UnsupportedOperationException when removing from entrySet");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // 3. Verify that the set is a snapshot – further modifications to the
        //    cache do not affect the previously obtained set.
        // -----------------------------------------------------------------
        cache.put("four", 4); // add a new entry after entrySet was retrieved
        assertEquals("Snapshot set should remain unchanged after cache mutation", 3, entrySet.size());
        assertFalse("Snapshot set should not contain the newly added key",
                entrySet.stream().anyMatch(e -> "four".equals(e.getKey())));

        // Also verify that the set cannot be cleared.
        try {
            entrySet.clear();
            fail("Expected UnsupportedOperationException when clearing entrySet");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Finally, ensure the set is indeed unmodifiable by checking its runtime type.
        assertTrue("Returned set should be wrapped by Collections.unmodifiableSet",
                entrySet.getClass().getName().contains("Unmodifiable"));
    }
}
