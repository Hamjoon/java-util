package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_fetchResource_3_STest {

    @Test
    public void testFetchResource_missingResourceThrowsRuntimeException() {
        // The current implementation of TestUtil.fetchResource(String) throws a
        // RuntimeException (wrapping a NullPointerException) when the resource
        // cannot be found. The test therefore verifies that this exception is
        // thrown and that its cause is a NullPointerException.
        try {
            TestUtil.fetchResource("this_resource_does_not_exist_12345.txt");
            fail("Expected a RuntimeException to be thrown when the resource is missing");
        } catch (RuntimeException e) {
            // Verify that the underlying cause is a NullPointerException,
            // which matches the observed failure.
            assertNotNull("RuntimeException should have a cause", e.getCause());
            assertTrue("Cause should be a NullPointerException",
                    e.getCause() instanceof NullPointerException);
        }
    }
}
