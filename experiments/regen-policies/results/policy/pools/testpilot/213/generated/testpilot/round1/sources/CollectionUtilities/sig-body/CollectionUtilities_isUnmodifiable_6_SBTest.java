package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_isUnmodifiable_6_SBTest {

    @Test
    public void testIsUnmodifiable() {
        // 1. A class that is known to be an unmodifiable collection (list)
        List<Integer> modifiable = new ArrayList<>();
        List<Integer> unmodifiableList = Collections.unmodifiableList(modifiable);
        Class<?> unmodifiableListClass = unmodifiableList.getClass();

        assertTrue("Unmodifiable list class should be reported as unmodifiable",
                CollectionUtilities.isUnmodifiable(unmodifiableListClass));

        // 2. A class that is NOT an unmodifiable collection (ArrayList)
        assertFalse("ArrayList class should not be reported as unmodifiable",
                CollectionUtilities.isUnmodifiable(ArrayList.class));

        // 3. Null argument should throw NPE with the expected message
        try {
            CollectionUtilities.isUnmodifiable(null);
            fail("Calling isUnmodifiable(null) should throw NullPointerException");
        } catch (NullPointerException e) {
            assertEquals("targetType (Class) cannot be null", e.getMessage());
        }
    }
}
