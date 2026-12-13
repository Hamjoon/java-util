package com.cedarsoftware.util;

// com.cedarsoftware.util.ConcurrentNavigableMapNullSafe
// public NavigableSet<K> descendingKeySet()
import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.NavigableSet;
import java.util.Iterator;

public class ConcurrentNavigableMapNullSafe_descendingKeySet_25_STest {

    @Test
    public void testDescendingKeySet() {
        // -----------------------------------------------------------------
        // 1. Build a real ConcurrentNavigableMap with a known ordering.
        // -----------------------------------------------------------------
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        // -----------------------------------------------------------------
        // 2. Wrap it with the null‑safe wrapper.
        // -----------------------------------------------------------------
        // Explicitly specify the generic type arguments to avoid type‑inference issues.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // -----------------------------------------------------------------
        // 3. Obtain the descending key set view.
        // -----------------------------------------------------------------
        NavigableSet<Integer> descending = safeMap.descendingKeySet();

        // -----------------------------------------------------------------
        // 4. Verify the view reflects the correct size and order.
        // -----------------------------------------------------------------
        assertEquals("Descending set should contain three elements", 3, descending.size());

        Iterator<Integer> it = descending.iterator();
        assertTrue("Iterator should have a first element", it.hasNext());
        assertEquals("First element should be the highest key (3)", Integer.valueOf(3), it.next());
        assertEquals("Second element should be 2", Integer.valueOf(2), it.next());
        assertEquals("Third element should be 1", Integer.valueOf(1), it.next());
        assertFalse("No more elements expected", it.hasNext());

        // -----------------------------------------------------------------
        // 5. Mutate the view (remove a key) and verify the underlying map
        //    reflects the change – this proves the view is live.
        // -----------------------------------------------------------------
        boolean removed = descending.remove(2);
        assertTrue("Removing key 2 via the descending view should succeed", removed);
        assertFalse("Backing map should no longer contain key 2", backing.containsKey(2));
        assertEquals("Backing map size should now be 2", 2, backing.size());

        // -----------------------------------------------------------------
        // 6. Ensure the descending view updates accordingly after mutation.
        // -----------------------------------------------------------------
        assertEquals("Descending view should now have size 2", 2, descending.size());
        Iterator<Integer> itAfter = descending.iterator();
        assertEquals("First element after removal should be 3", Integer.valueOf(3), itAfter.next());
        assertEquals("Second element after removal should be 1", Integer.valueOf(1), itAfter.next());
        assertFalse(itAfter.hasNext());
    }
}
