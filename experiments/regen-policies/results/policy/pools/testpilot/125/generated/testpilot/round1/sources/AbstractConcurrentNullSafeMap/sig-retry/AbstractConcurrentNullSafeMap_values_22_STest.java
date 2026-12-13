package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.map.ConcurrentNullSafeHashMap;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#values()}.
 */
public class AbstractConcurrentNullSafeMap_values_22_STest {

    @Test
    public void testValues() {
        // Use the concrete implementation provided by the library.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // Populate the map with a couple of entries.
        map.put("one", 1);
        map.put("two", 2);
        // Null keys are ignored by the null‑safe implementation; they should not appear in the view.
        map.put(null, 99);

        // Obtain the values view.
        Collection<Integer> values = map.values();

        // The view must contain exactly the two non‑null values we added.
        assertThat(values, containsInAnyOrder(1, 2));
        assertEquals(2, values.size());

        // Removing an entry from the map must be reflected in the values view.
        map.remove("one");
        assertThat(values, not(hasItem(1)));
        assertEquals(1, values.size());
        assertThat(values, contains(2));

        // The values view is mutable – removing a value should remove the corresponding entry from the map.
        boolean removed = values.remove(2);
        assertTrue("Removing a value via the view should succeed", removed);
        assertTrue("Map should no longer contain the key associated with the removed value", map.isEmpty());
        assertEquals(0, values.size());
    }
}
