package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SealableList#add(int, Object)}.
 */
public class SealableList_add_25_SBTest {

    @Test
    public void testAdd() {
        // Arrange: create a mutable SealableList (backed by an internal ArrayList)
        SealableList<String> list = new SealableList<>();

        // Act: add elements at specific positions
        list.add(0, "first");   // ["first"]
        list.add(1, "third");   // ["first", "third"]
        list.add(1, "second");  // ["first", "second", "third"]

        // Assert: the elements are in the expected order
        assertThat(list, Matchers.contains("first", "second", "third"));
        assertEquals(3, list.size());

        // Act: seal the list and attempt another add
        ((Sealable) list).seal();

        // Assert: adding after sealing throws IllegalStateException
        try {
            list.add(0, "new");
            fail("Expected IllegalStateException when adding to a sealed list");
        } catch (IllegalStateException expected) {
            // expected exception
        }

        // Verify that the list content has not changed after the failed add
        assertThat(list, Matchers.contains("first", "second", "third"));
        assertEquals(3, list.size());
    }
}
