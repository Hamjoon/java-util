package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collection;

/**
 * Tests the {@code retainAll} method of {@link CaseInsensitiveSet}.
 */
public class CaseInsensitiveSet_retainAll_13_SBUTest {

    @Test
    public void testRetainAll() {
        // Arrange: create a case‑insensitive set with three distinct values.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));

        // Act: retain only the elements supplied in a collection that uses different case.
        Collection<String> retainCollection = Arrays.asList("two", "FOUR");
        boolean firstCallModified = set.retainAll(retainCollection);

        // Assert: the call reports a modification, and only the case‑insensitive match remains.
        assertTrue("retainAll should return true when the set is changed", firstCallModified);
        assertEquals("Set should contain exactly one element after retainAll", 1, set.size());
        assertTrue("Set should still contain 'Two' (case‑insensitive)", set.contains("TWO"));

        // Verify the exact content using a Hamcrest matcher.
        assertThat("Set should contain only the retained element", set,
                Matchers.containsInAnyOrder("Two"));

        // Act again with the same collection – no further changes expected.
        boolean secondCallModified = set.retainAll(retainCollection);

        // Assert: the second call reports no modification and the set stays unchanged.
        assertFalse("retainAll should return false when the set is already in the desired state", secondCallModified);
        assertEquals("Set size should remain unchanged after second retainAll", 1, set.size());
        assertThat("Set content should remain the same after second retainAll", set,
                Matchers.containsInAnyOrder("Two"));
    }
}
