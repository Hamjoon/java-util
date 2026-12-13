package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.ArrayList;
import java.util.LinkedList;

import static org.junit.Assert.*;

public class ClassUtilities_removePermanentClassAlias_3_SBUTest {

    @Test
    public void testRemovePermanentClassAlias() throws Exception {
        // Ensure a clean state before the test
        ClassUtilities.removePermanentClassAlias("myArrayListAlias");
        ClassUtilities.removePermanentClassAlias("myLinkedListAlias");

        // Add two distinct permanent aliases
        ClassUtilities.addPermanentClassAlias(ArrayList.class, "myArrayListAlias");
        ClassUtilities.addPermanentClassAlias(LinkedList.class, "myLinkedListAlias");

        // Verify both aliases resolve correctly
        assertEquals(ArrayList.class, ClassUtilities.forName("myArrayListAlias", null));
        assertEquals(LinkedList.class, ClassUtilities.forName("myLinkedListAlias", null));

        // Remove only the ArrayList alias
        ClassUtilities.removePermanentClassAlias("myArrayListAlias");

        // The removed alias should no longer be resolvable
        assertNull("Removed alias should return null", ClassUtilities.forName("myArrayListAlias", null));

        // The other alias must still resolve correctly
        assertEquals(LinkedList.class, ClassUtilities.forName("myLinkedListAlias", null));

        // Clean up: remove the remaining alias to avoid side‑effects for other tests
        ClassUtilities.removePermanentClassAlias("myLinkedListAlias");
    }
}
