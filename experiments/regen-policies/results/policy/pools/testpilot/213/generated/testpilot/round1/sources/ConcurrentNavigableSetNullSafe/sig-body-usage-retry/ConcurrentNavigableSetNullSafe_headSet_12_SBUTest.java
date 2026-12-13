package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import java.util.NavigableSet;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableSetNullSafe_headSet_12_SBUTest {

    @Test
    public void testHeadSet() {
        // create a set that allows nulls and add a mixture of values
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // ----- exclusive headSet -----
        NavigableSet<Integer> exclusive = set.headSet(5, false);
        // expected: null, 1, 3 (5 is excluded)
        List<Integer> expectedExclusive = Arrays.asList(null, 1, 3);
        assertThat("exclusive headSet should contain null,1,3", exclusive, containsInAnyOrder(expectedExclusive.toArray()));

        // verify the returned view is also a ConcurrentNavigableSetNullSafe
        assertTrue("headSet view should be instance of ConcurrentNavigableSetNullSafe",
                exclusive instanceof ConcurrentNavigableSetNullSafe);

        // mutating the view must affect the original set
        exclusive.remove(3);
        assertFalse("original set must no longer contain 3 after removal from headSet view", set.contains(3));
        assertFalse("exclusive view must no longer contain 3 after removal", exclusive.contains(3));

        // ----- inclusive headSet -----
        NavigableSet<Integer> inclusive = set.headSet(5, true);
        // expected: null, 1, 5 (3 was removed above)
        List<Integer> expectedInclusive = Arrays.asList(null, 1, 5);
        assertThat("inclusive headSet should contain null,1,5", inclusive, containsInAnyOrder(expectedInclusive.toArray()));

        // Adding through the view should add to the original set
        inclusive.add(2);
        assertTrue("original set must contain 2 after adding through inclusive headSet view", set.contains(2));
        assertTrue("inclusive view must contain 2 after addition", inclusive.contains(2));

        // ----- headSet with null as toElement -----
        NavigableSet<Integer> nullHead = set.headSet(null, true);
        // only null should be present (null is the smallest element)
        assertThat("headSet(null, true) should contain only null", nullHead, contains(nullValue()));
        assertThat("headSet(null, false) should be empty", set.headSet(null, false), is(empty()));
    }
}
