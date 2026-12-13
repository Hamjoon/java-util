package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactMap_containsValue_Test {

    /* -------------------------------------------------------------
     * 20. Helper class used for custom equality tests.
     * ------------------------------------------------------------- */
    private static final class Person {

        private final String name;

        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person person = (Person) o;
            return age == person.age && Objects.equals(name, person.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }

        @Override
        public String toString() {
            return "Person{name='" + name + '\'' + ", age=" + age + '}';
        }
    }

    /* -------------------------------------------------------------
     *  Helper: creates a CompactMap with a configurable compactSize
     *  and a deterministic backing map implementation.  The overridden
     *  getSingleValueKey() ensures that the “single‑entry” optimisation
     *  is not triggered unintentionally.
     * ------------------------------------------------------------- */
//     private CompactMap<String, Integer> newCompactMap(final int compactSize) {
//         return new CompactMap<K, V>() {
// 
//             @Override
//             protected int compactSize() {
//                 return compactSize;
//             }
// 
//             @Override
//             protected Map<K, V> getNewMap() {
//                 return new LinkedHashMap<>();
//             }
// 
//             @Override
//             @SuppressWarnings("unchecked")
//             protected K getSingleValueKey() {
//                 // Use a key that we will never insert in the tests that
//                 // exercise the compact‑array and backing‑map states.
//                 return (K) "SPECIAL_SINGLE_KEY";
//             }
//         };
//     }

    /* -------------------------------------------------------------
     *  Utility to force the private field {@code val} to a desired state.
     * ------------------------------------------------------------- */
    private void setInternalVal(CompactMap<?, ?> map, Object newVal) throws Exception {
        Field f = CompactMap.class.getDeclaredField("val");
        f.setAccessible(true);
        f.set(map, newVal);
    }

    /* -------------------------------------------------------------
     *  1. Empty map – should always return false.
     * ------------------------------------------------------------- */
    @Test
    void containsValue_EmptyMap_ReturnsFalse() {
        CompactMap<String, Integer> map = newCompactMap(3);
        assertTrue(map.isEmpty(), "Map must be empty initially");
        assertFalse(map.containsValue(42), "Empty map must not contain any value");
        assertFalse(map.containsValue(null), "Empty map must not contain null");
    }

    /* -------------------------------------------------------------
     *  2. Single‑entry state – value is stored directly (not in an array).
     * ------------------------------------------------------------- */
    @Test
    void containsValue_SingleEntry_ReturnsCorrectResult() {
        CompactMap<String, Integer> map = newCompactMap(5);
        // Use the overridden single‑value key to store a single entry.
        map.put("SPECIAL_SINGLE_KEY", 100);
        assertEquals(1, map.size());
        assertTrue(map.containsValue(100), "Map should contain the stored value");
        assertFalse(map.containsValue(200), "Map should not contain a value that was not added");
        assertFalse(map.containsValue(null), "Map should not contain null when only a non‑null value is stored");
    }

    /* -------------------------------------------------------------
     *  3. Compact‑array state (2 … compactSize entries).
     * ------------------------------------------------------------- */
    @Test
    void containsValue_CompactArray_ReturnsCorrectResult() {
        // compactSize = 5
        CompactMap<String, Integer> map = newCompactMap(5);
        map.put("alpha", 1);
        // size == 2 → internal Object[] representation
        map.put("beta", 2);
        // still ≤ compactSize, stays in array
        map.put("gamma", 3);
        assertEquals(3, map.size());
        assertTrue(map.containsValue(2), "Value 2 should be found in compact array");
        assertTrue(map.containsValue(3), "Value 3 should be found in compact array");
        assertFalse(map.containsValue(99), "Value 99 is not present");
        assertFalse(map.containsValue(null), "Null is not present");
    }

    /* -------------------------------------------------------------
     *  4. Backing‑map state (> compactSize entries).
     * ------------------------------------------------------------- */
    @Test
    void containsValue_BackingMap_ReturnsCorrectResult() {
        // compactSize = 2
        CompactMap<String, Integer> map = newCompactMap(2);
        map.put("one", 10);
        map.put("two", 20);
        // Adding the third entry forces a transition to a regular Map.
        map.put("three", 30);
        assertEquals(3, map.size());
        assertTrue(map.containsValue(10), "Backing map must contain value 10");
        assertTrue(map.containsValue(30), "Backing map must contain value 30");
        assertFalse(map.containsValue(999), "Backing map must not contain absent value");
        assertFalse(map.containsValue(null), "Backing map must not contain null when not added");
    }

    /* -------------------------------------------------------------
     *  5. Null value handling – a map may store null as a value.
     * ------------------------------------------------------------- */
    @Test
    void containsValue_NullValueHandledCorrectly() {
        CompactMap<String, Integer> map = newCompactMap(4);
        // store a null value
        map.put("key1", null);
        map.put("key2", 5);
        assertTrue(map.containsValue(null), "Map should report that it contains a null value");
        assertTrue(map.containsValue(5), "Map should still report existing non‑null values");
    }

    /* -------------------------------------------------------------
     *  6. Array representation – value present (apple) returns true.
     * ------------------------------------------------------------- */
//     @Test
//     void containsValue_Array_ApplePresent() throws Exception {
//         CompactMap<String, String> map = newCompactMap(10);
//         Object[] internal = new Object[] { "key1", "apple", "key2", "banana" };
//         setInternalVal(map, internal);
//         assertTrue(map.containsValue("apple"));
//     }

    /* -------------------------------------------------------------
     *  7. Array representation – value absent (orange) returns false.
     * ------------------------------------------------------------- */
//     @Test
//     void containsValue_Array_OrangeAbsent() throws Exception {
//         CompactMap<String, String> map = newCompactMap(10);
//         Object[] internal = new Object[] { "key1", "apple", "key2", "banana" };
//         setInternalVal(map, internal);
//         assertFalse(map.containsValue("orange"));
//     }

    /* -------------------------------------------------------------
     *  8. Array representation – null value present returns true.
     * ------------------------------------------------------------- */
//     @Test
//     void containsValue_Array_NullValuePresent() throws Exception {
//         CompactMap<String, String> map = newCompactMap(10);
//         Object[] internal = new Object[] { "key1", "value1", "key3", null };
//         setInternalVal(map, internal);
//         assertTrue(map.containsValue(null));
//     }

    /* -------------------------------------------------------------
     *  9. Array representation – duplicate values ("dup") returns true.
     * ------------------------------------------------------------- */
//     @Test
//     void containsValue_Array_DuplicateValues() throws Exception {
//         CompactMap<String, String> map = newCompactMap(10);
//         Object[] internal = new Object[] { "k1", "dup", "k2", "dup" };
//         setInternalVal(map, internal);
//         assertTrue(map.containsValue("dup"));
//     }

    /* -------------------------------------------------------------
     * 10. Array representation – searched value equals a key (false).
     * ------------------------------------------------------------- */
//     @Test
//     void containsValue_Array_ValueEqualsKey_ReturnsFalse() throws Exception {
//         CompactMap<String, String> map = newCompactMap(10);
//         Object[] internal = new Object[] { "keyOnly", "value1", "key2", "value2" };
//         setInternalVal(map, internal);
//         assertFalse(map.containsValue("keyOnly"));
//     }

    /* -------------------------------------------------------------
     * 11. Empty array representation – always false.
     * ------------------------------------------------------------- */
//     @Test
//     void containsValue_EmptyArray_ReturnsFalse() throws Exception {
//         CompactMap<String, String> map = newCompactMap(10);
//         // empty Object[]
//         Object[] internal = new Object[0];
//         setInternalVal(map, internal);
//         assertFalse(map.containsValue("any"));
//     }

    /* -------------------------------------------------------------
     * 12. Map representation – empty map returns false.
     * ------------------------------------------------------------- */
//     @Test
//     void containsValue_EmptyBackingMap_ReturnsFalse() throws Exception {
//         CompactMap<String, String> map = newCompactMap(2);
//         // empty
//         Map<String, String> backing = new HashMap<>();
//         setInternalVal(map, backing);
//         assertFalse(map.containsValue("nothing"));
//     }

    /* -------------------------------------------------------------
     * 13. Map representation – duplicate values (100) returns true.
     * ------------------------------------------------------------- */
    @Test
    void containsValue_Map_DuplicateValues() throws Exception {
        CompactMap<String, Integer> map = newCompactMap(2);
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 100);
        backing.put("b", 100);
        backing.put("c", 200);
        setInternalVal(map, backing);
        assertTrue(map.containsValue(100));
    }

    /* -------------------------------------------------------------
     * 14. Map representation – numeric type mismatch (Integer vs Long) returns false.
     * ------------------------------------------------------------- */
    @Test
    void containsValue_Map_NumericTypeMismatch() throws Exception {
        CompactMap<String, Integer> map = newCompactMap(2);
        Map<String, Integer> backing = new HashMap<>();
        // Integer
        backing.put("num", 42);
        setInternalVal(map, backing);
        // Long – should not match
        assertFalse(map.containsValue(42L));
    }

    /* -------------------------------------------------------------
     * 15. Map representation – Double.NaN handling (true).
     * ------------------------------------------------------------- */
