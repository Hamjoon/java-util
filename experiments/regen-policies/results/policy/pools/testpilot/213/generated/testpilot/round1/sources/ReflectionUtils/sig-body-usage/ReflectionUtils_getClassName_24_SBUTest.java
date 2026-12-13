package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReflectionUtils#getClassName(Object)}.
 */
public class ReflectionUtils_getClassName_24_SBUTest {

    @Test
    public void testGetClassName() {
        // Null input should return the literal string "null"
        assertThat(ReflectionUtils.getClassName(null), Matchers.equalTo("null"));

        // Simple object (String) should return its fully‑qualified class name
        String sample = "hello";
        assertThat(ReflectionUtils.getClassName(sample), Matchers.equalTo(String.class.getName()));

        // Primitive wrapper (Integer) should also return its class name
        Integer number = 42;
        assertThat(ReflectionUtils.getClassName(number), Matchers.equalTo(Integer.class.getName()));

        // Array object should return the JVM internal name for arrays
        int[] intArray = new int[5];
        assertThat(ReflectionUtils.getClassName(intArray), Matchers.equalTo(intArray.getClass().getName()));

        // Anonymous inner class instance
        Object anon = new Object() {};
        assertThat(ReflectionUtils.getClassName(anon), Matchers.equalTo(anon.getClass().getName()));
    }
}
