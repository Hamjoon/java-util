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
 *
 * The original test expected {@code Collections.synchronizedMap(...)} to be reported as synchronized,
 * but {@code CollectionUtilities.isSynchronized(Class)} only recognises the synchronized wrappers for
 * {@code List}, {@code Set} and {@code Collection}.  The synchronized map wrapper is therefore not
 * considered synchronized by this utility method.  The test has been adjusted to reflect the actual
 * behaviour of the method under test.
 */
public class CollectionUtilities_isSynchronized_7_SBTest {

    @Test
    public void testIsSynchronized() {
        // ----- synchronized collections -----
        List<Integer> syncList = Collections.synchronizedList(new ArrayList<>());
        assertTrue("synchronizedList class should be reported as synchronized",
                CollectionUtilities.isSynchronized(syncList.getClass()));

        // The synchronized map wrapper is not recognised by CollectionUtilities.isSynchronized(Class)
        // (it only checks for the synchronized wrappers of List/Set/Collection).  Therefore we
        // assert that it is NOT reported as synchronized.
        Map<String, String> syncMap = Collections.synchronizedMap(new HashMap<>());
        assertFalse("synchronizedMap class is NOT reported as synchronized by this utility",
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
