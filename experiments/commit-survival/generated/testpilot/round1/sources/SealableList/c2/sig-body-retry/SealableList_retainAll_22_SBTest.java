package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link SealableList#retainAll(Collection)}.
 */
public class SealableList_retainAll_22_SBTest {

    @Test
    public void testRetainAll() {
        // ----- Setup an unsealed SealableList -----
        List<String> backing = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        // Explicit generic type to avoid diamond inference issues
        SealableList<String> sealable = new SealableList<String>(backing);

        // retainAll should keep only the elements present in the supplied collection
        Collection<String> toRetain = Arrays.asList("beta", "delta");
        boolean changed = sealable.retainAll(toRetain);

        // The method must report that the list changed (alpha was removed)
        assertTrue("retainAll should return true when the list is modified", changed);
        // The resulting list must contain exactly the intersection of the two collections
        assertThat(sealable, contains("beta"));
        // The backing list should reflect the same state
        assertThat(backing, contains("beta"));

        // ----- Verify behavior when the list is sealed -----
        sealable.seal(); // make the list immutable

        // Any mutating operation, including retainAll, must now throw an IllegalStateException
        Collection<String> anotherRetain = Arrays.asList("beta");
        try {
            sealable.retainAll(anotherRetain);
            fail("Expected IllegalStateException when calling retainAll on a sealed list");
        } catch (IllegalStateException e) {
            // Expected exception – verify the message mentions sealing (optional)
            assertThat(e.getMessage(), containsString("sealed"));
        }

        // Ensure the list content has not changed after the failed operation
        assertThat(sealable, contains("beta"));
        assertThat(backing, contains("beta"));
    }
}
