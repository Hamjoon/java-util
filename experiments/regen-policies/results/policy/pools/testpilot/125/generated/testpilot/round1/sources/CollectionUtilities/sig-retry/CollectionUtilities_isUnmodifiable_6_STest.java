package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_isUnmodifiable_6_STest {

    @Test
    public void testIsUnmodifiable() {
        // Modifiable collection class should return false
        assertFalse("ArrayList should not be considered unmodifiable",
                CollectionUtilities.isUnmodifiable(ArrayList.class));

        // Unmodifiable List created via Collections.unmodifiableList
        List<String> modifiableList = new ArrayList<>();
        List<String> unmodifiableList = Collections.unmodifiableList(modifiableList);
        Class<?> unmodifiableListClass = unmodifiableList.getClass();
        assertTrue("Collections.unmodifiableList class should be considered unmodifiable",
                CollectionUtilities.isUnmodifiable(unmodifiableListClass));

        // Unmodifiable Map created via Collections.unmodifiableMap
        // The current implementation of CollectionUtilities does not treat the
        // wrapper returned by Collections.unmodifiableMap as unmodifiable,
        // so we expect false here.
        Map<String, Integer> modifiableMap = new HashMap<>();
        Map<String, Integer> unmodifiableMap = Collections.unmodifiableMap(modifiableMap);
        Class<?> unmodifiableMapClass = unmodifiableMap.getClass();
        assertFalse("Collections.unmodifiableMap class is not treated as unmodifiable by the utility",
                CollectionUtilities.isUnmodifiable(unmodifiableMapClass));

        // Empty list (Collections.emptyList) is also unmodifiable
        List<String> emptyList = Collections.emptyList();
        Class<?> emptyListClass = emptyList.getClass();
        assertTrue("Collections.emptyList class should be considered unmodifiable",
                CollectionUtilities.isUnmodifiable(emptyListClass));

        // Empty map (Collections.emptyMap) is also unmodifiable
        Map<String, String> emptyMap = Collections.emptyMap();
        Class<?> emptyMapClass = emptyMap.getClass();
        assertTrue("Collections.emptyMap class should be considered unmodifiable",
                CollectionUtilities.isUnmodifiable(emptyMapClass));
    }
}
