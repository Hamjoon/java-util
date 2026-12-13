package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassName_24_SBTest {

    @Test
    public void testGetClassName() {
        // Null input should return the literal string "null"
        assertEquals("null", ReflectionUtils.getClassName(null));

        // A standard object (String) should return its fully‑qualified class name
        assertEquals(String.class.getName(), ReflectionUtils.getClassName("sample"));

        // An instance of a custom local class should also return its fully‑qualified name
        class Dummy {}
        Dummy dummy = new Dummy();
        assertEquals(Dummy.class.getName(), ReflectionUtils.getClassName(dummy));
    }
}
