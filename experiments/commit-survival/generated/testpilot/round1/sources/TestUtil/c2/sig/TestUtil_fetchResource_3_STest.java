// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.util.TestUtil
// public static String fetchResource(String name)
public class TestUtil_fetchResource_3_STest {

    @Test
    public void testFetchResource() {
        // -------------------------------------------------
        // 1. Verify that a known class‑file resource can be read.
        // -------------------------------------------------
        String knownResource = "com/cedarsoftware/util/TestUtil.class";
        String knownContent = TestUtil.fetchResource(knownResource);
        assertNotNull("fetchResource should return a non‑null string for an existing resource", knownContent);
        assertTrue("The returned content for an existing resource should not be empty",
                knownContent.length() > 0);

        // -------------------------------------------------
        // 2. Verify behaviour for a missing resource.
        //    The contract of fetchResource is not documented here,
        //    so we accept either a null/empty result or an
        //    IllegalArgumentException.
        // -------------------------------------------------
        String missingResource = "nonexistent/resource/does/not/exist.txt";
        try {
            String missingContent = TestUtil.fetchResource(missingResource);
            // If no exception is thrown, the method should return null or an empty string.
            assertTrue("Missing resource should yield null or empty string",
                    missingContent == null || missingContent.isEmpty());
        } catch (Exception e) {
            // If an exception is thrown, it should be an IllegalArgumentException.
            assertThat("Exception for missing resource should be IllegalArgumentException",
                    e, Matchers.instanceOf(IllegalArgumentException.class));
        }
    }
}
