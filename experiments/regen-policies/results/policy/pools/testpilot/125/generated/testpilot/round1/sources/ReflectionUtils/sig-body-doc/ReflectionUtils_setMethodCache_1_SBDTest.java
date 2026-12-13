package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Map;
import org.mockito.ArgumentCaptor;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReflectionUtils_setMethodCache_1_SBDTest {

    /** Simple class used for method‑lookup testing. */
    private static class TestClass {
        public void foo() { /* no‑op */ }
    }

    @Test
    public void testSetMethodCache() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a mock cache and install it via the public API.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Object, Method> mockCache = (Map<Object, Method>) mock(Map.class);
        ReflectionUtils.setMethodCache(mockCache);

        // --------------------------------------------------------------------
        // Act – request a method; this should cause the cache to be populated.
        // --------------------------------------------------------------------
        Method lookedUp = ReflectionUtils.getMethod(TestClass.class, "foo", new Class[0]);

        // --------------------------------------------------------------------
        // Assert – the returned Method is the expected one.
        // --------------------------------------------------------------------
        assertEquals(TestClass.class.getMethod("foo"), lookedUp);

        // --------------------------------------------------------------------
        // Verify that the cache received a put() with the correct Method.
        // --------------------------------------------------------------------
        ArgumentCaptor<Object> keyCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Method> methodCaptor = ArgumentCaptor.forClass(Method.class);
        verify(mockCache).put(keyCaptor.capture(), methodCaptor.capture());

        assertNotNull("Cache key must not be null", keyCaptor.getValue());
        assertEquals("Cache must store the looked‑up method", lookedUp, methodCaptor.getValue());

        // --------------------------------------------------------------------
        // Act again – the same lookup should hit the cache (no additional put).
        // --------------------------------------------------------------------
        reset(mockCache); // clear previous interactions
        Method secondLookup = ReflectionUtils.getMethod(TestClass.class, "foo", new Class[0]);

        // --------------------------------------------------------------------
        // Verify cache usage on the second call.
        // --------------------------------------------------------------------
        assertEquals("Second lookup must return the same Method instance", lookedUp, secondLookup);
        verify(mockCache).get(any());
        verify(mockCache, never()).put(any(), any());
    }
}
