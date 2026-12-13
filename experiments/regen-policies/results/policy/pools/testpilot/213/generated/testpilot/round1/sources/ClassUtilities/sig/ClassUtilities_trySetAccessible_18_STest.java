package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ClassUtilities_trySetAccessible_18_STest {

    // Simple target class with a private method to be accessed via reflection.
    private static class TestTarget {
        private String secret() {
            return "secret";
        }
    }

    @Test
    public void testTrySetAccessible() throws Exception {
        // Arrange: obtain the private method via reflection.
        Method secretMethod = TestTarget.class.getDeclaredMethod("secret");
        // Pre‑condition: the method should not be accessible before we call the utility.
        assertFalse("Method should initially be non‑accessible", secretMethod.isAccessible());

        // Act: invoke the utility that attempts to make the method accessible.
        ClassUtilities.trySetAccessible(secretMethod);

        // Assert: the method is now accessible and can be invoked successfully.
        assertTrue("Method should be made accessible by trySetAccessible", secretMethod.isAccessible());

        TestTarget instance = new TestTarget();
        Object result = secretMethod.invoke(instance);
        assertEquals("secret", result);
    }
}
