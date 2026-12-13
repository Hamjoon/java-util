package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NoSuchElementException;
import java.util.TreeSet;

/**
 * Tests the {@code first()} method of {@link SealableNavigableSet}.
 */
public class SealableNavigableSet_first_9_SBTest {

    @Test
    public void testFirst() {
        // ----- non‑empty set -------------------------------------------------
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());
        set.add(5);
        set.add(2);
        set.add(9);

        // The smallest element should be returned.
        assertThat(set.first(), Matchers.is(2));

        // ----- empty set ----------------------------------------------------
        SealableNavigableSet<String> empty = new SealableNavigableSet<String>(new TreeSet<String>());

        try {
            empty.first();
            fail("Expected NoSuchElementException when calling first() on an empty set");
        } catch (NoSuchElementException expected) {
            // expected exception – test passes
        }
    }
}
