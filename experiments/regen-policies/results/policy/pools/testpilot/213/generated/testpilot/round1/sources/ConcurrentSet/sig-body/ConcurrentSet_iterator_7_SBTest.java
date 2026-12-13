package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_iterator_7_SBTest {

    @Test
    public void testIterator() {
        // create a set and populate it
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add("b");
        set.add("c");

        // 1. iterator should return all elements (order is not guaranteed)
        Iterator<String> it = set.iterator();
        Set<String> iterated = new HashSet<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c")), iterated);

        // 2. iterator.remove() should delete the current element from the set
        Iterator<String> it2 = set.iterator();
        while (it2.hasNext()) {
            String val = it2.next();
            if ("b".equals(val)) {
                it2.remove();          // remove "b"
            }
        }
        assertFalse("Set should no longer contain 'b' after removal via iterator", set.contains("b"));
        assertEquals("Set size should be 2 after removal", 2, set.size());

        // 3. calling remove() before next() must throw IllegalStateException
        Iterator<String> it3 = set.iterator();
        try {
            it3.remove();
            fail("Expected IllegalStateException when calling remove() before next()");
        } catch (IllegalStateException expected) {
            // expected exception
        }
    }
}
