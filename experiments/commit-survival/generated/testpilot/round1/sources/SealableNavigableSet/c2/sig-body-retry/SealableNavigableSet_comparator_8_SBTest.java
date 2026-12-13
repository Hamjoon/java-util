package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.Comparator;
import java.util.Collections;

public class SealableNavigableSet_comparator_8_SBTest {

    @Test
    public void testComparator() {
        // Natural ordering – the underlying TreeSet has no comparator (null)
        NavigableSet<String> naturalSet = new TreeSet<>();
        SealableNavigableSet<String> sealableNatural = new SealableNavigableSet<String>(naturalSet);
        assertNull("Comparator should be null for natural ordering", sealableNatural.comparator());

        // Custom comparator – use reverse order and verify the same instance is returned
        Comparator<String> reverse = Collections.reverseOrder();
        NavigableSet<String> customSet = new TreeSet<>(reverse);
        SealableNavigableSet<String> sealableCustom = new SealableNavigableSet<String>(customSet);
        assertSame("Comparator should be the custom comparator", reverse, sealableCustom.comparator());
    }
}
