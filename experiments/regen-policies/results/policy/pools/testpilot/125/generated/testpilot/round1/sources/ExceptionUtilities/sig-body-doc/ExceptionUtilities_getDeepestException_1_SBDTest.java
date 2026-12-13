package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;

/**
 * Tests for {@link ExceptionUtilities#getDeepestException(Throwable)}.
 */
public class ExceptionUtilities_getDeepestException_1_SBDTest {

    @Test
    public void testGetDeepestException() {
        // Build a nested exception chain: top -> middle -> deepest
        IOException deepest = new IOException("deepest cause");
        RuntimeException middle = new RuntimeException("middle cause", deepest);
        IllegalArgumentException top = new IllegalArgumentException("top cause", middle);

        // 1. The deepest exception should be returned for a multi‑level chain
        Throwable result = ExceptionUtilities.getDeepestException(top);
        assertSame("The deepest exception should be returned", deepest, result);
        assertEquals("Message of deepest exception should match", "deepest cause", result.getMessage());

        // 2. When the supplied throwable has no cause, it should be returned unchanged
        IllegalStateException single = new IllegalStateException("single level");
        Throwable singleResult = ExceptionUtilities.getDeepestException(single);
        assertSame("A throwable without a cause should be returned as‑is", single, singleResult);
        assertEquals("Message should be preserved", "single level", singleResult.getMessage());
    }
}
