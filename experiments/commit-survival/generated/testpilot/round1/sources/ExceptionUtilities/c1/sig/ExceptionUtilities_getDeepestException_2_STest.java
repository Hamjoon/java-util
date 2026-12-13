package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ExceptionUtilities#getDeepestException(Throwable)}.
 */
public class ExceptionUtilities_getDeepestException_2_STest {

    @Test
    public void testGetDeepestException() {
        // Build a chain of exceptions: top -> middle -> root
        IllegalStateException root = new IllegalStateException("root cause");
        RuntimeException middle = new RuntimeException("middle cause", root);
        Exception top = new Exception("top level", middle);

        // The deepest exception should be the root cause
        Throwable deepest = ExceptionUtilities.getDeepestException(top);
        assertThat("The deepest exception should be the root cause", deepest, Matchers.sameInstance(root));

        // When the supplied throwable has no cause, the method should return the throwable itself
        Exception single = new Exception("single exception");
        Throwable deepestSingle = ExceptionUtilities.getDeepestException(single);
        assertThat("A throwable without a cause should be returned unchanged", deepestSingle, Matchers.sameInstance(single));
    }
}
