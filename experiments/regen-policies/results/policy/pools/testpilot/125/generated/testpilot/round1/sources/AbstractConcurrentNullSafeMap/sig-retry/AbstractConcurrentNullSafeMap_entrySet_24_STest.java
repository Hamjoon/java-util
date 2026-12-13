package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.AbstractMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code entrySet()} method of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_entrySet_24_STest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}. This allows us to exercise
     * the behaviour of {@code entrySet()} without depending on any other concrete
     * class from the library.
     */
    private static final class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentMap<K, V> delegate = new ConcurrentHashMap<>();

        /** 
         * The superclass requires a {@link ConcurrentMap} to be supplied via its
         * constructor, so we forward the delegate to it.
         */
        public TestMap() {
            super(delegate);
        }

        @Override
        protected ConcurrentMap<K, V> getMap() {
            return delegate;
        }
    }

    @Test
    public void testEntrySet() {
        // Arrange – create a map and populate it with two entries.
        TestMap<String, Integer> map = new TestMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // Act – obtain the entry set.
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Assert – basic properties of the entry set.
        assertNotNull("entrySet() must not return null", entrySet);
        assertEquals("entrySet size must match map size", 2, entrySet.size());

        // The entry set should contain entries equal to the ones we inserted.
        assertTrue("entrySet must contain entry (a,1)",
                entrySet.contains(new AbstractMap.SimpleEntry<>("a", 1)));
        assertTrue("entrySet must contain entry (b,2)",
                entrySet.contains(new AbstractMap.SimpleEntry<>("b", 2)));

        // Modify a value through the entry returned by the iterator and verify the map reflects the change.
        Iterator<Map.Entry<String, Integer>> iterator = entrySet.iterator();
        assertTrue("Iterator should have at least one element", iterator.hasNext());
        Map.Entry<String, Integer> firstEntry = iterator.next();
        // Change the value to a new number.
        Integer oldValue = firstEntry.setValue(10);
        assertEquals("setValue should return the previous value", Integer.valueOf(1), oldValue);
        // The map must now contain the updated value.
        assertEquals("Map must reflect the updated value via entry.setValue()", Integer.valueOf(10), map.get(firstEntry.getKey()));

        // Remove an entry via the entry set and verify the map is updated.
        boolean removed = entrySet.remove(new AbstractMap.SimpleEntry<>("b", 2));
        assertTrue("Removing an existing entry via entrySet.remove should return true", removed);
        assertNull("Key 'b' must no longer be present in the map after removal", map.get("b"));
        assertEquals("Map size must be 1 after removal", 1, map.size());

        // Finally, ensure that the entry set view stays consistent with the map after modifications.
        assertEquals("Entry set size must reflect current map size", map.size(), entrySet.size());
        // The remaining entry should be the one we updated to 10.
        Map.Entry<String, Integer> remaining = entrySet.iterator().next();
        assertEquals("Remaining entry key must be 'a'", "a", remaining.getKey());
        assertEquals("Remaining entry value must be the updated value 10", Integer.valueOf(10), remaining.getValue());
    }
}
