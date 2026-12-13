package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link ConcurrentSet#add(Object)} method.
 */
public class ConcurrentSet_add_11_STest {

    @Test
    public void testAdd() {
        // Arrange: create a fresh ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Act & Assert: first addition of a new element should succeed (return true)
        assertTrue("First add of 'alpha' should return true", set.add("alpha"));

        // The set should now contain the element
        assertTrue("Set should contain 'alpha' after addition", set.contains("alpha"));

        // Adding the same element again should fail (return false) because the set already contains it
        assertFalse("Second add of the same element should return false", set.add("alpha"));

        // The size should be 1, confirming that duplicate was not added
        assertEquals("Set size should be 1 after attempting duplicate add", 1, set.size());

        // Adding a different element should succeed
        assertTrue("Add of a different element should return true", set.add("beta"));
        assertTrue("Set should contain 'beta' after addition", set.contains("beta"));
        assertEquals("Set size should be 2 after adding a second distinct element", 2, set.size());

        // Verify that the set behaves like a typical Set for null values (ConcurrentSet permits null)
        assertTrue("Adding null for the first time should return true", set.add(null));
        assertTrue("Set should contain null after addition", set.contains(null));
        assertFalse("Adding null a second time should return false", set.add(null));
        assertEquals("Set size should be 3 after adding null", 3, set.size());
    }
}
