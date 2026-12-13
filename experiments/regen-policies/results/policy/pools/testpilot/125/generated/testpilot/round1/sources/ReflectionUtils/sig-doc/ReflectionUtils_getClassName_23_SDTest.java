package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getClassName_23_SDTest {

    @Test
    public void testGetClassName() {
        // Normal object – should return the fully‑qualified class name
        String str = "hello world";
        assertEquals("java.lang.String", ReflectionUtils.getClassName(str));

        // Null object – should return the literal string "null"
        assertEquals("null", ReflectionUtils.getClassName(null));

        // Anonymous inner class – name should contain the enclosing test class name
        Object anon = new Object() {};
        String anonName = ReflectionUtils.getClassName(anon);
        // The name will be something like com.cedarsoftware.util.ReflectionUtils_getClassName_23_SDTest$1
        assertThat(anonName, startsWith(ReflectionUtils_getClassName_23_SDTest.class.getName()));
    }
}
