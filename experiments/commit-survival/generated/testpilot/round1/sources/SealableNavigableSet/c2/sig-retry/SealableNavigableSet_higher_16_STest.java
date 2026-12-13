package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SealableNavigableSet_higher_16_STest {

    @Test
    public void testHigher() throws Exception {
        // Create a mutable SealableNavigableSet and populate it
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>();
        set.add(1);
        set.add(3);
        set.add(5);

        // Basic higher() semantics
        assertThat(set.higher(0), is(1));               // element lower than the smallest
        assertThat(set.higher(1), is(3));               // element equal to an existing entry
        assertThat(set.higher(3), is(5));               // normal case
        assertThat(set.higher(4), is(5));               // between two entries
        assertThat(set.higher(5), is(nullValue()));    // no element greater than the max

        // After sealing the set, higher() should still work (read‑only view)
        // The seal() method is not public in the current implementation, so we invoke it via reflection.
        Method sealMethod = set.getClass().getDeclaredMethod("seal");
        sealMethod.setAccessible(true);
        sealMethod.invoke(set);

        assertThat(set.higher(1), is(3));
        assertThat(set.higher(5), is(nullValue()));

        // higher(null) should throw NPE – this matches TreeSet behaviour
        try {
            set.higher(null);
            fail("Expected NullPointerException when calling higher(null)");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
