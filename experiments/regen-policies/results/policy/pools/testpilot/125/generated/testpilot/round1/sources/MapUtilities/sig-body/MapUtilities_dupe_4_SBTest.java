package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class MapUtilities_dupe_4_SBTest {

    @Test
    public void testDupe() {
        // ----- set up original map -----
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        Set<String> stringSet = new LinkedHashSet<>(Arrays.asList("a", "b"));
        Set<String> intSet = new LinkedHashSet<>(Collections.singleton("1"));
        original.put(String.class, stringSet);
        original.put(Integer.class, intSet);

        // ----- dupe with unmodifiable = true -----
        Map<Class<?>, Set<String>> copyUnmod = MapUtilities.dupe(original, true);

        // map instance must be different
        assertNotSame("Returned map should be a new instance", original, copyUnmod);
        // order must be preserved
        assertThat(copyUnmod.keySet(), Matchers.contains(String.class, Integer.class));

        // each set must be a new instance and unmodifiable
        Set<String> copiedStringSet = copyUnmod.get(String.class);
        Set<String> copiedIntSet = copyUnmod.get(Integer.class);
        assertNotSame("Set for String.class should be a new instance", stringSet, copiedStringSet);
        assertNotSame("Set for Integer.class should be a new instance", intSet, copiedIntSet);
        assertEquals(stringSet, copiedStringSet);
        assertEquals(intSet, copiedIntSet);

        // verify unmodifiable map throws on mutation
        try {
            copyUnmod.put(Double.class, Collections.singleton("2"));
            fail("Expected UnsupportedOperationException when modifying unmodifiable map");
        } catch (UnsupportedOperationException ignored) {}

        // verify unmodifiable sets throw on mutation
        try {
            copiedStringSet.add("c");
            fail("Expected UnsupportedOperationException when modifying unmodifiable set");
        } catch (UnsupportedOperationException ignored) {}

        // ----- modify original after dupe and ensure copy is unaffected -----
        stringSet.add("c");
        intSet.clear();
        assertFalse("Original modification should not affect copy", copiedStringSet.contains("c"));
        assertTrue("Original modification should not affect copy", copiedIntSet.contains("1"));

        // ----- dupe with unmodifiable = false -----
        Map<Class<?>, Set<String>> copyMod = MapUtilities.dupe(original, false);

        // map must be mutable
        copyMod.put(Double.class, new LinkedHashSet<>(Collections.singleton("2")));
        assertTrue(copyMod.containsKey(Double.class));

        // sets must be mutable
        Set<String> modStringSet = copyMod.get(String.class);
        modStringSet.add("z");
        assertTrue(modStringSet.contains("z"));
    }
}
