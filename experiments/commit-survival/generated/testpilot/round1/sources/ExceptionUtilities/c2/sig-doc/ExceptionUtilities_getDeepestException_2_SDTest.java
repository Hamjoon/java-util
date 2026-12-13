package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_getDeepestException_2_SDTest {

    @Test
    public void testGetDeepestException() {
        // Build a nested exception chain: top -> mid -> root
        Throwable root = new IllegalArgumentException("root");
        Throwable mid = new RuntimeException("mid", root);
        Throwable top = new Exception("top", mid);

        // The deepest exception should be the original root cause
        Throwable deepest = ExceptionUtilities.getDeepestException(top);
        assertSame("The deepest exception should be the original root cause", root, deepest);

        // When there is no nested cause, the method should return the same instance
        Throwable single = new NullPointerException("single");
        assertSame("A single exception without a cause should be returned unchanged",
                single, ExceptionUtilities.getDeepestException(single));

        // Null input should safely return null
        assertNull("Null input should result in null output",
                ExceptionUtilities.getDeepestException(null));
    }
}
