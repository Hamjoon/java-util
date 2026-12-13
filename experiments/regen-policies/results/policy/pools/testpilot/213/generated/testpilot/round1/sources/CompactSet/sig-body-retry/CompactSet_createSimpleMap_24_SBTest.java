package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link CompactSet#createSimpleMap(boolean, int, String)}.
 */
public class CompactSet_createSimpleMap_24_SBTest {

    @Test
    public void testCreateSimpleMap() {
        // 1. Insertion ordering – keys should be returned in the order they were added.
        CompactMap<String, Object> insertionMap = CompactSet.createSimpleMap(
                false,               // case‑sensitive
                3,                   // initial size hint
                CompactMap.INSERTION // ordering
        );
        insertionMap.put("b", 1);
        insertionMap.put("a", 2);
        insertionMap.put("c", 3);
        List<String> insertionOrder = new ArrayList<>(insertionMap.keySet());
        assertThat(insertionOrder, Matchers.contains("b", "a", "c"));

        // 2. Case‑insensitivity – a second put with a key that differs only by case
        //    should replace the first entry.
        // NOTE: The first boolean argument of createSimpleMap indicates *case‑sensitivity*.
        // Therefore we pass `false` to obtain a case‑insensitive map.
        CompactMap<String, Object> ciMap = CompactSet.createSimpleMap(
                false,               // case‑insensitive
                2,
                CompactMap.INSERTION
        );
        ciMap.put("Key", "first");
        ciMap.put("key", "second"); // should replace the previous entry
        assertEquals(1, ciMap.size());
        // Retrieval should be case‑insensitive as well.
        assertEquals("second", ciMap.get("KEY"));
        assertEquals("second", ciMap.get("key"));

        // 3. Sorted ordering – keys should be returned in natural (ascending) order.
        CompactMap<String, Object> sortedMap = CompactSet.createSimpleMap(
                false,
                2,
                CompactMap.SORTED
        );
        sortedMap.put("b", 1);
        sortedMap.put("a", 2);
        List<String> sortedOrder = new ArrayList<>(sortedMap.keySet());
        assertThat(sortedOrder, Matchers.contains("a", "b"));

        // 4. Reverse ordering – keys should be returned in descending order.
        CompactMap<String, Object> reverseMap = CompactSet.createSimpleMap(
                false,
                2,
                CompactMap.REVERSE
        );
        reverseMap.put("a", 1);
        reverseMap.put("b", 2);
        List<String> reverseOrder = new ArrayList<>(reverseMap.keySet());
        assertThat(reverseOrder, Matchers.contains("b", "a"));
    }
}
