package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.CoreMatchers.instanceOf;

public class TestUtil_fetchResource_3_SBTest {

    @Test
    public void testFetchResource() {
        // Verify that a known text resource can be read correctly.
        String manifest = TestUtil.fetchResource("META-INF/MANIFEST.MF");
        assertNotNull("The manifest content should not be null", manifest);
        assertThat("The manifest should contain the standard header", manifest,
                Matchers.containsString("Manifest-Version"));

        // Verify that a missing resource results in a RuntimeException with a NullPointerException cause.
        try {
            TestUtil.fetchResource("nonexistent_resource_12345.txt");
            fail("Expected RuntimeException when the resource does not exist");
        } catch (RuntimeException e) {
            // The underlying cause should be a NullPointerException because getResource returned null.
            assertThat(e.getCause(), instanceOf(NullPointerException.class));
        }
    }
}
