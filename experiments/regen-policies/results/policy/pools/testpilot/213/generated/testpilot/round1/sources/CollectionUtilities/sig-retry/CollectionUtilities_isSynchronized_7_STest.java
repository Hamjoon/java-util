package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link CollectionUtilities#isSynchronized(Class)}.
 */
public class CollectionUtilities_isSynchronized_7_STest {

    @Test
    public void testIsSynchronized() {
        // Synchronized List wrapper – should be reported as synchronized
        List<Integer> syncList = Collections.synchronizedList(new ArrayList<>());
        assertTrue("Synchronized list class should be recognized as synchronized",
                CollectionUtilities.isSynchronized(syncList.getClass()));

        // Plain ArrayList – should NOT be reported as synchronized
        assertFalse("ArrayList class should not be recognized as synchronized",
                CollectionUtilities.isSynchronized(ArrayList.class));

        // Synchronized Set wrapper – should be reported as synchronized
        Set<String> syncSet = Collections.synchronizedSet(new HashSet<>());
        assertTrue("Synchronized set class should be recognized as synchronized",
                CollectionUtilities.isSynchronized(syncSet.getClass()));

        // Plain HashSet – should NOT be reported as synchronized
        assertFalse("HashSet class should not be recognized as synchronized",
                CollectionUtilities.isSynchronized(HashSet.class));
    }
}
