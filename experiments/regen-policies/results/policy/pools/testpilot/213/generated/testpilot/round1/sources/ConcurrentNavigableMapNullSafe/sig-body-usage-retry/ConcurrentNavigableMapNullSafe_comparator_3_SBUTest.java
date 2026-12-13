package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;
import java.util.NavigableMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#comparator()}.
 */
public class ConcurrentNavigableMapNullSafe_comparator_3_SBUTest {

    @Test
    public void testComparator() throws Exception {
        // ---- Test with an explicit comparator (reverse order) ----
        Comparator<String> reverse = Comparator.reverseOrder();

        // Underlying map that uses the reverse comparator
        NavigableMap<String, Integer> original = new ConcurrentSkipListMap<>(reverse);

        // ConcurrentNavigableMapNullSafe has a constructor that accepts a
        // ConcurrentNavigableMap (the concrete type of ConcurrentSkipListMap).
        Constructor<ConcurrentNavigableMapNullSafe> ctor =
                ConcurrentNavigableMapNullSafe.class.getDeclaredConstructor(ConcurrentNavigableMap.class);
        ctor.setAccessible(true);

        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<String, Integer> safeWithComparator =
                (ConcurrentNavigableMapNullSafe<String, Integer>) ctor.newInstance(original);

        // The comparator returned by the wrapper must be the same instance we supplied.
        assertSame("Comparator should be the one supplied to the underlying map",
                reverse, safeWithComparator.comparator());

        // ---- Test with natural ordering (no explicit comparator) ----
        NavigableMap<String, Integer> natural = new ConcurrentSkipListMap<>();

        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<String, Integer> safeNatural =
                (ConcurrentNavigableMapNullSafe<String, Integer>) ctor.newInstance(natural);

        // When the underlying map uses natural ordering, comparator() should return null.
        assertNull("Comparator should be null when underlying map uses natural ordering",
                safeNatural.comparator());
    }
}
