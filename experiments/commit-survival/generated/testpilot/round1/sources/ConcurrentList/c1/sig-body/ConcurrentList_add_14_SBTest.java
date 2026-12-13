package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code add(E)} method of {@link ConcurrentList}.
 */
public class ConcurrentList_add_14_SBTest {

    @Test
    public void testAdd() {
        // Arrange: create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();

        // Act: add the first element
        boolean firstResult = list.add("hello");

        // Assert: the operation reports success and the element is present
        assertTrue("First add should return true", firstResult);
        assertEquals("List size should be 1 after first add", 1, list.size());
        assertEquals("First element should be 'hello'", "hello", list.get(0));

        // Act: add a second element
        boolean secondResult = list.add("world");

        // Assert: the second operation also reports success and both elements are in order
        assertTrue("Second add should return true", secondResult);
        assertEquals("List size should be 2 after second add", 2, list.size());
        assertEquals("Second element should be 'world'", "world", list.get(1));

        // Use Hamcrest matcher to verify the whole list content
        assertThat("List should contain the added elements in order",
                list, Matchers.contains("hello", "world"));
    }
}
