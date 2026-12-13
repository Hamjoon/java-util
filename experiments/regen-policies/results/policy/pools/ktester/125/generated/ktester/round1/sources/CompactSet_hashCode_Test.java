package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class CompactSet_hashCode_Test {

    /**
     * Simple user‑defined object with proper equals/hashCode.
     */
    private static final class CustomObj {

        final int value;

        CustomObj(int v) {
            this.value = v;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomObj) && ((CustomObj) o).value == value;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(value);
        }

        @Override
        public String toString() {
            return "CustomObj(" + value + ')';
        }
    }

    /**
     * Helper to replace the final {@code map} field via reflection.
     */
    private static void injectMap(CompactSet<?> set, CompactMap<?, ?> map) throws Exception {
        Field f = CompactSet.class.getDeclaredField("map");
        f.setAccessible(true);
        // remove final modifier (works on most JVMs)
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        f.set(set, map);
    }

    @Test
    void hashCodeEmptySet_matchesHashSet() {
        Set<String> compact = new CompactSet<>();
        Set<String> reference = new HashSet<>();
        assertTrue(compact.isEmpty(), "CompactSet should be empty initially");
        assertEquals(reference.hashCode(), compact.hashCode(), "hashCode of an empty CompactSet must equal hashCode of an empty HashSet");
    }

    @Test
    void hashCodeWithElements_matchesHashSet() {
        Set<String> compact = new CompactSet<>();
        compact.add("apple");
        compact.add("banana");
        compact.add("cherry");
        Set<String> reference = new HashSet<>();
        reference.add("apple");
        reference.add("banana");
        reference.add("cherry");
        assertEquals(reference.hashCode(), compact.hashCode(), "hashCode of CompactSet with elements must equal hashCode of a HashSet with the same elements");
    }

    @Test
    void hashCodeIsConsistentAfterMutations() {
        Set<Integer> compact = new CompactSet<>();
        Set<Integer> reference = new HashSet<>();
        // add a few numbers
        for (int i = 0; i < 5; i++) {
            compact.add(i);
            reference.add(i);
        }
        assertEquals(reference.hashCode(), compact.hashCode(), "hashCode after initial additions should match");
        // remove one element
        compact.remove(2);
        reference.remove(2);
        assertEquals(reference.hashCode(), compact.hashCode(), "hashCode after removal should still match");
        // add a new element
        compact.add(99);
        reference.add(99);
        assertEquals(reference.hashCode(), compact.hashCode(), "hashCode after adding a new element should still match");
    }

    @Test
    void hashCodeHandlesNullElement() {
        Set<String> compact = new CompactSet<>();
        Set<String> reference = new HashSet<>();
        // Both sets allow a single null element
        compact.add(null);
        reference.add(null);
        assertEquals(reference.hashCode(), compact.hashCode(), "hashCode with a null element must be consistent with a regular HashSet");
    }

    @Test
    void hashCodeWithBuilderConfiguration_behavesLikeStandardSet() {
        // Build a CompactSet with a custom configuration (case‑insensitive, sorted order)
        CompactSet<String> compact = // case‑insensitive
        CompactSet.<String>builder().caseSensitive(false).sortedOrder().compactSize(50).build();
        // Add elements that differ only by case
        compact.add("Apple");
        compact.add("banana");
        compact.add("CHERRY");
        // Because the set is case‑insensitive, the effective elements are lower‑cased
        Set<String> reference = new HashSet<>();
        reference.add("apple");
        reference.add("banana");
        reference.add("cherry");
        assertEquals(reference.hashCode(), compact.hashCode(), "hashCode of a case‑insensitive CompactSet must reflect the logical (case‑folded) elements");
    }

    @Test
    void hashCode_singleElement_matchesHashSet() {
        Set<String> compact = new CompactSet<>();
        compact.add("elem");
        Set<String> reference = new HashSet<>(Collections.singleton("elem"));
        assertEquals(reference.hashCode(), compact.hashCode(), "Hash code with a single element must match a regular HashSet");
    }

    @Test
    void hashCode_multipleElements_matchesHashSet() {
        Set<String> compact = new CompactSet<>();
        compact.addAll(Arrays.asList("a", "b", "c"));
        Set<String> reference = new HashSet<>(Arrays.asList("a", "b", "c"));
        assertEquals(reference.hashCode(), compact.hashCode(), "Hash code with several elements must be order‑independent and match HashSet");
    }

    @ParameterizedTest
    @ValueSource(strings = { "xyz", "zyx" })
    void hashCode_orderIndependence(String order) {
        List<String> first = Arrays.asList("x", "y", "z");
        List<String> second = Arrays.asList("z", "y", "x");
        CompactSet<String> set1 = new CompactSet<>();
        CompactSet<String> set2 = new CompactSet<>();
        (order.equals("xyz") ? set1 : set2).addAll(first);
        (order.equals("xyz") ? set2 : set1).addAll(second);
        assertEquals(set1.hashCode(), set2.hashCode(), "Hash code must be independent of insertion order");
    }

    @Test
    void hashCode_consistency_multipleCalls() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        int first = set.hashCode();
        int second = set.hashCode();
        int third = set.hashCode();
        assertAll(() -> assertEquals(first, second, "Second call should return same hash code"), () -> assertEquals(second, third, "Third call should return same hash code"));
    }

    @Test
    void hashCode_afterModification_additionChangesHash() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("a", "b"));
        int before = set.hashCode();
        set.add("c");
        int after = set.hashCode();
        assertNotEquals(before, after, "Hash code must change after adding a new element");
    }

    @Test
    void hashCode_afterModification_removalChangesHash() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        int before = set.hashCode();
        set.remove("b");
        int after = set.hashCode();
        assertNotEquals(before, after, "Hash code must change after removing an element");
    }

    @Test
    void hashCode_afterClear_resetsToEmptyHash() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        assertEquals(new HashSet<>().hashCode(), set.hashCode(), "Hash code after clear must equal hash code of an empty set");
    }

    @Test
    void hashCode_afterAddAll_matchesReference() {
        CompactSet<Integer> set = new CompactSet<>();
        List<Integer> elems = Arrays.asList(1, 2, 3, 4);
        set.addAll(elems);
        Set<Integer> reference = new HashSet<>(elems);
        assertEquals(reference.hashCode(), set.hashCode(), "Hash code after addAll must match a regular HashSet with the same elements");
    }

    @Test
    void hashCode_afterRetainAll_matchesReference() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("keep1", "keep2", "drop"));
        set.retainAll(Arrays.asList("keep1", "keep2"));
        Set<String> reference = new HashSet<>(Arrays.asList("keep1", "keep2"));
        assertEquals(reference.hashCode(), set.hashCode(), "Hash code after retainAll must reflect only retained elements");
    }

    @Test
    void hashCode_afterRemoveAll_matchesReference() {
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        set.removeAll(Collections.singleton("b"));
        Set<String> reference = new HashSet<>(Arrays.asList("a", "c"));
        assertEquals(reference.hashCode(), set.hashCode(), "Hash code after removeAll must match the remaining elements");
    }

    @Test
    void hashCode_withDuplicateAdditions_isIdempotent() {
        CompactSet<String> set = new CompactSet<>();
        set.add("dup");
        // duplicate – should be ignored
        set.add("dup");
        set.add("unique");
        Set<String> reference = new HashSet<>(Arrays.asList("dup", "unique"));
        assertEquals(reference.hashCode(), set.hashCode(), "Duplicate additions must not affect hash code");
    }

    @Test
    void hashCode_withCustomObjects_matchesReference() {
        CompactSet<CustomObj> set = new CompactSet<>();
        CustomObj o1 = new CustomObj(5);
        CustomObj o2 = new CustomObj(10);
        set.add(o1);
        set.add(o2);
        Set<CustomObj> reference = new HashSet<>(Arrays.asList(o1, o2));
        assertEquals(reference.hashCode(), set.hashCode(), "Hash code must correctly incorporate custom objects' hash codes");
    }

    @Test
    void hashCode_nullInternalMap_throwsNPE() throws Exception {
        CompactSet<String> set = new CompactSet<>();
        // Replace the internal map with null
        injectMap(set, null);
        assertThrows(NullPointerException.class, set::hashCode, "Calling hashCode when internal map is null must throw NPE");
    }