//     @Test
//     void containsValue_Map_DoubleNaN() throws Exception {
//         CompactMap<String, Double> map = newCompactMap(2);
//         Map<String, Double> backing = new HashMap<>();
//         backing.put("nan", Double.NaN);
//         setInternalVal(map, backing);
//         assertTrue(map.containsValue(Double.NaN));
//     }

    /* -------------------------------------------------------------
     * 16. Map representation – custom object equality.
     * ------------------------------------------------------------- */
//     @Test
//     void containsValue_Map_CustomObjectEquality() throws Exception {
//         CompactMap<String, Person> map = newCompactMap(2);
//         Map<String, Person> backing = new HashMap<>();
//         backing.put("p1", new Person("John", 30));
//         backing.put("p2", new Person("Jane", 25));
//         setInternalVal(map, backing);
//         // Different instance but equal by content
//         assertTrue(map.containsValue(new Person("John", 30)));
//         // Different content
//         assertFalse(map.containsValue(new Person("John", 31)));
//     }

    /* -------------------------------------------------------------
     * 17. Odd‑length internal array – should throw ArrayIndexOutOfBoundsException.
     * ------------------------------------------------------------- */
//     @Test
//     void containsValue_Array_OddLength_ThrowsException() throws Exception {
//         CompactMap<String, String> map = newCompactMap(10);
//         // length 1 (odd)
//         Object[] internal = new Object[] { "onlyKey" };
//         setInternalVal(map, internal);
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> map.containsValue("any"));
//     }

    /* -------------------------------------------------------------
     * 18. Internal {@code val} set to null – NullPointerException expected.
     * ------------------------------------------------------------- */
//     @Test
//     void containsValue_NullInternalVal_ThrowsNPE() throws Exception {
//         CompactMap<String, String> map = newCompactMap(10);
//         setInternalVal(map, null);
//         assertThrows(NullPointerException.class, () -> map.containsValue("anything"));
//     }

    /* -------------------------------------------------------------
     * 19. Illegal state sentinel (non‑array, non‑Map, non‑EMPTY_MAP) – should
     *     result in IllegalStateException from getLogicalSingleValue().
     * ------------------------------------------------------------- */
//     @Test
//     void containsValue_IllegalStateSentinel_ThrowsIllegalStateException() throws Exception {
//         CompactMap<String, String> map = newCompactMap(10);
//         // arbitrary sentinel
//         setInternalVal(map, new Object());
//         assertThrows(IllegalStateException.class, () -> map.containsValue("whatever"));
//     }
}