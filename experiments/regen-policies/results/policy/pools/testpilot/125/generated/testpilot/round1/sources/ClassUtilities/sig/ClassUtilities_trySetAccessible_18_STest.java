package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ClassUtilities#trySetAccessible(java.lang.reflect.AccessibleObject)}.
 */
public class ClassUtilities_trySetAccessible_18_STest {

    @Test
    public void testTrySetAccessible() throws Exception {
        // -----------------------------------------------------------------
        // 1. Normal case – a private field should become accessible.
        // -----------------------------------------------------------------
        class Dummy {
            private String secret = "hidden";
        }

        Field field = Dummy.class.getDeclaredField("secret");
        // Prior to calling the utility the field must not be accessible.
        assertFalse("Field should not be accessible initially", field.isAccessible());

        // Invoke the method under test.
        ClassUtilities.trySetAccessible(field);

        // After the call the field must be accessible.
        assertTrue("Field should be accessible after trySetAccessible", field.isAccessible());

        // -----------------------------------------------------------------
        // 2. Exceptional case – the AccessibleObject throws a SecurityException.
        //    The utility must swallow the exception and not propagate it.
        // -----------------------------------------------------------------
        AccessibleObject mockObject = Mockito.mock(AccessibleObject.class);
        // Configure the mock to throw a SecurityException when setAccessible(true) is invoked.
        Mockito.doThrow(new SecurityException("mocked security exception"))
               .when(mockObject).setAccessible(true);

        // The call must not throw; if it does the test will fail.
        ClassUtilities.trySetAccessible(mockObject);

        // Verify that setAccessible(true) was indeed attempted.
        Mockito.verify(mockObject).setAccessible(true);
    }
}
