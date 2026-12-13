import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SealableList_containsAll_Test {

//     private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    class BadHashCodeObjectLocal {

        @Override
        public int hashCode() {
            throw new RuntimeException("Bad hashCode");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Helper class whose {@code hashCode()} throws an exception.
     */
    class BadHashCodeObject {

        @Override
        public int hashCode() {
            throw new RuntimeException("Bad hashCode");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

//     class BadHashCodeObjectLocal {

        @Override
        public int hashCode() {
            throw new RuntimeException("Bad hashCode");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the sealed flag starts as *unsealed*
        sealedState = false;
        // Initialise the list with a mutable backing collection and the supplier
//         list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(10);
        list.add(20);
        list.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        list = null;
    }

//     private static Stream<Arguments> provideNormalCases() {
//         return Stream.of(Arguments.of(Arrays.asList(1, 2, 3), Arrays.asList(1, 2), true, "Subset [1,2] is fully contained"), Arguments.of(Arrays.asList(1, 2, 3), Arrays.asList(4), false, "Superset contains element 4 which is absent"), Arguments.of(Collections.emptyList(), Collections.emptyList(), true, "Both list and collection are empty"), Arguments.of(Collections.emptyList(), Arrays.asList("a"), false, "Empty list but collection contains \"a\""), Arguments.of(Arrays.asList(null, "a"), Collections.singletonList(null), true, "List contains null and collection asks only for null"), Arguments.of(Arrays.asList(null, "a"), Collections.singletonList("b"), false, "List contains null and \"a\" but collection asks for \"b\""), Arguments.of(Arrays.asList(1, 2, 3), Arrays.asList(1, 1, 2), true, "Collection has duplicates [1,1,2]"), Arguments.of(Arrays.asList(1, 1, 2), Collections.singletonList(1), true, "List has duplicate 1s, collection asks for single 1"), Arguments.of(Arrays.asList(1, 1, 2), Arrays.asList(2, 1), true, "Collection [2,1] order different from list order"), Arguments.of(Arrays.asList(1, 1, 2), Collections.singletonList(3), false, "List [1,1,2] does not contain 3"), Arguments.of(Arrays.asList(1, 2, 3), new LinkedHashSet<>(Arrays.asList(2, 3)), true, "LinkedHashSet {2,3} is fully present"), Arguments.of(Arrays.asList(1, 2, 3), Collections.singletonList(1L), false, "Collection contains Long 1L while list has Integer 1"));
//     }

//     @Test
//     void containsAll_ReturnsTrue_WhenAllElementsPresent() {
//         Collection<Integer> subset = Arrays.asList(10, 20);
//         assertTrue(list.containsAll(subset), "containsAll should return true when every element is in the list");
//     }

//     @Test
//     void containsAll_ReturnsFalse_WhenMissingElement() {
//         // 40 is not in the list
//         Collection<Integer> superset = Arrays.asList(10, 20, 40);
//         assertFalse(list.containsAll(superset), "containsAll should return false when any element is missing");
//     }

    @Test
    void containsAll_ReturnsTrue_ForEmptyCollection() {
        Collection<Integer> empty = Collections.emptyList();
        assertTrue(list.containsAll(empty), "containsAll should return true for an empty collection");
    }

//     @Test
//     void containsAll_HandlesNullElementsCorrectly() {
//         // List does not contain null, so a collection that includes null must return false
//         Collection<Integer> withNull = Arrays.asList(10, null);
//         assertFalse(list.containsAll(withNull), "containsAll should return false when collection contains null not present in the list");
//     }

//     @Test
//     void containsAll_OperatesWhenSealed() {
//         // Seal the list – the operation should still be allowed because it does not modify state
//         sealedState = true;
//         Collection<Integer> subset = Arrays.asList(10, 30);
//         assertTrue(list.containsAll(subset), "containsAll should work even when the list is sealed");
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("provideNormalCases")
//     void containsAll_NormalCases(List<Object> backing, Collection<?> col, boolean expectedResult, String description) {
//         // Initialise the list with the supplied backing collection
//         list = new SealableList<>(new ArrayList<>(backing), sealedSupplier);
//         boolean result = list.containsAll(col);
//         assertEquals(expectedResult, result, () -> "Unexpected result for case: " + description);
//     }

//     @Test
//     void containsAll_NullCollection_ThrowsNPE() {
//         list = new SealableList<>(new ArrayList<>(Arrays.asList(1, 2, 3)), sealedSupplier);
//         assertThrows(NullPointerException.class, () -> list.containsAll(null), "Passing null collection must result in NullPointerException");
//     }

//     @Test
//     void containsAll_NullUnderlyingList_ThrowsNPE() {
//         // Construct a SealableList with a null backing list – this mimics the scenario
//         // described in the JSON test case.
//         list = new SealableList<>(null, sealedSupplier);
//         assertThrows(NullPointerException.class, () -> list.containsAll(Collections.emptyList()), "When the underlying list is null, containsAll should throw NPE");
//     }

//     @Test
//     void containsAll_CollectionIteratorThrowsRuntimeException() {
//         // Mock a collection whose iterator throws RuntimeException on next()
//         @SuppressWarnings("unchecked")
//         Collection<Object> badIterCollection = mock(Collection.class);
//         Iterator<Object> badIter = mock(Iterator.class);
//         when(badIter.hasNext()).thenReturn(true);
//         when(badIter.next()).thenThrow(new RuntimeException("Iterator failure"));
//         when(badIterCollection.iterator()).thenReturn(badIter);
//         when(badIterCollection.isEmpty()).thenReturn(false);
//         list = new SealableList<>(new ArrayList<>(Arrays.asList(1, 2, 3)), sealedSupplier);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> list.containsAll(badIterCollection), "RuntimeException from iterator should propagate");
//         assertEquals("Iterator failure", ex.getMessage());
//     }

//     @Test
//     void containsAll_CollectionElementBadHashCode_ThrowsRuntimeException() {
//         // Element whose hashCode throws RuntimeException
//         class BadHashCodeObjectLocal {
// 
//             @Override
//             public int hashCode() {
//                 throw new RuntimeException("Bad hashCode");
//             }
// 
//             @Override
//             public boolean equals(Object o) {
//                 return this == o;
//             }
//         }
//         Collection<Object> coll = Collections.singletonList(new BadHashCodeObjectLocal());
//         list = new SealableList<>(new ArrayList<>(Arrays.asList(new BadHashCodeObjectLocal())), sealedSupplier);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> list.containsAll(coll), "RuntimeException from hashCode should propagate");
//         assertEquals("Bad hashCode", ex.getMessage());
//     }

//     @Test
//     void containsAll_CollectionConcurrentModification_ThrowsCME() {
//         // Mock a collection whose iterator throws ConcurrentModificationException on next()
//         @SuppressWarnings("unchecked")
//         Collection<Object> concurrentColl = mock(Collection.class);
//         Iterator<Object> iterator = mock(Iterator.class);
//         when(iterator.hasNext()).thenReturn(true);
//         when(iterator.next()).thenThrow(new ConcurrentModificationException("CMOD"));
//         when(concurrentColl.iterator()).thenReturn(iterator);
//         when(concurrentColl.isEmpty()).thenReturn(false);
//         list = new SealableList<>(new ArrayList<>(Arrays.asList(1, 2, 3)), sealedSupplier);
//         assertThrows(ConcurrentModificationException.class, () -> list.containsAll(concurrentColl), "ConcurrentModificationException should propagate");
//     }
}