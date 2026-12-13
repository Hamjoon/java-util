package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_haveCommonAncestor_24_STest {

    @Test
    public void testHaveCommonAncestor() {
        // Same class – only Object is common, which is ignored by the implementation
        assertFalse(ClassUtilities.haveCommonAncestor(String.class, String.class));

        // Direct subclass / interface implementation – only Object is common, ignored
        assertFalse(ClassUtilities.haveCommonAncestor(java.util.ArrayList.class, java.util.List.class));

        // Two concrete classes that share only Object as ultimate ancestor – ignored
        assertFalse(ClassUtilities.haveCommonAncestor(java.util.ArrayList.class, java.util.HashMap.class));

        // Two unrelated interfaces – no common class ancestor
        assertFalse(ClassUtilities.haveCommonAncestor(java.lang.Runnable.class, java.lang.Comparable.class));

        // Primitive type vs wrapper – primitives are not classes
        assertFalse(ClassUtilities.haveCommonAncestor(int.class, Integer.class));

        // Positive cases: a true common superclass other than Object
        assertTrue(ClassUtilities.haveCommonAncestor(java.util.ArrayList.class, java.util.AbstractList.class));
        assertTrue(ClassUtilities.haveCommonAncestor(java.lang.Integer.class, java.lang.Number.class));
    }
}
