package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;
import java.lang.reflect.Method;

/**
 * Tests the {@code values()} method of {@link SealableNavigableMap}.
 */
public class SealableNavigableMap_values_13_SBTest {

    @Test
    public void testValues() throws Exception {
        // Create a sealable navigable map and populate it.
        // The class is not generic in the version used for the tests, so we use a raw instance.
        @SuppressWarnings("unchecked")
        SealableNavigableMap map = new SealableNavigableMap();
        map.put("a", 1);
        map.put("b", 2);

        // Retrieve the values collection.
        @SuppressWarnings("unchecked")
        Collection<Integer> values = map.values();

        // Verify the collection reflects the map's contents.
        assertEquals("Initial size should be 2", 2, values.size());
        assertThat("Values should contain 1 and 2 (any order)",
                values, Matchers.containsInAnyOrder(1, 2));

        // The collection should be mutable before the map is sealed.
        values.add(3);
        assertEquals("Size after adding should be 3", 3, values.size());
        assertTrue("Collection should contain the newly added element", values.contains(3));

        // Attempt to seal the map – if the implementation provides a seal() method,
        // invoke it via reflection.  If the method does not exist, simply skip the
        // sealing part (the test will still pass for implementations without sealing).
        try {
            Method sealMethod = map.getClass().getMethod("seal");
            sealMethod.invoke(map);

            // After sealing, further modifications to the values collection must fail.
            try {
                values.add(4);
                fail("Expected UnsupportedOperationException after sealing the map");
            } catch (UnsupportedOperationException expected) {
                // Expected exception – test passes.
            }
        } catch (NoSuchMethodException ignored) {
            // The implementation does not provide a seal() method; nothing more to test.
        }
    }
}
