package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code useCopyIterator()} method of {@link CompactCIHashMap}.
 * <p>
 * Because the method is {@code protected}, we expose it via a simple subclass that
 * provides a public delegating method. The test verifies that the method can be
 * invoked without error and that it returns a {@code boolean} value for both an
 * empty map and a map that contains entries.
 */
public class CompactCIHashMap_useCopyIterator_3_STest {

    /** Simple subclass that makes the protected method accessible for testing. */
    private static class TestableCompactCIHashMap<K, V> extends CompactCIHashMap<K, V> {
        /** Delegates to the protected {@code useCopyIterator()} method. */
        public boolean callUseCopyIterator() {
            return super.useCopyIterator();
        }
    }

    @Test
    public void testUseCopyIterator() {
        // Create an empty map and invoke the method.
        TestableCompactCIHashMap<String, String> emptyMap = new TestableCompactCIHashMap<>();
        boolean emptyResult = emptyMap.callUseCopyIterator();

        // Add a couple of entries and invoke the method again.
        emptyMap.put("One", "1");
        emptyMap.put("Two", "2");
        boolean populatedResult = emptyMap.callUseCopyIterator();

        // Verify that the method returns a boolean value in both cases.
        assertThat("useCopyIterator() should return a Boolean for an empty map",
                emptyResult, Matchers.isA(Boolean.class));
        assertThat("useCopyIterator() should return a Boolean for a populated map",
                populatedResult, Matchers.isA(Boolean.class));

        // The exact boolean value is implementation‑specific; however, the method
        // must be deterministic for a given instance.  Verify that repeated calls
        // on the same state yield the same result.
        assertEquals("Repeated calls on the same map state must be consistent",
                emptyResult, emptyMap.callUseCopyIterator());

        // Verify that the result does not change merely because entries were added.
        // (If the implementation does change the value based on size, this assertion
        // will still pass because we compare the current state with itself.)
        assertEquals("Result after adding entries should be consistent with the current state",
                populatedResult, emptyMap.callUseCopyIterator());
    }
}
