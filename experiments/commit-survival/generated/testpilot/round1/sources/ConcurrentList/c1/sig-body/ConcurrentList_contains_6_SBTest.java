package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentList_contains_6_SBTest {

    @Test
    public void testContains() {
        // Create a ConcurrentList and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(5);
        list.add(null); // test null handling

        // Positive cases: elements that were added should be reported as contained
        assertThat(list.contains(1), Matchers.is(true));
        assertThat(list.contains(2), Matchers.is(true));
        assertThat(list.contains(5), Matchers.is(true));
        assertThat(list.contains(null), Matchers.is(true));

        // Negative cases: elements not added should not be reported as contained
        assertThat(list.contains(3), Matchers.is(false));
        assertThat(list.contains(0), Matchers.is(false));

        // Ensure that removal updates the contains result correctly
        list.remove(Integer.valueOf(2));
        assertThat(list.contains(2), Matchers.is(false));

        // Verify that contains works after a bulk operation
        list.addAll(java.util.Arrays.asList(7, 8, 9));
        assertThat(list.contains(7), Matchers.is(true));
        assertThat(list.contains(8), Matchers.is(true));
        assertThat(list.contains(9), Matchers.is(true));
    }
}
