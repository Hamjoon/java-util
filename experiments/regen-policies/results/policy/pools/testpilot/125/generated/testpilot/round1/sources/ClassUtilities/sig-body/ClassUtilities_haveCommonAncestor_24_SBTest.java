package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ClassUtilities#haveCommonAncestor(Class, Class)}.
 */
public class ClassUtilities_haveCommonAncestor_24_SBTest {

    @Test
    public void testHaveCommonAncestor() {
        // Positive cases – reference types always share at least Object,
        // and interfaces/classes that are related share a more specific ancestor.
        assertTrue("Integer and Number should have a common ancestor",
                ClassUtilities.haveCommonAncestor(Integer.class, Number.class));

        assertTrue("ArrayList and List should have a common ancestor (List)",
                ClassUtilities.haveCommonAncestor(ArrayList.class, List.class));

        assertTrue("String and Object should have a common ancestor (Object)",
                ClassUtilities.haveCommonAncestor(String.class, Object.class));

        // Negative cases – primitive types do not share a common supertype.
        assertFalse("int and double should NOT have a common ancestor",
                ClassUtilities.haveCommonAncestor(int.class, double.class));

        assertFalse("int and Integer should NOT have a common ancestor",
                ClassUtilities.haveCommonAncestor(int.class, Integer.class));
    }
}
