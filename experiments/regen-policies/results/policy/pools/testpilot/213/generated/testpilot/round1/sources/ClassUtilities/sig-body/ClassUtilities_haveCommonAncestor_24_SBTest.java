package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_haveCommonAncestor_24_SBTest {

    @Test
    public void testHaveCommonAncestor() {
        // Same class – obviously shares itself
        assertTrue(ClassUtilities.haveCommonAncestor(String.class, String.class));

        // Subclass / superclass relationship – shares the superclass
        assertTrue(ClassUtilities.haveCommonAncestor(Integer.class, Number.class));

        // Two completely unrelated concrete classes – share Object
        assertTrue(ClassUtilities.haveCommonAncestor(String.class, Integer.class));

        // Two interfaces – share Object as the ultimate supertype
        assertTrue(ClassUtilities.haveCommonAncestor(Runnable.class, java.io.Serializable.class));

        // Primitive types – primitives are not classes, should have no common ancestor
        assertFalse(ClassUtilities.haveCommonAncestor(int.class, double.class));

        // Array types – share Object (and possibly Object[])
        assertTrue(ClassUtilities.haveCommonAncestor(String[].class, Integer[].class));

        // Null arguments – method should handle null gracefully (treated as no common ancestor)
        assertFalse(ClassUtilities.haveCommonAncestor(null, String.class));
        assertFalse(ClassUtilities.haveCommonAncestor(String.class, null));
        assertFalse(ClassUtilities.haveCommonAncestor(null, null));
    }
}
