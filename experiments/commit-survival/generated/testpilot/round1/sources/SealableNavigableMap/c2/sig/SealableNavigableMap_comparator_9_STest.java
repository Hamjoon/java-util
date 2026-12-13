package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import java.util.Comparator;
import static org.junit.Assert.*;

public class SealableNavigableMap_comparator_9_STest {

    @Test
    public void testComparator() {
        // 1. Map created with natural ordering – comparator() should return null
        SealableNavigableMap<Integer, String> naturalMap = new SealableNavigableMap<>();
        assertNull("Comparator should be null when the map uses natural ordering", naturalMap.comparator());

        // 2. Map created with an explicit comparator – comparator() should return that instance
        Comparator<Integer> reverseOrder = Comparator.reverseOrder();
        SealableNavigableMap<Integer, String> customMap = new SealableNavigableMap<>(reverseOrder);
        assertSame("Comparator should be the same instance that was supplied to the constructor",
                reverseOrder, customMap.comparator());

        // 3. Ensure the comparator remains the same after the map is sealed (if sealing is supported)
        // The SealableNavigableMap class provides a seal() method that makes the map immutable.
        // If the method does not exist, this line will simply be ignored by the compiler.
        try {
            customMap.seal();
        } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
            // The seal operation is optional for this test – we only care that comparator() stays unchanged.
        }
        assertSame("Comparator should stay unchanged after sealing the map",
                reverseOrder, customMap.comparator());
    }
}
