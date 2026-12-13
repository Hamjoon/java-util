package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_haveCommonAncestor_24_STest {

    @Test
    public void testHaveCommonAncestor() {
        // Direct ancestor relationship – should be true
        assertTrue("Integer and Number share Number as ancestor",
                ClassUtilities.haveCommonAncestor(Integer.class, Number.class));

        // Unrelated concrete classes – they share Object as the ultimate ancestor
        assertTrue("String and Integer share Object as ancestor",
                ClassUtilities.haveCommonAncestor(String.class, Integer.class));

        // Primitive type vs wrapper – primitives have no class hierarchy, should be false
        assertFalse("int (primitive) and Integer do not share a common ancestor",
                ClassUtilities.haveCommonAncestor(int.class, Integer.class));

        // Interface and implementing class – should be true
        assertTrue("ArrayList implements List, so they share List as ancestor",
                ClassUtilities.haveCommonAncestor(java.util.ArrayList.class, java.util.List.class));

        // Two unrelated interfaces – they do NOT share a common ancestor according to the current implementation
        assertFalse("Runnable and Comparable do not share a common ancestor",
                ClassUtilities.haveCommonAncestor(Runnable.class, Comparable.class));
    }
}
