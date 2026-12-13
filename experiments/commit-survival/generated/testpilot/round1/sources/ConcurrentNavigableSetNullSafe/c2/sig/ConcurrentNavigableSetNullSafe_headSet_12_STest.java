package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.Arrays;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#headSet(Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_headSet_12_STest {

    @Test
    public void testHeadSet() {
        // Arrange – a backing TreeSet with known ordering
        TreeSet<Integer> backing = new TreeSet<>(Arrays.asList(1, 2, 3, 4, 5));
        ConcurrentNavigableSetNullSafe<Integer> nullSafeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // Act – inclusive headSet (should contain the toElement)
        NavigableSet<Integer> inclusive = nullSafeSet.headSet(3, true);
        // Assert – correct elements and size
        assertThat(inclusive, Matchers.contains(1, 2, 3));
        assertEquals(3, inclusive.size());

        // Act – exclusive headSet (should NOT contain the toElement)
        NavigableSet<Integer> exclusive = nullSafeSet.headSet(3, false);
        // Assert – correct elements and size
        assertThat(exclusive, Matchers.contains(1, 2));
        assertEquals(2, exclusive.size());

        // Act – null toElement (null‑safe contract: should return an empty set, not throw NPE)
        NavigableSet<Integer> nullHead = nullSafeSet.headSet(null, true);
        // Assert – empty and non‑null
        assertNotNull(nullHead);
        assertTrue(nullHead.isEmpty());
    }
}
