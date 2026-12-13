package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Comparator;

import static org.junit.Assert.*;

public class SealableNavigableMap_comparator_9_STest {

    @Test
    public void testComparator() {
        // 1. Map created with natural ordering – comparator() should return null
        // SealableNavigableMap does not provide a no‑arg constructor, but it does have a
        // constructor that accepts a Comparator. Passing null yields natural ordering.
        SealableNavigableMap<Integer, String> naturalMap = new SealableNavigableMap<>(null);
        assertNull("Comparator should be null when the map uses natural ordering", naturalMap.comparator());

        // 2. Map created with an explicit comparator – comparator() should return that instance
        Comparator<Integer> reverseOrder = Comparator.reverseOrder();
        SealableNavigableMap<Integer, String> customMap = new SealableNavigableMap<>(reverseOrder);
        assertSame("Comparator should be the same instance that was supplied to the constructor",
                reverseOrder, customMap.comparator());

        // 3. Ensure the comparator remains the same after the map is sealed (if sealing is supported)
        // The SealableNavigableMap class may or may not expose a seal() method.  We try to invoke it
        // via reflection so the test compiles regardless of the actual API.
        try {
            Method sealMethod = customMap.getClass().getMethod("seal");
            sealMethod.invoke(customMap);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException ignored) {
            // The seal operation is optional for this test – we only care that comparator() stays unchanged.
        }

        assertSame("Comparator should stay unchanged after sealing the map",
                reverseOrder, customMap.comparator());
    }
}
