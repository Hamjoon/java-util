package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.*;

public class CollectionUtilities_isSynchronized_7_SBTest {

    @Test
    public void testIsSynchronized() {
        // Synchronized List should be reported as synchronized
        List<Integer> syncList = Collections.synchronizedList(new ArrayList<>());
        assertTrue("Synchronized list class should be recognized as synchronized",
                CollectionUtilities.isSynchronized(syncList.getClass()));

        // Regular (unsynchronized) List should not be reported as synchronized
        List<Integer> arrayList = new ArrayList<>();
        assertFalse("Plain ArrayList class should not be recognized as synchronized",
                CollectionUtilities.isSynchronized(arrayList.getClass()));

        // Synchronized Set should be reported as synchronized
        Set<String> syncSet = Collections.synchronizedSet(new HashSet<>());
        assertTrue("Synchronized set class should be recognized as synchronized",
                CollectionUtilities.isSynchronized(syncSet.getClass()));

        // Null argument must throw NullPointerException
        try {
            CollectionUtilities.isSynchronized(null);
            fail("Expected NullPointerException when targetType is null");
        } catch (NullPointerException e) {
            // expected exception
        }
    }
}
