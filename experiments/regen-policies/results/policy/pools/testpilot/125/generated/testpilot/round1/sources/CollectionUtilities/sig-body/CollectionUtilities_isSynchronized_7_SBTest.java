package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link CollectionUtilities#isSynchronized(Class)}.
 */
public class CollectionUtilities_isSynchronized_7_SBTest {

    @Test
    public void testIsSynchronized() {
        // ----- synchronized collections -----
        List<Integer> syncList = Collections.synchronizedList(new ArrayList<>());
        assertTrue("synchronizedList class should be reported as synchronized",
                CollectionUtilities.isSynchronized(syncList.getClass()));

        Map<String, String> syncMap = Collections.synchronizedMap(new HashMap<>());
        assertTrue("synchronizedMap class should be reported as synchronized",
                CollectionUtilities.isSynchronized(syncMap.getClass()));

        // ----- non‑synchronized collections -----
        List<Integer> arrayList = new ArrayList<>();
        assertFalse("ArrayList class should NOT be reported as synchronized",
                CollectionUtilities.isSynchronized(arrayList.getClass()));

        Map<String, String> hashMap = new HashMap<>();
        assertFalse("HashMap class should NOT be reported as synchronized",
                CollectionUtilities.isSynchronized(hashMap.getClass()));

        // ----- null argument -----
        try {
            CollectionUtilities.isSynchronized(null);
            fail("Calling isSynchronized(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
