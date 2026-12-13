package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link CollectionUtilities#size(Collection)}.
 */
public class CollectionUtilities_size_3_SDTest {

    @Test
    public void testSize() {
        // null collection should return 0
        assertEquals("Null collection should have size 0", 0, CollectionUtilities.size(null));

        // empty collection should return 0
        Collection<String> empty = Collections.emptyList();
        assertEquals("Empty collection should have size 0", 0, CollectionUtilities.size(empty));

        // collection with elements should return the correct size
        Collection<Integer> numbers = new ArrayList<>();
        numbers.add(1);
        numbers.add(2);
        numbers.add(3);
        assertEquals("Collection with three elements should have size 3", 3, CollectionUtilities.size(numbers));

        // verify that the method works with a mocked collection (size() should be called once)
        @SuppressWarnings("unchecked")
        Collection<Object> mockCol = (Collection<Object>) Mockito.mock(Collection.class);
        Mockito.when(mockCol.size()).thenReturn(42);
        int result = CollectionUtilities.size(mockCol);
        assertEquals("Mocked collection should return the stubbed size", 42, result);
        Mockito.verify(mockCol, Mockito.times(1)).size();

        // use a CollectionsWrapper to ensure the utility works with wrapped collections
        Collection<String> wrapped = CollectionsWrappers.wrap(Collections.singletonList("test"));
        assertThat("Wrapped collection should report size 1", CollectionUtilities.size(wrapped), Matchers.is(1));
    }
}
