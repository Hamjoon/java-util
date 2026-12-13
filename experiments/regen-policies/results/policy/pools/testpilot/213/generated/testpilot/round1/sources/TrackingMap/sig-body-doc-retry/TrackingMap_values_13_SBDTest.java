package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;
import java.util.Iterator;
import java.util.HashMap;

/**
 * Fixed test for {@link TrackingMap#values()}.
 *
 * The original test failed to compile because {@code TrackingMap} does not provide a
 * no‑argument constructor.  The class requires a backing {@link java.util.Map}
 * instance to be supplied.  This version creates a {@code TrackingMap} that wraps a
 * regular {@link HashMap} and then performs the same validation logic as the
 * original test.
 */
public class TrackingMap_values_13_SBDTest {

    @Test
    public void testValues() {
        // Create a TrackingMap that wraps a regular HashMap and populate it with some entries
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Obtain the values collection view
        Collection<Integer> values = map.values();

        // Verify that the collection contains exactly the values we put in, order‑independent
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3));
        assertEquals(3, values.size());

        // Removing an element via the collection view should affect the underlying map
        boolean removed = values.remove(2);
        assertTrue("The value 2 should be removable via the collection view", removed);
        assertFalse("Map should no longer contain the key associated with value 2", map.containsKey("two"));
        assertEquals("Map size should reflect the removal", 2, map.size());
        assertThat(values, Matchers.containsInAnyOrder(1, 3));

        // Removing via iterator should also propagate to the map
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer val = it.next();
            if (val.equals(1)) {
                it.remove();
            }
        }
        assertFalse("Map should no longer contain the key associated with value 1", map.containsKey("one"));
        assertEquals("Map size should now be 1", 1, map.size());
        assertThat(values, Matchers.contains(3));

        // The collection view should be backed by the map – adding via the collection is unsupported
        try {
            values.add(4);
            fail("Adding to the values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
    }
}
