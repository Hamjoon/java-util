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
    public void testGetDeepestException() {
        // Build a nested exception chain: top -> level1 -> level2 -> deepest
        NullPointerException deepest = new NullPointerException("deepest");
        RuntimeException level2 = new RuntimeException("level2", deepest);
        IllegalArgumentException level1 = new IllegalArgumentException("level1", level2);
        Exception top = new Exception("top", level1);

        // The utility should return the deepest (null‑pointer) exception.
        Throwable result = ExceptionUtilities.getDeepestException(top);
        assertThat("The deepest exception should be returned", result, Matchers.sameInstance(deepest));
        assertEquals("Message of deepest exception should match", "deepest", result.getMessage());

        // When the supplied throwable has no cause, it should be returned unchanged.
        IllegalStateException single = new IllegalStateException("single");
        assertThat(ExceptionUtilities.getDeepestException(single), Matchers.sameInstance(single));

        // Null input should safely return null (defensive programming).
        assertNull("Null input should yield null", ExceptionUtilities.getDeepestException(null));
    }
}
