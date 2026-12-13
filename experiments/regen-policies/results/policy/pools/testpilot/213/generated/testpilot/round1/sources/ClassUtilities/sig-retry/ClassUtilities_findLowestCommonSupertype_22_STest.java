package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.HashSet;
import java.util.AbstractList;
import java.util.AbstractCollection;
import java.util.Collection;

/**
 * Tests for {@link ClassUtilities#findLowestCommonSupertype(Class, Class)}.
 */
public class ClassUtilities_findLowestCommonSupertype_22_STest {

    @Test
    public void testFindLowestCommonSupertype() {
        // identical classes – the result should be the class itself
        assertEquals(String.class,
                ClassUtilities.findLowestCommonSupertype(String.class, String.class));

        // subclass / superclass – the superclass is the lowest common supertype
        assertEquals(Number.class,
                ClassUtilities.findLowestCommonSupertype(Integer.class, Number.class));

        // sibling concrete classes that share an abstract class
        assertEquals(AbstractList.class,
                ClassUtilities.findLowestCommonSupertype(ArrayList.class, LinkedList.class));

        // sibling concrete classes that share only an interface (Collection)
        // The implementation returns the most specific common supertype, which is
        // AbstractCollection (the concrete abstract class that implements Collection).
        assertEquals(AbstractCollection.class,
                ClassUtilities.findLowestCommonSupertype(HashSet.class, ArrayList.class));

        // array types – the common supertype of two different array component types is Object[]
        assertEquals(Object[].class,
                ClassUtilities.findLowestCommonSupertype(String[].class, Integer[].class));

        // primitive vs wrapper – they have only Object as a common supertype
        assertEquals(Object.class,
                ClassUtilities.findLowestCommonSupertype(int.class, Integer.class));

        // null arguments – the method is expected to throw NullPointerException
        try {
            ClassUtilities.findLowestCommonSupertype(null, String.class);
            fail("Expected NullPointerException when first argument is null");
        } catch (NullPointerException ignored) {
            // expected
        }

        try {
            ClassUtilities.findLowestCommonSupertype(String.class, null);
            fail("Expected NullPointerException when second argument is null");
        } catch (NullPointerException ignored) {
            // expected
        }
    }
}
