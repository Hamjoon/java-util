package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.tools.ToolProvider;

/**
 * Tests for {@link ReflectionUtils#isJavaCompilerAvailable()}.
 */
public class ReflectionUtils_isJavaCompilerAvailable_26_SDTest {

    @Test
    public void testIsJavaCompilerAvailable() {
        // The expected result is true when a JavaCompiler can be obtained from the ToolProvider,
        // which is the same condition used inside ReflectionUtils.isJavaCompilerAvailable().
        boolean expected = ToolProvider.getSystemJavaCompiler() != null;
        boolean actual = ReflectionUtils.isJavaCompilerAvailable();

        assertEquals("ReflectionUtils.isJavaCompilerAvailable() should reflect the presence of a JavaCompiler",
                     expected, actual);
    }
}
