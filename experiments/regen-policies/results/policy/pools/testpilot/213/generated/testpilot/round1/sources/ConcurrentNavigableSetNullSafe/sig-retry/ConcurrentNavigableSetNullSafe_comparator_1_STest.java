package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;
import java.util.NavigableSet;
import org.mockito.Mockito;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#comparator()}.
 */
public class ConcurrentNavigableSetNullSafe_comparator_1_STest {

    @Test
    public void testComparator() {
        // --------------------------------------------------------------------
        // 1. Underlying set reports a null comparator (natural ordering)
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        NavigableSet<String> naturalDelegate = (NavigableSet<String>) Mockito.mock(NavigableSet.class);
        Mockito.when(naturalDelegate.comparator()).thenReturn(null);

        ConcurrentNavigableSetNullSafe<String> naturalSet =
                new ConcurrentNavigableSetNullSafe<>(naturalDelegate);

        assertNull("When the wrapped set uses natural ordering, comparator() must return null",
                naturalSet.comparator());

        // --------------------------------------------------------------------
        // 2. Underlying set reports a custom comparator
        // --------------------------------------------------------------------
        Comparator<String> reverseComparator = Comparator.reverseOrder();

        @SuppressWarnings("unchecked")
        NavigableSet<String> customDelegate = (NavigableSet<String>) Mockito.mock(NavigableSet.class);
        // The mock's comparator() method returns Comparator<? super String>,
        // so we need an unchecked cast to satisfy the generic signature.
        Mockito.when(customDelegate.comparator()).thenReturn((Comparator) reverseComparator);

        ConcurrentNavigableSetNullSafe<String> customSet =
                new ConcurrentNavigableSetNullSafe<>(customDelegate);

        assertSame("The comparator returned must be the exact instance supplied by the wrapped set",
                reverseComparator, customSet.comparator());
    }
}
