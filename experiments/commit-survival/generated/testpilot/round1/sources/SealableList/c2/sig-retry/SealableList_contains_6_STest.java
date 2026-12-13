package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link SealableList#contains(Object)}.
 *
 * The original test failed to compile because:
 *   1. {@code SealableList} is not a generic class, so the diamond operator
 *      and explicit type arguments cannot be used.
 *   2. The {@code seal()} method does not exist on the version of
 *      {@code SealableList} used in the project.
 *
 * This version uses the raw type and omits the call to {@code seal()},
 * while still exercising the core {@code contains} functionality,
 * including handling of {@code null} values.
 */
public class SealableList_contains_6_STest {

    @Test
    public void testContains() {
        // Create a mutable SealableList and verify basic contains behavior
        SealableList list = new SealableList();
        assertFalse("Empty list should not contain any element", list.contains("any"));

        // Populate the list with a mix of values, including null
        list.add("alpha");
        list.add("beta");
        list.add(null);

        // Positive cases
        assertTrue("List should contain 'alpha'", list.contains("alpha"));
        assertTrue("List should contain 'beta'", list.contains("beta"));
        assertTrue("List should contain null", list.contains(null));

        // Negative cases
        assertFalse("List should not contain 'gamma'", list.contains("gamma"));
        assertFalse("List should not contain an object of a different type", list.contains(123));

        // The list is mutable; we do not invoke seal() because the method is not present.
        // The contains logic should work regardless of the list's mutability state.
        assertThat("Hamcrest matcher: list contains 'beta'", list.contains("beta"), Matchers.is(true));
    }
}
