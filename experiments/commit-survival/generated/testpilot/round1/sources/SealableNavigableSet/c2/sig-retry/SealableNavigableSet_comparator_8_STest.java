package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import java.util.Comparator;
import java.util.TreeSet;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SealableNavigableSet_comparator_8_STest {

    @Test
    public void testComparator() {
        // Natural ordering – the underlying TreeSet has a null comparator
        SealableNavigableSet<Integer> naturalSet = new SealableNavigableSet<Integer>(new TreeSet<Integer>());
        assertThat("Comparator for natural ordering should be null", naturalSet.comparator(), nullValue());

        // Custom ordering – use a reverse order comparator
        Comparator<Integer> reverse = Comparator.reverseOrder();
        SealableNavigableSet<Integer> customSet = new SealableNavigableSet<Integer>(new TreeSet<Integer>(reverse));

        // The comparator returned should be the same instance we supplied
        assertThat("Comparator should be the one supplied to the backing TreeSet",
                customSet.comparator(), sameInstance(reverse));

        // Verify that the comparator actually imposes the expected order
        assertTrue("Reverse comparator should order 2 before 1", customSet.comparator().compare(2, 1) < 0);
        assertTrue("Reverse comparator should order 1 after 2", customSet.comparator().compare(1, 2) > 0);
        assertEquals("Comparator should consider equal elements as equal", 0,
                customSet.comparator().compare(5, 5));
    }
}
