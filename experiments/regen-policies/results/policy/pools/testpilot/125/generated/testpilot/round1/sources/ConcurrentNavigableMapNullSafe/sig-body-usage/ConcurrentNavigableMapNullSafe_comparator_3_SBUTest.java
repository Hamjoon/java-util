package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Comparator;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_comparator_3_SBUTest {

    @Test
    public void testComparator() {
        // 1️⃣ Verify that a map created with an explicit comparator returns that comparator.
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> mapWithComparator =
                new ConcurrentNavigableMapNullSafe<>(reverse);
        assertSame("The comparator returned should be the same instance that was supplied",
                reverse, mapWithComparator.comparator());

        // 2️⃣ Verify that a map created with the no‑arg constructor (natural ordering) returns null.
        ConcurrentNavigableMapNullSafe<String, Integer> mapDefault = new ConcurrentNavigableMapNullSafe<>();
        assertNull("The comparator of a map using natural ordering should be null",
                mapDefault.comparator());
    }
}
