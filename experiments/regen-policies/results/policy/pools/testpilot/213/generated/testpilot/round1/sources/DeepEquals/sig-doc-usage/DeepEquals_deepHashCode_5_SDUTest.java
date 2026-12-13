package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DeepEquals_deepHashCode_5_SDUTest {

    /** Simple POJO that overrides {@code hashCode()} */
    static class WithHash {
        int a;
        WithHash(int a) { this.a = a; }
        @Override public int hashCode() { return 42; }   // constant on purpose
    }

    /** Node class used to create a cyclic graph */
    static class Node {
        int value;
        Node next;
        Node(int v) { this.value = v; }
    }

    @Test
    public void testDeepHashCode() {
        // 1. null handling – must not throw and should return a deterministic value (0 is the usual convention)
        assertEquals(0, DeepEquals.deepHashCode(null));

        // 2. Primitive array – two equal arrays must yield the same deep hash code
        int[] arr1 = {1, 2, 3};
        int[] arr2 = {1, 2, 3};
        assertEquals(DeepEquals.deepHashCode(arr1), DeepEquals.deepHashCode(arr2));

        // 3. Collection – two equal lists must yield the same deep hash code
        List<String> list1 = Arrays.asList("alpha", "beta", "gamma");
        List<String> list2 = new ArrayList<>(list1);
        assertEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        // 4. Map – two equal maps must yield the same deep hash code
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("one", 1);
        map1.put("two", 2);
        Map<String, Integer> map2 = new LinkedHashMap<>();
        map2.put("two", 2);
        map2.put("one", 1);
        assertEquals(DeepEquals.deepHashCode(map1), DeepEquals.deepHashCode(map2));

        // 5. Object with overridden hashCode – deepHashCode should honour the overridden method
        WithHash wh = new WithHash(7);
        assertEquals(wh.hashCode(), DeepEquals.deepHashCode(wh));

        // 6. Cyclic reference – the method must terminate and return a deterministic int
        Node a = new Node(10);
        Node b = new Node(20);
        a.next = b;
        b.next = a;               // creates a cycle a -> b -> a
        int hashA = DeepEquals.deepHashCode(a);
        int hashB = DeepEquals.deepHashCode(b);
        // The two hashes are not required to be equal, but the call must succeed without StackOverflowError
        // and must be repeatable.
        assertEquals(hashA, DeepEquals.deepHashCode(a));
        assertEquals(hashB, DeepEquals.deepHashCode(b));
    }
}
