package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link SealableList#addAll(Collection)}.
 */
public class SealableList_addAll_19_SBTest {

    @SuppressWarnings("unchecked")
    @Test
    public void testAddAll() {
        // Arrange: create a SealableList backed by a mutable ArrayList
        List<Integer> backing = new ArrayList<>();
        // SealableList is not generic in the library version used for the test,
        // so we use a raw type and suppress the unchecked warning.
        SealableList sealable = new SealableList(backing);

        Collection<Integer> firstBatch = Arrays.asList(1, 2, 3);

        // Act: add a collection while the list is not sealed
        boolean added = sealable.addAll(firstBatch);

        // Assert: addAll should return true and the elements must be present
        assertTrue("addAll should return true when elements are added", added);
        assertThat("SealableList should contain the added elements in order",
                sealable, Matchers.contains(1, 2, 3));
        assertEquals("Size should reflect the number of added elements", 3, sealable.size());

        // Seal the list and verify that further modifications are prohibited
        sealable.seal();

        Collection<Integer> secondBatch = Arrays.asList(4, 5);
        try {
            sealable.addAll(secondBatch);
            fail("Expected IllegalStateException when adding to a sealed SealableList");
        } catch (IllegalStateException expected) {
            // Expected exception – the list is sealed
        }

        // Verify that the list content has not changed after the failed addAll
        assertThat("SealableList content must remain unchanged after failed addAll on sealed list",
                sealable, Matchers.contains(1, 2, 3));
        assertEquals("Size must remain unchanged after failed addAll on sealed list", 3, sealable.size());
    }
}
