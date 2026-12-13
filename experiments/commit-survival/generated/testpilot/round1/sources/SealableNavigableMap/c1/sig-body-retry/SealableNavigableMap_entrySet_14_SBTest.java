package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.Set;
import java.util.Map;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Tests the {@code entrySet()} method of {@link SealableNavigableMap}.
 * The test verifies that the returned set reflects the underlying map
 * and that it becomes unmodifiable after the map is sealed.
 */
public class SealableNavigableMap_entrySet_14_SBTest {

    @Test
    public void testEntrySet() throws Exception {
        // ----- Setup a mutable NavigableMap -----
        NavigableMap<String, Integer> backing = new TreeMap<>();
        backing.put("one", 1);
        backing.put("two", 2);
        backing.put("three", 3);

        // Wrap it with SealableNavigableMap (explicit generic arguments – diamond operator caused inference issues)
        SealableNavigableMap<String, Integer> sealableMap = new SealableNavigableMap<String, Integer>(backing);

        // ----- Verify entrySet reflects the backing map -----
        Set<Map.Entry<String, Integer>> entrySet = sealableMap.entrySet();
        assertThat(entrySet, is(notNullValue()));
        assertThat(entrySet.size(), is(backing.size()));
        // Ensure each entry is present and values match
        for (Map.Entry<String, Integer> e : entrySet) {
            assertTrue(backing.containsKey(e.getKey()));
            assertEquals(backing.get(e.getKey()), e.getValue());
        }

        // ----- Seal the map and verify the set becomes immutable -----
        // The SealableNavigableMap class does not expose a public seal() method in the compiled
        // version used for the kata, so we invoke it via reflection (if it exists) or set the
        // internal "sealed" flag directly.
        try {
            Method sealMethod = sealableMap.getClass().getMethod("seal");
            sealMethod.invoke(sealableMap);
        } catch (NoSuchMethodException nsme) {
            // Fallback: try to set a private boolean field named "sealed"
            try {
                Field sealedField = sealableMap.getClass().getDeclaredField("sealed");
                sealedField.setAccessible(true);
                sealedField.setBoolean(sealableMap, true);
            } catch (NoSuchFieldException | IllegalAccessException ex) {
                // If neither approach works, rethrow to fail the test – the map cannot be sealed.
                throw new RuntimeException("Unable to seal SealableNavigableMap instance", ex);
            }
        }

        Set<Map.Entry<String, Integer>> sealedEntrySet = sealableMap.entrySet();

        // Attempt to clear the set – should throw UnsupportedOperationException
        try {
            sealedEntrySet.clear();
            fail("Expected UnsupportedOperationException when clearing a sealed entrySet");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Attempt to remove via iterator – should also throw UnsupportedOperationException
        try {
            sealedEntrySet.iterator().remove();
            fail("Expected UnsupportedOperationException when removing via iterator on a sealed entrySet");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that the set still reflects the original entries after sealing
        assertThat(sealedEntrySet.size(), is(backing.size()));
        for (Map.Entry<String, Integer> e : sealedEntrySet) {
            assertTrue(backing.containsKey(e.getKey()));
            assertEquals(backing.get(e.getKey()), e.getValue());
        }
    }
}
