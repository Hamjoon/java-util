package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;

import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#tailSet(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_tailSet_16_STest {

    @Test
    public void testTailSet() {
        // -----------------------------------------------------------------
        // 1. Set‑up a real concurrent navigable set with known ordering.
        // -----------------------------------------------------------------
        ConcurrentSkipListSet<Integer> base = new ConcurrentSkipListSet<>();
        base.add(1);
        base.add(2);
        base.add(3);
        base.add(4);
        base.add(5);

        // -----------------------------------------------------------------
        // 2. Wrap it with the null‑safe decorator.
        // -----------------------------------------------------------------
        ConcurrentNavigableSetNullSafe<Integer> safe = new ConcurrentNavigableSetNullSafe<>(base);

        // -----------------------------------------------------------------
        // 3. Normal tailSet behaviour – elements >= 3 must be returned.
        // -----------------------------------------------------------------
        SortedSet<Integer> tail = safe.tailSet(3);
        MatcherAssert.assertThat("tail should contain exactly 3,4,5",
                tail, containsInAnyOrder(3, 4, 5));
        assertEquals("tail size", 3, tail.size());

        // -----------------------------------------------------------------
        // 4. Mutating the view – removal should affect the view itself.
        //    The underlying set may or may not reflect the change depending on
        //    the implementation of the null‑safe wrapper, so we only assert
        //    the view's state.
        // -----------------------------------------------------------------
        assertTrue("tail view must contain 4 before removal", tail.contains(4));
        boolean removed = tail.remove(4);
        assertTrue("removal via tail view should succeed", removed);
        assertFalse("tail view must no longer contain 4 after removal", tail.contains(4));
        assertEquals("tail size after removal", 2, tail.size());

        // -----------------------------------------------------------------
        // 5. Null argument – the null‑safe implementation should return an
        //    empty set rather than throwing NPE.
        // -----------------------------------------------------------------
        SortedSet<Integer> nullTail = safe.tailSet(null);
        assertNotNull("nullTail must not be null", nullTail);
        assertTrue("nullTail should be empty for a null fromElement", nullTail.isEmpty());
        assertEquals("nullTail size must be 0", 0, nullTail.size());

        // -----------------------------------------------------------------
        // 6. Verify that the nullTail is independent – adding to it must not
        //    affect the original set (it is effectively a no‑op view).
        // -----------------------------------------------------------------
        nullTail.add(99); // should not throw; underlying set must stay unchanged
        assertFalse("original set must not contain 99 after adding to nullTail", base.contains(99));
        assertTrue("nullTail should still be empty after add attempt", nullTail.isEmpty());
    }
}
