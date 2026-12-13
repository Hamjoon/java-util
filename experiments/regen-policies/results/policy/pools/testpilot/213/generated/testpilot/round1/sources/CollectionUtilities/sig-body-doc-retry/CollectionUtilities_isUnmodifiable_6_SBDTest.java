package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class CollectionUtilities_isUnmodifiable_6_SBDTest {

    @Test
    public void testIsUnmodifiable() {
        // Positive cases – classes that represent unmodifiable collections
        Class<?> unmodifiableCollectionClass = Collections.unmodifiableCollection(new ArrayList<>()).getClass();
        assertTrue("UnmodifiableCollection should be recognised",
                CollectionUtilities.isUnmodifiable(unmodifiableCollectionClass));

        Class<?> unmodifiableListClass = Collections.unmodifiableList(new ArrayList<>()).getClass();
        assertTrue("UnmodifiableList should be recognised",
                CollectionUtilities.isUnmodifiable(unmodifiableListClass));

        Class<?> unmodifiableSetClass = Collections.unmodifiableSet(new HashSet<>()).getClass();
        assertTrue("UnmodifiableSet should be recognised",
                CollectionUtilities.isUnmodifiable(unmodifiableSetClass));

        // Negative case – a regular mutable collection class
        assertFalse("ArrayList is mutable and should not be recognised as unmodifiable",
                CollectionUtilities.isUnmodifiable(ArrayList.class));

        // Null handling – should throw NPE with the expected message
        try {
            CollectionUtilities.isUnmodifiable(null);
            fail("Expected NullPointerException when targetType is null");
        } catch (NullPointerException e) {
            assertEquals("targetType (Class) cannot be null", e.getMessage());
        }
    }
}
