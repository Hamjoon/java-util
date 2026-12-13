package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_isJavaCompilerAvailable_26_SBTest {

    @Test
    public void testIsJavaCompilerAvailable() {
        // Preserve any existing value of the system property so we can restore it later.
        String original = System.getProperty("java.util.force.jre");

        try {
            // 1. Force the JRE path – the method should report that no compiler is available.
            System.setProperty("java.util.force.jre", "true");
            boolean forcedResult = ReflectionUtils.isJavaCompilerAvailable();
            assertFalse("When java.util.force.jre=true the compiler must be reported unavailable", forcedResult);

            // 2. Remove the forcing property – the method should now perform the real check.
            if (original == null) {
                System.clearProperty("java.util.force.jre");
            } else {
                System.setProperty("java.util.force.jre", original);
            }

            boolean actualResult = ReflectionUtils.isJavaCompilerAvailable();

            // The real environment may or may not have a compiler (JDK vs JRE).  We only assert that the
            // result is a boolean value (true or false) and that the call does not throw.
            assertThat("Result should be either true or false", actualResult, anyOf(is(true), is(false)));
        } finally {
            // Restore the original property value to avoid side‑effects for other tests.
            if (original == null) {
                System.clearProperty("java.util.force.jre");
            } else {
                System.setProperty("java.util.force.jre", original);
            }
        }
    }
}
