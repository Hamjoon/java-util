package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ClassUtilities_trySetAccessible_18_SBTest {

    // Simple class with a private method to be used for reflection
    private static class Dummy {
        private void hidden() { /* no‑op */ }
    }

    @Test
    public void testTrySetAccessible() throws Exception {
        // ------------------------------------------------------------
        // 1. Normal behaviour – the AccessibleObject should become accessible
        // ------------------------------------------------------------
        Method privateMethod = Dummy.class.getDeclaredMethod("hidden");
        // ensure it starts as not accessible (pre‑Java 9 behaviour)
        assertFalse("Method should initially be not accessible", privateMethod.isAccessible());

        // invoke the utility method
        ClassUtilities.trySetAccessible(privateMethod);

        // after the call the method must be accessible
        assertTrue("Method should be made accessible", privateMethod.isAccessible());

        // ------------------------------------------------------------
        // 2. Exceptional behaviour – setAccessible throws, but the utility swallows it
        // ------------------------------------------------------------
        AccessibleObject mockObject = mock(AccessibleObject.class);
        // configure the mock to throw a SecurityException when setAccessible(true) is called
        doThrow(new SecurityException("simulated security restriction"))
                .when(mockObject).setAccessible(true);

        // The utility should NOT propagate the exception
        try {
            ClassUtilities.trySetAccessible(mockObject);
        } catch (Exception e) {
            fail("trySetAccessible should swallow exceptions, but threw: " + e);
        }

        // Verify that setAccessible(true) was indeed invoked on the mock
        verify(mockObject, times(1)).setAccessible(true);
    }
}
