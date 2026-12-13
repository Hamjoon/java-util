package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import java.util.Comparator;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_comparator_1_SBUTest {

    @Test
    public void testComparator() {
        // 1️⃣  Verify that a custom comparator supplied at construction is returned unchanged.
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableSetNullSafe<String> customSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        assertSame(
                "The comparator() method should return the exact comparator supplied to the constructor",
                reverse,
                customSet.comparator()
        );

        // 2️⃣  Verify that when no comparator (or a null comparator) is supplied,
        //     comparator() returns null, which is the contract of NavigableSet for natural ordering.
        // The cast to Comparator<String> removes the ambiguity between the
        // Comparator‑taking and Collection‑taking constructors.
        ConcurrentNavigableSetNullSafe<String> naturalSet =
                new ConcurrentNavigableSetNullSafe<>((Comparator<String>) null);
        assertNull(
                "When constructed with a null comparator, comparator() must return null (natural ordering)",
                naturalSet.comparator()
        );
    }
}
