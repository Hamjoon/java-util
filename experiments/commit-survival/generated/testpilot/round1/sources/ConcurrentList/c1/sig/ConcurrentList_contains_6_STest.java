package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConcurrentList#contains(Object)}.
 */
public class ConcurrentList_contains_6_STest {

    @Test
    public void testContains() {
        // Create a fresh ConcurrentList and populate it with a few values,
        // including a null element to verify null handling.
        ConcurrentList<Object> list = new ConcurrentList<>();
        list.add("alpha");
        list.add(42);
        list.add(null);
        list.add("beta");

        // Positive cases – the list should report that it contains the added elements.
        assertTrue("List should contain \"alpha\"", list.contains("alpha"));
        assertTrue("List should contain 42", list.contains(42));
        assertTrue("List should contain null", list.contains(null));
        assertTrue("List should contain \"beta\"", list.contains("beta"));

        // Negative cases – the list should not contain values that were never added.
        assertFalse("List should not contain \"gamma\"", list.contains("gamma"));
        assertFalse("List should not contain 99", list.contains(99));

        // Verify that contains works correctly after removal of an element.
        list.remove("alpha");
        assertFalse("List should no longer contain \"alpha\" after removal", list.contains("alpha"));
        // The other elements should still be reported as present.
        assertTrue("List should still contain 42", list.contains(42));
        assertTrue("List should still contain null", list.contains(null));
        assertTrue("List should still contain \"beta\"", list.contains("beta"));

        // Use a Hamcrest matcher as an additional style check.
        assertThat("Hamcrest matcher: list should contain 42", list.contains(42), Matchers.is(true));
    }
}
