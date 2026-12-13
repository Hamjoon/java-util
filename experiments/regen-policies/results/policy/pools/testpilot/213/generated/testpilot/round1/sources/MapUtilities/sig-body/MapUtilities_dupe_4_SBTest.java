package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MapUtilities_dupe_4_SBTest {

    @Test
    public void testDupe() {
        // ----- set up original map -----
        Map<Class<?>, Set<Object>> original = new LinkedHashMap<>();

        Set<Object> stringSet = new LinkedHashSet<>(Arrays.asList("a", "b"));
        Set<Object> integerSet = new LinkedHashSet<>(Arrays.asList(1, 2));

        original.put(String.class, stringSet);
        original.put(Integer.class, integerSet);

        // ----- test mutable copy (unmodifiable = false) -----
        Map<Class<?>, Set<Object>> mutableCopy = MapUtilities.dupe(original, false);

        // map instances must be different
        assertNotSame("Returned map should be a new instance", original, mutableCopy);
        // each set instance must be different
        assertNotSame("Set for String.class should be a new instance",
                original.get(String.class), mutableCopy.get(String.class));
        assertNotSame("Set for Integer.class should be a new instance",
                original.get(Integer.class), mutableCopy.get(Integer.class));

        // contents must be equal
        assertEquals("String set contents must match", original.get(String.class), mutableCopy.get(String.class));
        assertEquals("Integer set contents must match", original.get(Integer.class), mutableCopy.get(Integer.class));

        // modifying original must not affect copy
        original.get(String.class).add("c");
        assertFalse("Mutable copy must not see changes made to original",
                mutableCopy.get(String.class).contains("c"));

        // modifying copy must not affect original
        mutableCopy.get(Integer.class).add(3);
        assertFalse("Original must not see changes made to mutable copy",
                original.get(Integer.class).contains(3));

        // ----- test unmodifiable copy (unmodifiable = true) -----
        Map<Class<?>, Set<Object>> unmodifiableCopy = MapUtilities.dupe(original, true);

        // map should be unmodifiable
        try {
            unmodifiableCopy.put(Double.class, new LinkedHashSet<>(Collections.singletonList(4.0)));
            fail("Map should be unmodifiable and throw UnsupportedOperationException on put");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // each set should be unmodifiable
        for (Map.Entry<Class<?>, Set<Object>> entry : unmodifiableCopy.entrySet()) {
            try {
                entry.getValue().add(new Object());
                fail("Set for key " + entry.getKey() + " should be unmodifiable");
            } catch (UnsupportedOperationException expected) {
                // expected
            }
        }

        // contents must reflect the state of the original at the time of copying
        assertEquals("String set in unmodifiable copy must match original",
                original.get(String.class), unmodifiableCopy.get(String.class));
        assertEquals("Integer set in unmodifiable copy must match original",
                original.get(Integer.class), unmodifiableCopy.get(Integer.class));
    }
}
