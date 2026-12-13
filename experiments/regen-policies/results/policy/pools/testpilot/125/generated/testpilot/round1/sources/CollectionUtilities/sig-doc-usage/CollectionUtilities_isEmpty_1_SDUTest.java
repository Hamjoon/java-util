package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.*;

public class CollectionUtilities_isEmpty_1_SDUTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null collection must be reported as empty", CollectionUtilities.isEmpty(null));

        // empty collection
        List<String> emptyList = Collections.emptyList();
        assertTrue("empty list must be reported as empty", CollectionUtilities.isEmpty(emptyList));

        // non‑empty collection
        List<Integer> numbers = new ArrayList<>(Arrays.asList(1, 2, 3));
        assertFalse("non‑empty list must be reported as not empty", CollectionUtilities.isEmpty(numbers));

        // verify that the method does not modify the collection
        int sizeBefore = numbers.size();
        CollectionUtilities.isEmpty(numbers);
        assertEquals("isEmpty must not alter the collection", sizeBefore, numbers.size());

        // also test with a collection that is a view (unmodifiable)
        Collection<Integer> unmodifiable = Collections.unmodifiableCollection(numbers);
        assertFalse("unmodifiable non‑empty collection must be reported as not empty",
                CollectionUtilities.isEmpty(unmodifiable));

        // and with an unmodifiable empty collection
        Collection<String> unmodifiableEmpty = Collections.unmodifiableCollection(Collections.emptyList());
        assertTrue("unmodifiable empty collection must be reported as empty",
                CollectionUtilities.isEmpty(unmodifiableEmpty));
    }
}
