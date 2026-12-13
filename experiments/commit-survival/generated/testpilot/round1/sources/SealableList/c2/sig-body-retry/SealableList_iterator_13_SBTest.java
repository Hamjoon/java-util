package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.Arrays;
import java.util.List;
import java.util.Collections;

public class SealableList_iterator_13_SBTest {

    @Test
    public void testIterator() {
        // ----- basic iteration order -----
        SealableList<String> list = new SealableList<String>();
        list.add("a");
        list.add("b");
        list.add("c");

        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());

        // ----- iterator remove works before sealing -----
        list.clear();
        list.addAll(Arrays.asList("x", "y", "z"));
        Iterator<String> it2 = list.iterator();
        assertEquals("x", it2.next());
        it2.remove();                     // should remove the element just returned
        assertEquals(2, list.size());
        assertEquals("y", list.get(0));
        assertEquals("z", list.get(1));

        // ----- iterator remove is prohibited after sealing -----
        // Seal the list by wrapping it with an unmodifiable view.
        List<String> sealed = Collections.unmodifiableList(list);
        Iterator<String> it3 = sealed.iterator();
        assertEquals("y", it3.next());
        try {
            it3.remove();
            fail("Expected UnsupportedOperationException when removing via iterator on a sealed list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // ----- iterator still traverses remaining elements correctly -----
        assertEquals("z", it3.next());
        assertFalse(it3.hasNext());
    }
}
