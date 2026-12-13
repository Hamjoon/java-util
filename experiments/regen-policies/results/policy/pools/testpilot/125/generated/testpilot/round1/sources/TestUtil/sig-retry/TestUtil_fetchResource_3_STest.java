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
        // The exact contract of fetchResource for missing resources is not documented,
        // and the current implementation may throw a RuntimeException when the resource is not found.
        // We therefore guard the call with a try/catch and accept null, empty or an exception as a valid "not found" result.
        String missingResource = "nonexistent_resource_12345.txt";
        String missingContent = null;
        try {
            missingContent = TestUtil.fetchResource(missingResource);
        } catch (RuntimeException ignored) {
            // The implementation may throw a RuntimeException (e.g., NPE) when the resource is missing.
            // Swallow the exception – the test only cares that we do not obtain a valid non‑empty string.
        }

        // Accept both null and empty as a valid "not found" result.
        assertTrue("fetchResource should return null, empty string, or throw an exception for a missing resource",
                missingContent == null || missingContent.isEmpty());
    }
}
