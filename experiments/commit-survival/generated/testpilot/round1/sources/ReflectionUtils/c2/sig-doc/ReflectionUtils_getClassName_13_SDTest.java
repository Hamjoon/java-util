package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ReflectionUtils#getClassName(Object)}.
 */
public class ReflectionUtils_getClassName_13_SDTest {

    @Test
    public void testGetClassName() {
        // 1. Null input should return the literal string "null"
        assertEquals("null", ReflectionUtils.getClassName(null));

        // 2. A normal object should return its exact runtime class name
        String sample = "hello world";
        assertEquals(String.class.getName(), ReflectionUtils.getClassName(sample));

        // 3. An array should return the JVM internal name for the array type
        int[] intArray = {1, 2, 3};
        assertEquals(intArray.getClass().getName(), ReflectionUtils.getClassName(intArray));

        // 4. A Mockito mock (dynamic proxy) should return a class name that contains a proxy marker
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        String mockName = ReflectionUtils.getClassName(mockRunnable);
        assertThat(mockName, Matchers.anyOf(
                Matchers.containsString("$Proxy"),
                Matchers.containsString("$MockitoMock$"),
                Matchers.containsString("CGLIB")
        ));

        // 5. An instance of a local inner class should return its fully‑qualified name
        class Inner {}
        Inner inner = new Inner();
        assertEquals(inner.getClass().getName(), ReflectionUtils.getClassName(inner));
    }
}
