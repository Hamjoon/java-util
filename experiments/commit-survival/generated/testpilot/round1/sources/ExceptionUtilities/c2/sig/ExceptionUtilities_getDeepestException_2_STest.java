package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_getDeepestException_2_STest {

    @Test
    public void testGetDeepestException() {
        // Build a chain of exceptions: level1 -> level2 -> deep
        Throwable deep = new NullPointerException("deep");
        Throwable level2 = new RuntimeException("level2", deep);
        Throwable level1 = new IllegalArgumentException("level1", level2);

        // The deepest exception should be the original NullPointerException
        Throwable result = ExceptionUtilities.getDeepestException(level1);
        assertSame("The deepest exception should be the original cause", deep, result);

        // When there is no cause, the method should return the same throwable
        Throwable single = new IllegalStateException("single");
        assertSame("When no cause exists, the same throwable should be returned",
                single, ExceptionUtilities.getDeepestException(single));

        // Null input should safely return null (defensive programming)
        assertNull("Null input should return null", ExceptionUtilities.getDeepestException(null));
    }
}
