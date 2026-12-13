package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_isJavaCompilerAvailable_26_STest {

    @Test
    public void testIsJavaCompilerAvailable() {
        // The method should return true when the runtime includes the Java compiler (javax.tools.JavaCompiler).
        // This is the case for a standard JDK. If the test runs on a JRE without tools.jar,
        // the method would return false, and the assertion would fail, indicating the environment limitation.
        boolean available = ReflectionUtils.isJavaCompilerAvailable();
        assertTrue("Java compiler should be available in the test environment", available);
    }
}
