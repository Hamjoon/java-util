package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#ceiling(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_ceiling_4_STest {

    @Test
    public void testCeiling() {
        // Arrange: create a null‑safe navigable set backed by a ConcurrentSkipListSet
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(
                new ConcurrentSkipListSet<>()
        );
        // Populate the set
        set.add(1);
        set.add(3);
        set.add(5);

        // Act & Assert: normal ceiling behavior
        assertThat(set.ceiling(2), Matchers.equalTo(3));   // smallest element >= 2 is 3
        assertThat(set.ceiling(5), Matchers.equalTo(5));   // element equal to argument is returned
        assertNull(set.ceiling(6));                       // no element >= 6, should return null

        // Act & Assert: null‑safe behavior – passing null should return null rather than throwing NPE
        assertNull(set.ceiling(null));
    }
}
