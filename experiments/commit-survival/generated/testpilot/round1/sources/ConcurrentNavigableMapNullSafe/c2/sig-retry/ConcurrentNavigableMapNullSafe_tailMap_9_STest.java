package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#tailMap(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_tailMap_9_STest {

    @Test
    public void testTailMap() {
        // -----------------------------------------------------------------
        // Set‑up a real ConcurrentNavigableMap with a few entries.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "one");
        backingMap.put(2, "two");
        backingMap.put(3, "three");

        // Wrap it with the null‑safe façade.
        // Explicit type arguments are required because the constructor of
        // ConcurrentNavigableMapNullSafe does not allow type inference with the diamond operator.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // -----------------------------------------------------------------
        // 1) Normal (non‑null) key – should delegate to the underlying map.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> tailFrom2 = safeMap.tailMap(2);
        // The view must contain keys 2 and 3.
        assertThat(tailFrom2.keySet(), Matchers.contains(2, 3));
        assertEquals(2, tailFrom2.size());
        assertEquals("two", tailFrom2.get(2));
        assertEquals("three", tailFrom2.get(3));

        // Verify that the view is live – a change in the original map is reflected.
        backingMap.put(4, "four");
        assertTrue(tailFrom2.containsKey(4));
        assertEquals("four", tailFrom2.get(4));

        // -----------------------------------------------------------------
        // 2) Null key – the contract of ConcurrentNavigableMapNullSafe is to
        //    return an empty map rather than throwing NPE.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> tailFromNull = safeMap.tailMap(null);
        assertNotNull("tailMap(null) must not return null", tailFromNull);
        assertTrue("tailMap(null) should be empty", tailFromNull.isEmpty());

        // The returned map should be independent – modifications to it must not
        // affect the original backing map.
        tailFromNull.put(5, "five");
        assertFalse("Modification of the null‑key view must not affect the backing map",
                backingMap.containsKey(5));
    }
}
