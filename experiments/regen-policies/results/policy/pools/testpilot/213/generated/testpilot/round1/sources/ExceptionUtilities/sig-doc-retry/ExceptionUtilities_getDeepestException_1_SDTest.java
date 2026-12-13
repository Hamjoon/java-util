package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ExceptionUtilities#getDeepestException(Throwable)}.
 */
public class ExceptionUtilities_getDeepestException_1_SDTest {

    @Test
    public void testGetDeepestException_WithNestedChain() {
        // Build a nested exception chain: top -> level1 -> level2 -> deepest
        NullPointerException deepest = new NullPointerException("deepest");
        RuntimeException level2 = new RuntimeException("level2", deepest);
        IllegalArgumentException level1 = new IllegalArgumentException("level1", level2);
        Exception top = new Exception("top", level1);

        // The utility should return the deepest (null‑pointer) exception.
        Throwable result = ExceptionUtilities.getDeepestException(top);
        assertThat("The deepest exception should be returned", result, Matchers.sameInstance(deepest));
        assertEquals("Message of deepest exception should match", "deepest", result.getMessage());
    }

    @Test
    public void testGetDeepestException_SingleException() {
        // When the supplied throwable has no cause, it should be returned unchanged.
        IllegalStateException single = new IllegalStateException("single");
        Throwable result = ExceptionUtilities.getDeepestException(single);
        assertThat("A single exception should be returned unchanged", result, Matchers.sameInstance(single));
    }

    @Test(expected = NullPointerException.class)
    public void testGetDeepestException_NullInput() {
        // The current implementation does not guard against null, so a NullPointerException is expected.
        ExceptionUtilities.getDeepestException(null);
    }
}
