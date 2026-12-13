package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.NavigableSet;

public class ConcurrentNavigableSetNullSafe_pollLast_7_SBTest {

    @Test
    public void testPollLast() {
        // ----- Scenario 1: pollLast on a set containing only a null element -----
        NavigableSet<String> internalSet1 = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<String> wrapper1 = new ConcurrentNavigableSetNullSafe<>(internalSet1);
        assertTrue("Wrapper should accept null", wrapper1.add(null));
        assertEquals("Size should be 1 after adding null", 1, wrapper1.size());

        String resultNull = wrapper1.pollLast();
        assertNull("pollLast should return null when the only element is null", resultNull);
        assertEquals("Size should be 0 after polling the null element", 0, wrapper1.size());

        // ----- Scenario 2: pollLast on a set with several non‑null elements -----
        NavigableSet<String> internalSet2 = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<String> wrapper2 = new ConcurrentNavigableSetNullSafe<>(internalSet2);
        wrapper2.add("alpha");
        wrapper2.add("beta");
        wrapper2.add("gamma");
        assertEquals("Size should be 3 after adding three elements", 3, wrapper2.size());

        String last = wrapper2.pollLast();
        assertEquals("pollLast should return the highest (lexicographically last) element", "gamma", last);
        assertEquals("Size should decrease by one after pollLast", 2, wrapper2.size());
        assertFalse("Set should no longer contain the polled element", wrapper2.contains("gamma"));
        assertTrue("Set should still contain the remaining elements", wrapper2.contains("alpha") && wrapper2.contains("beta"));
    }
}
