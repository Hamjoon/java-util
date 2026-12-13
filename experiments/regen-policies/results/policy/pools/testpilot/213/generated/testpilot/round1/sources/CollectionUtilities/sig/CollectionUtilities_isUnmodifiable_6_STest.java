package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class CollectionUtilities_isUnmodifiable_6_STest {

    @Test
    public void testIsUnmodifiable() {
        // Modifiable collection types – should return false
        assertFalse("ArrayList should not be considered unmodifiable",
                CollectionUtilities.isUnmodifiable(ArrayList.class));
        assertFalse("HashSet should not be considered unmodifiable",
                CollectionUtilities.isUnmodifiable(HashSet.class));
        assertFalse("HashMap should not be considered unmodifiable",
                CollectionUtilities.isUnmodifiable(HashMap.class));

        // Known unmodifiable collection wrappers from java.util.Collections – should return true
        List<String> unmodList = Collections.unmodifiableList(new ArrayList<>());
        Set<String> unmodSet = Collections.unmodifiableSet(new HashSet<>());
        Map<String, String> unmodMap = Collections.unmodifiableMap(new HashMap<>());

        assertTrue("UnmodifiableList wrapper should be recognized as unmodifiable",
                CollectionUtilities.isUnmodifiable(unmodList.getClass()));
        assertTrue("UnmodifiableSet wrapper should be recognized as unmodifiable",
                CollectionUtilities.isUnmodifiable(unmodSet.getClass()));
        assertTrue("UnmodifiableMap wrapper should be recognized as unmodifiable",
                CollectionUtilities.isUnmodifiable(unmodMap.getClass()));

        // Empty and singleton collections – also unmodifiable
        List<String> emptyList = Collections.emptyList();
        Set<String> singletonSet = Collections.singleton("one");
        Map<String, String> singletonMap = Collections.singletonMap("k", "v");

        assertTrue("EmptyList should be recognized as unmodifiable",
                CollectionUtilities.isUnmodifiable(emptyList.getClass()));
        assertTrue("SingletonSet should be recognized as unmodifiable",
                CollectionUtilities.isUnmodifiable(singletonSet.getClass()));
        assertTrue("SingletonMap should be recognized as unmodifiable",
                CollectionUtilities.isUnmodifiable(singletonMap.getClass()));
    }
}
