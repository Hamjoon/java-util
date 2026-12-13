package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_fetchResource_3_STest {

    @Test
    public void testFetchResource() {
        // 1. Verify that a known class file can be fetched as a resource.
        // The TestUtil class itself is guaranteed to be on the classpath.
        String classResource = "com/cedarsoftware/util/TestUtil.class";
        String classContent = TestUtil.fetchResource(classResource);
        assertNotNull("fetchResource should return a non‑null string for an existing resource", classContent);
        assertFalse("Content of the class file should not be empty", classContent.isEmpty());

        // 2. Verify that a non‑existent resource yields null (or an empty string depending on implementation).
        // The exact contract of fetchResource for missing resources is not documented, so we accept either null or empty.
        String missingResource = "nonexistent_resource_12345.txt";
        String missingContent = TestUtil.fetchResource(missingResource);
        // Accept both null and empty as a valid "not found" result.
        assertTrue("fetchResource should return null or empty string for a missing resource",
                missingContent == null || missingContent.isEmpty());
    }
}
