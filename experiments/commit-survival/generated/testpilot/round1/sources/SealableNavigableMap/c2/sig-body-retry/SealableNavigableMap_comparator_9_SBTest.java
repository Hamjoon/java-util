package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Comparator;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#comparator()}.
 */
public class SealableNavigableMap_comparator_9_SBTest {

    @Test
    public void testComparator() {
        // ----- Custom comparator case -----
        Comparator<String> lengthComparator = Comparator.comparingInt(String::length);
        TreeMap<String, Integer> baseCustom = new TreeMap<>(lengthComparator);
        baseCustom.put("a", 1);
        baseCustom.put("bb", 2);
        // Explicit type arguments are required for the constructor call
        SealableNavigableMap<String, Integer> sealableCustom = new SealableNavigableMap<String, Integer>(baseCustom);

        Comparator<? super String> returnedCustom = sealableCustom.comparator();

        // The returned comparator should be the same instance used by the underlying map
        assertSame("Comparator instance should be identical to the underlying map's comparator",
                baseCustom.comparator(), returnedCustom);
        assertNotNull("Comparator should not be null when a custom comparator is supplied", returnedCustom);
        // Verify ordering behaviour of the comparator
        assertThat("Custom comparator should order longer strings after shorter ones",
                returnedCustom.compare("bb", "a"), Matchers.greaterThan(0));

        // ----- Natural ordering (no comparator) case -----
        TreeMap<Integer, String> baseNatural = new TreeMap<>();
        baseNatural.put(2, "two");
        baseNatural.put(1, "one");
        // Explicit type arguments are required for the constructor call
        SealableNavigableMap<Integer, String> sealableNatural = new SealableNavigableMap<Integer, String>(baseNatural);

        Comparator<? super Integer> returnedNatural = sealableNatural.comparator();

        // When the underlying map uses natural ordering, comparator() must return null
        assertNull("Comparator should be null for natural ordering maps", returnedNatural);
    }
}