//     @Test
//     void hashCode_keySetReturnsNull_throwsNPE() throws Exception {
//         // Mock CompactMap so that keySet() returns null
//         @SuppressWarnings("unchecked")
//         CompactMap<String, Object> mockMap = mock(CompactMap.class);
//         when(mockMap.keySet()).thenReturn(null);
//         CompactSet<String> set = new CompactSet<>();
//         injectMap(set, mockMap);
//         assertThrows(NullPointerException.class, set::hashCode, "If map.keySet() returns null, hashCode() should throw NPE");
//     }

//     @Test
//     void hashCode_keySetHashCodeThrows_propagatesException() throws Exception {
//         // Create a Set whose hashCode() throws UnsupportedOperationException
//         Set<Object> badSet = new AbstractSet<>() {
// 
//             @Override
//             public Iterator<Object> iterator() {
//                 return Collections.emptyIterator();
//             }
// 
//             @Override
//             public int size() {
//                 return 0;
//             }
// 
//             @Override
//             public int hashCode() {
//                 throw new UnsupportedOperationException("bad hashCode");
//             }
//         };
//         @SuppressWarnings("unchecked")
//         CompactMap<Object, Object> mockMap = mock(CompactMap.class);
//         when(mockMap.keySet()).thenReturn(badSet);
//         CompactSet<Object> set = new CompactSet<>();
//         injectMap(set, mockMap);
//         assertThrows(UnsupportedOperationException.class, set::hashCode, "Exception from underlying keySet.hashCode() must be propagated");
//     }

//     @Test
//     void hashCode_concurrentModification_throwsCME() throws Exception {
//         // The injected Set will simulate a fail‑fast iterator by throwing CME
//         // when its hashCode() method is invoked.
//         Set<Object> cmeSet = new AbstractSet<>() {
// 
//             @Override
//             public Iterator<Object> iterator() {
//                 return Collections.emptyIterator();
//             }
// 
//             @Override
//             public int size() {
//                 return 0;
//             }
// 
//             @Override
//             public int hashCode() {
//                 throw new ConcurrentModificationException("simulated CME");
//             }
//         };
//         @SuppressWarnings("unchecked")
//         CompactMap<Object, Object> mockMap = mock(CompactMap.class);
//         when(mockMap.keySet()).thenReturn(cmeSet);
//         CompactSet<Object> set = new CompactSet<>();
//         injectMap(set, mockMap);
//         assertThrows(ConcurrentModificationException.class, set::hashCode, "Concurrent modification during hashCode calculation must result in CME");
//     }

    @Test
    void hashCode_nullElement_matchesReference() {
        CompactSet<String> set = new CompactSet<>();
        set.add(null);
        Set<String> reference = new HashSet<>();
        reference.add(null);
        assertEquals(reference.hashCode(), set.hashCode(), "Hash code with a null element must match a regular HashSet");
    }
}