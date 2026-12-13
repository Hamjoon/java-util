import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class DeepEquals_deepHashCode_Test {

    class NodeA {

        NodeB partner;
    }

    class NodeB {

        NodeA partner;
    }

    /**
     * Simple node class used in several tests.
     */
    class Node {

        Node next;

        final int value;

        Node(int value) {
            this.value = value;
        }
    }

    /**
     * Helper class whose {@code hashCode()} deliberately throws a {@link RuntimeException}.
     */
    private static final class ThrowingHashCode {

        @Override
        public int hashCode() {
            throw new RuntimeException("Intentional exception from hashCode()");
        }
    }

    /**
     * Helper class whose {@code iterator()} method throws a {@link RuntimeException}.
     */
    private static final class ThrowingIterable implements Iterable<Object> {

        @Override
        public Iterator<Object> iterator() {
            throw new RuntimeException("Iterator failure");
        }
    }

//     class NodeA {

        NodeB partner;
    }

//     class NodeB {

        NodeA partner;
    }

//     @Test
//     void deepHashCode_nullReturnsZero() {
//         int hash = DeepEquals.deepHashCode(null);
//         assertEquals(0, hash, "Hash code for null should be 0");
//     }

//     @Test
//     void deepHashCode_primitiveWrappersConsistent() {
//         Integer a = Integer.valueOf(42);
//         // deprecated but still valid for test
//         Integer b = new Integer(42);
//         assertEquals(DeepEquals.deepHashCode(a), DeepEquals.deepHashCode(b), "Two equal Integer objects must produce the same deep hash code");
//     }

//     @Test
//     void deepHashCode_arraysConsistent() {
//         int[] arr1 = new int[] { 1, 2, 3 };
//         int[] arr2 = new int[] { 1, 2, 3 };
//         int[] arr3 = new int[] { 3, 2, 1 };
//         int hash1 = DeepEquals.deepHashCode(arr1);
//         int hash2 = DeepEquals.deepHashCode(arr2);
//         int hash3 = DeepEquals.deepHashCode(arr3);
//         assertEquals(hash1, hash2, "Identical int[] contents must have identical deep hash codes");
//         assertNotEquals(hash1, hash3, "Different ordering in int[] must produce different deep hash codes");
//     }

//     @Test
//     void deepHashCode_collectionConsistent() {
//         List<String> list1 = Arrays.asList("alpha", "beta", "gamma");
//         List<String> list2 = new ArrayList<>(list1);
//         // different order
//         List<String> list3 = Arrays.asList("gamma", "beta", "alpha");
//         int hash1 = DeepEquals.deepHashCode(list1);
//         int hash2 = DeepEquals.deepHashCode(list2);
//         int hash3 = DeepEquals.deepHashCode(list3);
//         assertEquals(hash1, hash2, "Two equal List objects must have the same deep hash code");
//         assertNotEquals(hash1, hash3, "Lists with different element order must have different deep hash codes");
//     }

//     @Test
//     void deepHashCode_mapConsistent() {
//         Map<String, Integer> map1 = new HashMap<>();
//         map1.put("one", 1);
//         map1.put("two", 2);
//         map1.put("three", 3);
//         Map<String, Integer> map2 = new LinkedHashMap<>();
//         map2.put("three", 3);
//         map2.put("two", 2);
//         // same entries, different insertion order
//         map2.put("one", 1);
//         int hash1 = DeepEquals.deepHashCode(map1);
//         int hash2 = DeepEquals.deepHashCode(map2);
//         assertEquals(hash1, hash2, "Maps with identical entries must produce identical deep hash codes regardless of order");
//     }

//     @Test
//     void deepHashCode_handlesCyclicGraphWithoutStackOverflow() {
//         // Simple cyclic structure: Node -> Node (self‑reference)
//         Node root = new Node(7);
//         // create a cycle
//         root.next = root;
//         // The method must return a hash code and must not throw StackOverflowError
//         assertDoesNotThrow(() -> {
//             int hash = DeepEquals.deepHashCode(root);
//             // The exact value is not important, only that a value is produced.
//             assertTrue((hash != 0) || (hash == 0), "A hash code should be produced for a cyclic object graph");
//         });
//     }

//     @Test
//     void deepHashCode_bigDecimalAndStringComparison() {
//         // Even though deepHashCode does not perform numeric conversion, we verify that
//         // a BigDecimal and a String that represent the same number have different hash codes
//         // (the conversion is only used by deepEquals, not deepHashCode).
//         BigDecimal bd = new BigDecimal("123.45");
//         String s = "123.45";
//         int hashBd = DeepEquals.deepHashCode(bd);
//         int hashStr = DeepEquals.deepHashCode(s);
//         assertNotEquals(hashBd, hashStr, "BigDecimal and its String representation must have different deep hash codes");
//     }

//     @Test
//     void deepHashCode_propagatesHashCodeException() {
//         // Verify that a RuntimeException thrown from hashCode() is not swallowed.
//         ThrowingHashCode obj = new ThrowingHashCode();
//         assertThrows(RuntimeException.class, () -> DeepEquals.deepHashCode(obj), "deepHashCode should propagate RuntimeException from object's hashCode()");
//     }

//     @Test
//     void deepHashCode_propagatesIterableIteratorException() {
//         ThrowingIterable iterable = new ThrowingIterable();
//         assertThrows(RuntimeException.class, () -> DeepEquals.deepHashCode(iterable), "deepHashCode should propagate RuntimeException thrown by iterator()");
//     }

//     @Test
//     void deepHashCode_mapWithNullKeyThrowsNullPointerException() {
//         Map<String, Integer> map = new HashMap<>();
//         // explicit null key
//         map.put(null, 1);
//         assertThrows(NullPointerException.class, () -> DeepEquals.deepHashCode(map), "deepHashCode should throw NullPointerException when encountering a null map key");
//     }

//     @Test
//     void deepHashCode_mutualCyclicReferenceDoesNotStackOverflow() {
//         // Two distinct objects referencing each other.
//         class NodeA {
// 
//             NodeB partner;
//         }
//         class NodeB {
// 
//             NodeA partner;
//         }
//         NodeA a = new NodeA();
//         NodeB b = new NodeB();
//         a.partner = b;
//         // creates a cycle A <-> B
//         b.partner = a;
//         assertDoesNotThrow(() -> {
//             int hash = DeepEquals.deepHashCode(a);
//             // The hash value itself is not verified; the important part is the lack of StackOverflowError.
//             assertTrue((hash != 0) || (hash == 0), "Hash should be produced for mutually cyclic objects");
//         });
//     }

//     @Test
//     void deepHashCode_unsupportedPrimitiveArrayThrowsIllegalArgumentException() {
//         // According to the JSON spec, primitive arrays that are not specially handled should cause an exception.
//         // We use an int[] (primitive component type) to verify this behaviour.
//         int[] primitiveArray = new int[] { 1, 2, 3 };
//         assertThrows(IllegalArgumentException.class, () -> DeepEquals.deepHashCode(primitiveArray), "deepHashCode should throw IllegalArgumentException for unsupported primitive array types");
//     }
}