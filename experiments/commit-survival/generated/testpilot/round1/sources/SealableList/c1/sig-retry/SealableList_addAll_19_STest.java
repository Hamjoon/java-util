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
public class SealableList_addAll_19_STest {

    @SuppressWarnings({ "rawtypes", "unchecked" })
    @Test
    public void testAddAll() {
        // Create an unsealed SealableList and add an initial element.
        SealableList list = new SealableList();
        assertTrue(list.add("first"));

        // Prepare a collection to add.
        Collection<String> toAdd = Arrays.asList("second", "third");

        // addAll should succeed, return true and the list should contain all elements in order.
        boolean changed = list.addAll(toAdd);
        assertTrue("addAll should report that the list was modified", changed);
        assertEquals("List size after addAll", 3, list.size());
        assertThat("List contents after addAll", list, Matchers.contains("first", "second", "third"));

        // Seal the list – further modifications must be prohibited.
        ((Sealable) list).seal();

        // Attempting to addAll after sealing must throw IllegalStateException.
        try {
            list.addAll(Arrays.asList("fourth"));
            fail("Expected IllegalStateException when calling addAll on a sealed list");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes.
        }
    }
}
