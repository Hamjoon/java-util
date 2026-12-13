package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;

public class CollectionUtilities_isUnmodifiable_6_SBDTest {

    @Test
    public void testIsUnmodifiable() {
        // Positive cases – classes that represent unmodifiable collections
        assertTrue("UnmodifiableCollection should be recognised",
                CollectionUtilities.isUnmodifiable(CollectionsWrappers.UnmodifiableCollection.class));
        assertTrue("UnmodifiableList should be recognised",
                CollectionUtilities.isUnmodifiable(CollectionsWrappers.UnmodifiableList.class));
        assertTrue("UnmodifiableSet should be recognised",
                CollectionUtilities.isUnmodifiable(CollectionsWrappers.UnmodifiableSet.class));

        // Negative case – a regular mutable collection class
        assertFalse("ArrayList is mutable and should not be recognised as unmodifiable",
                CollectionUtilities.isUnmodifiable(java.util.ArrayList.class));

        // Null handling – should throw NPE with the expected message
        try {
            CollectionUtilities.isUnmodifiable(null);
            fail("Expected NullPointerException when targetType is null");
        } catch (NullPointerException e) {
            assertEquals("targetType (Class) cannot be null", e.getMessage());
        }
    }
}
