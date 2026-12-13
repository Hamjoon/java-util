package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class TestUtil_fetchResource_3_STest {

    @Test
    public void testFetchResource() {
        // 1. Verify that passing a null name results in an exception (IllegalArgumentException or NPE)
        try {
            TestUtil.fetchResource(null);
            fail("Expected an exception when resource name is null");
        } catch (IllegalArgumentException | NullPointerException expected) {
            // Expected – the method should reject a null argument.
        }

        // 2. Verify that a known class‑path resource can be fetched and returns non‑empty content.
        // Use an absolute resource path (leading slash) to ensure the class‑loader can locate it.
        String resourcePath = "/com/cedarsoftware/util/TestUtil.class";
        String content = TestUtil.fetchResource(resourcePath);
        assertNotNull("fetchResource should return a non‑null string for an existing resource", content);
        assertThat("Returned content should not be empty", content.length(), Matchers.greaterThan(0));
    }
}
