package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepHashCode_5_SBDUTest {

    @Test
    public void testDeepHashCode() {
        // ----- Simple primitive array -----
        int[] intArray = {1, 2, 3};
        int hashArray = DeepEquals.deepHashCode(intArray);
        // deterministic for the same instance
        assertEquals(hashArray, DeepEquals.deepHashCode(intArray));

        // ----- List of strings -----
        List<String> stringList = Arrays.asList("alpha", "beta", "gamma");
        int hashList = DeepEquals.deepHashCode(stringList);
        assertEquals(hashList, DeepEquals.deepHashCode(stringList));

        // ----- Map containing a collection -----
        Map<String, List<Integer>> map = new HashMap<>();
        map.put("numbers", Arrays.asList(10, 20, 30));
        int hashMap = DeepEquals.deepHashCode(map);
        assertEquals(hashMap, DeepEquals.deepHashCode(map));

        // ----- Custom object with overridden hashCode -----
        class Custom {
            final int value;
            Custom(int v) { this.value = v; }
            @Override public int hashCode() { return value * 31; }
        }
        Custom custom = new Custom(7);
        int hashCustom = DeepEquals.deepHashCode(custom);
        // DeepEquals should fall back to the object's own hashCode when it is overridden.
        assertEquals(custom.hashCode(), hashCustom);

        // ----- Cyclic reference detection -----
        class Node {
            Node next;
        }
        Node a = new Node();
        Node b = new Node();
        a.next = b;
        b.next = a; // creates a cycle
        int hashCyclic = DeepEquals.deepHashCode(a);
        // The method must complete without StackOverflowError and be deterministic.
        assertEquals(hashCyclic, DeepEquals.deepHashCode(a));
    }
}
