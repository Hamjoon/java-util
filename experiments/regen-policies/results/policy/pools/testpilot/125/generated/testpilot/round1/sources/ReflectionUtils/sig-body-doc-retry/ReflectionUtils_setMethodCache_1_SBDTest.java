package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodCache_1_SBDTest {

    /** Simple class used for method‑lookup testing. */
    private static class TestClass {
        public void foo() { /* no‑op */ }
    }

    @Test
    public void testSetMethodCache() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a real cache and install it via the public API.
        // --------------------------------------------------------------------
        Map<Object, Method> realCache = new ConcurrentHashMap<>();
        ReflectionUtils.setMethodCache(realCache);

        // --------------------------------------------------------------------
        // Act – request a method; this should cause the cache to be populated.
        // --------------------------------------------------------------------
        Method lookedUp = ReflectionUtils.getMethod(TestClass.class, "foo", new Class[0]);

        // --------------------------------------------------------------------
        // Assert – the returned Method is the expected one.
        // --------------------------------------------------------------------
        assertEquals(TestClass.class.getMethod("foo"), lookedUp);

        // --------------------------------------------------------------------
        // Verify that the cache now contains the looked‑up method.
        // --------------------------------------------------------------------
        assertFalse("Cache should contain at least one entry after lookup", realCache.isEmpty());
        assertTrue("Cache must contain the looked‑up method", realCache.containsValue(lookedUp));

        // --------------------------------------------------------------------
        // Act again – the same lookup should hit the cache (no new entry added).
        // --------------------------------------------------------------------
        int sizeBefore = realCache.size();
        Method secondLookup = ReflectionUtils.getMethod(TestClass.class, "foo", new Class[0]);

        // --------------------------------------------------------------------
        // Verify cache usage on the second call.
        // --------------------------------------------------------------------
        assertEquals("Second lookup must return the same Method instance", lookedUp, secondLookup);
        assertEquals("Cache size must remain unchanged after a cache hit", sizeBefore, realCache.size());
    }
}
