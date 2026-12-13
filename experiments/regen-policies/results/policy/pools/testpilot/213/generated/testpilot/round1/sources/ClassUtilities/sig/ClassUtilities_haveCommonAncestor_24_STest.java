package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_haveCommonAncestor_24_STest {

    @Test
    public void testHaveCommonAncestor() {
        // Same class – should be true
        assertTrue(ClassUtilities.haveCommonAncestor(String.class, String.class));

        // Direct subclass / interface implementation – should be true
        assertTrue(ClassUtilities.haveCommonAncestor(java.util.ArrayList.class, java.util.List.class));

        // Two concrete classes that share Object as ultimate ancestor – should be true
        assertTrue(ClassUtilities.haveCommonAncestor(java.util.ArrayList.class, java.util.HashMap.class));

        // Two unrelated interfaces – should be false (no common class ancestor)
        assertFalse(ClassUtilities.haveCommonAncestor(java.lang.Runnable.class, java.lang.Comparable.class));

        // Primitive type vs wrapper – should be false (primitives are not classes)
        assertFalse(ClassUtilities.haveCommonAncestor(int.class, Integer.class));
    }
}
