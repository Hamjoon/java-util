package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassName_13_STest {

    /** Simple static inner class used for testing class‑name resolution of user‑defined types. */
    static class Dummy {}

    @Test
    public void testGetClassName() {
        // 1. Normal object – should return the fully‑qualified class name.
        String str = "hello";
        assertEquals("java.lang.String", ReflectionUtils.getClassName(str));

        // 2. Null reference – the utility method is expected to return the literal "null".
        assertEquals("null", ReflectionUtils.getClassName(null));

        // 3. Primitive array – the JVM uses a special notation for array class names.
        int[] intArray = new int[3];
        assertEquals("[I", ReflectionUtils.getClassName(intArray));

        // 4. Object array – also uses the JVM's internal array notation.
        String[] strArray = new String[2];
        assertEquals("[Ljava.lang.String;", ReflectionUtils.getClassName(strArray));

        // 5. User‑defined static inner class – should return its fully‑qualified name.
        Dummy dummy = new Dummy();
        assertEquals(Dummy.class.getName(), ReflectionUtils.getClassName(dummy));
    }
}
