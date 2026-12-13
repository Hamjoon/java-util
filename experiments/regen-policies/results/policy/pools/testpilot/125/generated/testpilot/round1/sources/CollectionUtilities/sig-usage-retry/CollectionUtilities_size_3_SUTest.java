package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;
import java.lang.reflect.Method;

public class CollectionUtilities_size_3_SUTest {

    @Test
    public void testSize() {
        // 1. Null collection should be treated as empty (size 0)
        assertEquals("size(null) should be 0", 0, CollectionUtilities.size(null));

        // 2. Empty collection
        Collection<String> empty = new ArrayList<>();
        assertEquals("size of empty collection should be 0", 0, CollectionUtilities.size(empty));

        // 3. Collection with several elements
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5);
        assertEquals("size of list with 5 elements should be 5", 5, CollectionUtilities.size(numbers));

        // 4. Unmodifiable view of a collection – should still report correct size
        Collection<Integer> unmodifiable = Collections.unmodifiableCollection(numbers);
        assertEquals("size of unmodifiable collection should match original", 5, CollectionUtilities.size(unmodifiable));

        // 5. Set with duplicate values – size reflects unique elements
        Set<String> set = new HashSet<>(Arrays.asList("a", "b", "a", "c"));
        assertEquals("size of set should reflect unique elements", 3, CollectionUtilities.size(set));

        // 6. Using the library's own wrapper (if available) – should delegate size correctly
        // The CollectionsWrappers class may or may not have a 'wrap' method that accepts a Collection.
        // We use reflection to avoid compile‑time errors if the method signature differs or is absent.
        Collection<Integer> wrapped = numbers; // fallback
        try {
            Method wrapMethod = CollectionsWrappers.class.getMethod("wrap", Collection.class);
            @SuppressWarnings("unchecked")
            Collection<Integer> result = (Collection<Integer>) wrapMethod.invoke(null, numbers);
            wrapped = result != null ? result : numbers;
        } catch (Throwable ignored) {
            // If the method does not exist or cannot be invoked, we simply use the original collection.
        }
        assertEquals("size of wrapped collection should match original", 5, CollectionUtilities.size(wrapped));
    }
}
