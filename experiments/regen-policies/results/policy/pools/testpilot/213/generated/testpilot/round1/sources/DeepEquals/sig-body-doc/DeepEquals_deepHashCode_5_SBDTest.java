package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link DeepEquals#deepHashCode(Object)}.
 */
public class DeepEquals_deepHashCode_5_SBDTest {

    /** Simple POJO with an overridden {@code hashCode()} method. */
    private static class WithHash {
        private final int value;

        WithHash(int value) {
            this.value = value;
        }

        @Override
        public int hashCode() {
            // deterministic but non‑trivial hash code
            return value * 31;
        }
    }

    /** Node class used to create a cyclic object graph. */
    private static class Node {
        Node next;
    }

    @Test
    public void testDeepHashCode() {
        // 1. Primitive array – hash code should be stable across calls
        int[] intArray = new int[]{1, 2, 3, 4, 5};
        int hashArrayFirst = DeepEquals.deepHashCode(intArray);
        int hashArraySecond = DeepEquals.deepHashCode(intArray);
        assertEquals("Deep hash code of the same array must be consistent", hashArrayFirst, hashArraySecond);

        // 2. Two maps with identical entries but different insertion order – deep hash codes must match
        Map<String, Integer> mapA = new HashMap<>();
        mapA.put("one", 1);
        mapA.put("two", 2);
        mapA.put("three", 3);

        Map<String, Integer> mapB = new HashMap<>();
        mapB.put("three", 3);
        mapB.put("one", 1);
        mapB.put("two", 2);

        int hashMapA = DeepEquals.deepHashCode(mapA);
        int hashMapB = DeepEquals.deepHashCode(mapB);
        assertEquals("Deep hash codes of maps with identical content must be equal", hashMapA, hashMapB);

        // 3. Objects with an overridden hashCode – the overridden value must be incorporated
        WithHash wh1 = new WithHash(7);
        WithHash wh2 = new WithHash(7);
        int hashWh1 = DeepEquals.deepHashCode(wh1);
        int hashWh2 = DeepEquals.deepHashCode(wh2);
        assertEquals("Objects with the same overridden hashCode should yield the same deep hash code", hashWh1, hashWh2);

        // 4. Cyclic object graph – should not throw StackOverflowError and must return a deterministic int
        Node n1 = new Node();
        Node n2 = new Node();
        n1.next = n2;
        n2.next = n1; // creates a cycle

        int hashCycleFirst = DeepEquals.deepHashCode(n1);
        int hashCycleSecond = DeepEquals.deepHashCode(n1);
        // The exact numeric value is implementation‑dependent; we only assert stability and that a value is produced.
        assertEquals("Deep hash code for a cyclic graph must be stable across invocations", hashCycleFirst, hashCycleSecond);
    }
}
