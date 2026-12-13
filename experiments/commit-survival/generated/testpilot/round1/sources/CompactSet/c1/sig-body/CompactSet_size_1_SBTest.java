package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests the {@code size()} method of {@link CompactSet}.
 * The test covers the three internal representations used by {@code CompactSet}:
 * <ul>
 *   <li>empty (no internal value)</li>
 *   <li>array based representation</li>
 *   <li>Set based representation</li>
 * </ul>
 */
public class CompactSet_size_1_SBTest {

    @Test
    public void testSize() throws Exception {
        // --------------------------------------------------------------------
        // 1. Empty CompactSet – size() should return 0
        // --------------------------------------------------------------------
        CompactSet<Object> empty = new CompactSet<>();
        assertEquals("Empty CompactSet should have size 0", 0, empty.size());

        // --------------------------------------------------------------------
        // 2. Array representation – force the internal 'val' field to an Object[]
        // --------------------------------------------------------------------
        CompactSet<Object> arrayBased = new CompactSet<>();
        Field valField = CompactSet.class.getDeclaredField("val");
        valField.setAccessible(true);
        Object[] array = new Object[] {"alpha", "beta", "gamma"};
        valField.set(arrayBased, array);
        assertEquals("Array‑based CompactSet should report the array length",
                     array.length, arrayBased.size());

        // --------------------------------------------------------------------
        // 3. Set representation – force the internal 'val' field to a Set
        // --------------------------------------------------------------------
        CompactSet<Object> setBased = new CompactSet<>();
        Set<String> backingSet = new HashSet<>();
        backingSet.add("one");
        backingSet.add("two");
        backingSet.add("three");
        backingSet.add("four");
        valField.set(setBased, backingSet);
        assertEquals("Set‑based CompactSet should report the Set size",
                     backingSet.size(), setBased.size());
    }
}
