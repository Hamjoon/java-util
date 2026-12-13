package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link SealableList#addAll(Collection)}.
 */
public class SealableList_addAll_19_SBTest {

    @Test
    public void testAddAll() {
        // ----- Normal (unsealed) operation -----
        SealableList<String> list = new SealableList<String>();
        // start with one element
        assertTrue(list.add("first"));
        assertEquals(1, list.size());

        // add a collection of new elements
        Collection<String> toAdd = Arrays.asList("second", "third");
        boolean changed = list.addAll(toAdd);
        assertTrue("addAll should return true when the list changes", changed);
        assertEquals(3, list.size());
        assertThat(list, Matchers.contains("first", "second", "third"));

        // adding an empty collection must return false and not modify the list
        changed = list.addAll(Arrays.asList());
        assertFalse("addAll should return false when the collection is empty", changed);
        assertEquals(3, list.size());

        // ----- Sealed operation -----
        ((Sealable) list).seal(); // make the list immutable

        try {
            list.addAll(Arrays.asList("fourth"));
            fail("Expected IllegalStateException when adding to a sealed list");
        } catch (IllegalStateException expected) {
            // expected exception – test passes
        }
    }
}
