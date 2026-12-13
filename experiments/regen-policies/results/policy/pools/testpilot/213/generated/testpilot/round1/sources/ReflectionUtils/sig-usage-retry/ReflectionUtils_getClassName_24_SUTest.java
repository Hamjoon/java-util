package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassName_24_SUTest {

    /** Simple static inner class used to verify handling of inner class names. */
    static class DummyInner {}

    @Test
    public void testGetClassName() {
        // 1. Regular object – should return the fully‑qualified class name.
        String str = "hello world";
        assertEquals("java.lang.String", ReflectionUtils.getClassName(str));

        // 2. Primitive array – Java uses the internal name syntax for arrays.
        int[] intArray = new int[3];
        assertEquals("[I", ReflectionUtils.getClassName(intArray));

        // 3. Object array – also uses internal name syntax.
        String[] strArray = new String[2];
        assertEquals("[Ljava.lang.String;", ReflectionUtils.getClassName(strArray));

        // 4. Null reference – the utility returns the string "null" for a null argument.
        assertEquals("null", ReflectionUtils.getClassName(null));

        // 5. Static inner class – should return the canonical name including the outer class.
        DummyInner inner = new DummyInner();
        assertEquals(DummyInner.class.getName(), ReflectionUtils.getClassName(inner));
    }
}
