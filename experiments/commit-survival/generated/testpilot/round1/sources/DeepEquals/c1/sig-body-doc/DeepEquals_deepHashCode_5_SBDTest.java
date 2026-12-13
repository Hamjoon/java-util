package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class DeepEquals_deepHashCode_5_SBDTest {

    @Test
    public void testDeepHashCode() {
        // -----------------------------------------------------------------
        // 1. Identical collections must yield the same deep hash code.
        // -----------------------------------------------------------------
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("a", 1);
        map1.put("b", 2);

        Map<String, Integer> map2 = new HashMap<>();
        map2.put("b", 2);
        map2.put("a", 1); // insertion order different

        int hashMap1 = DeepEquals.deepHashCode(map1);
        int hashMap2 = DeepEquals.deepHashCode(map2);
        assertEquals("Identical maps should have identical deep hash codes", hashMap1, hashMap2);

        // -----------------------------------------------------------------
        // 2. Cyclic object graphs must be handled without StackOverflowError
        //    and must produce the same hash regardless of the entry point.
        // -----------------------------------------------------------------
        class Node {
            Node next;
            final int id;
            Node(int id) { this.id = id; }
        }

        Node n1 = new Node(1);
        Node n2 = new Node(2);
        n1.next = n2;
        n2.next = n1; // creates a cycle A -> B -> A

        int hashFromN1 = DeepEquals.deepHashCode(n1);
        int hashFromN2 = DeepEquals.deepHashCode(n2);
        assertEquals("Cyclic structures should yield the same deep hash code from any entry point",
                     hashFromN1, hashFromN2);

        // -----------------------------------------------------------------
        // 3. Objects that override hashCode() should have their hashCode()
        //    used directly and traversal should stop at that object.
        // -----------------------------------------------------------------
        class CustomHash {
            int value;
            int ignored = 99; // would affect a normal deep hash but should be ignored

            CustomHash(int value) { this.value = value; }

            @Override
            public int hashCode() {
                return value;
            }
        }

        CustomHash custom1 = new CustomHash(123456);
        CustomHash custom2 = new CustomHash(123456); // same overridden hash, different instance

        // deepHashCode must delegate to the overridden hashCode()
        assertEquals("deepHashCode should equal the overridden hashCode()",
                     custom1.hashCode(), DeepEquals.deepHashCode(custom1));
        assertEquals("deepHashCode should equal the overridden hashCode()",
                     custom2.hashCode(), DeepEquals.deepHashCode(custom2));

        // Two distinct instances with the same overridden hash must produce the same deep hash
        assertEquals("Two objects with identical overridden hashCode() must have identical deep hash codes",
                     DeepEquals.deepHashCode(custom1), DeepEquals.deepHashCode(custom2));
    }
}
