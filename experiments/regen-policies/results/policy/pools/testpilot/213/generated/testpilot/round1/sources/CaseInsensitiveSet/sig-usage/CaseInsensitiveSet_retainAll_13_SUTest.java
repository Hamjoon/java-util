package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link CaseInsensitiveSet#retainAll(Collection)}.
 */
public class CaseInsensitiveSet_retainAll_13_SUTest {

    @Test
    public void testRetainAll() {
        // Arrange: create a case‑insensitive set with mixed‑case elements
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));

        // Act: retain only elements that appear in the supplied collection,
        // using a different case for "Two" and adding an element that does not exist.
        Collection<String> retainCollection = Arrays.asList("two", "FOUR");
        boolean changed = set.retainAll(retainCollection);

        // Assert: retainAll should report a change, the set should contain only "Two"
        // (case‑insensitively), and its size must be 1.
        assertTrue("retainAll should return true when the set is modified", changed);
        assertEquals("Set should contain exactly one element after retainAll", 1, set.size());
        assertTrue("Set should still contain the element 'Two' irrespective of case", set.contains("TWO"));

        // Act again: call retainAll with the same collection – no modification expected.
        boolean changedAgain = set.retainAll(retainCollection);

        // Assert: retainAll should now return false and the contents must be unchanged.
        assertFalse("retainAll should return false when the set is not modified", changedAgain);
        assertThat("Set contents should remain unchanged", set,
                Matchers.containsInAnyOrder("Two"));
    }
}
