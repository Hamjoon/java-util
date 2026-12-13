package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link CollectionUtilities#isSynchronized(Class)}.
 */
public class CollectionUtilities_isSynchronized_7_STest {

    @Test
    public void testIsSynchronized() {
        // Synchronized List
        List<Integer> syncList = Collections.synchronizedList(new ArrayList<>());
        assertTrue("Synchronized list class should be reported as synchronized",
                CollectionUtilities.isSynchronized(syncList.getClass()));

        // Plain (unsynchronized) List
        List<Integer> plainList = new ArrayList<>();
        assertFalse("Plain ArrayList class should NOT be reported as synchronized",
                CollectionUtilities.isSynchronized(plainList.getClass()));

        // Synchronized Map
        Map<String, String> syncMap = Collections.synchronizedMap(new HashMap<>());
        assertTrue("Synchronized map class should be reported as synchronized",
                CollectionUtilities.isSynchronized(syncMap.getClass()));

        // Synchronized Set
        Set<String> syncSet = Collections.synchronizedSet(new HashSet<>());
        assertTrue("Synchronized set class should be reported as synchronized",
                CollectionUtilities.isSynchronized(syncSet.getClass()));
    }
}
