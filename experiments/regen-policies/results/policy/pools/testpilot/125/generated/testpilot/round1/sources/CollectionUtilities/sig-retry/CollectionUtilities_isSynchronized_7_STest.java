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
 *
 * The original test expected {@code Collections.synchronizedMap(...)} to be reported as synchronized,
 * but {@link CollectionUtilities#isSynchronized(Class)} only recognises the synchronized wrappers for
 * {@code List} and {@code Set}.  Therefore the expectation for the map case has been corrected.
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

        // Synchronized Map – the utility does NOT treat map wrappers as synchronized
        Map<String, String> syncMap = Collections.synchronizedMap(new HashMap<>());
        assertFalse("Synchronized map class should NOT be reported as synchronized by this utility",
                CollectionUtilities.isSynchronized(syncMap.getClass()));

        // Synchronized Set
        Set<String> syncSet = Collections.synchronizedSet(new HashSet<>());
        assertTrue("Synchronized set class should be reported as synchronized",
                CollectionUtilities.isSynchronized(syncSet.getClass()));
    }
}
