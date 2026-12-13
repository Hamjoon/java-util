import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_hashCode_Test {

    /**
     * Simple class whose {@code hashCode()} always returns 42.
     */
    class FixedHash {

        @Override
        public int hashCode() {
            return 42;
        }
    }

    private static Stream<Arguments> additionalScenarioProvider() {
        // ["foo", 123] → 3,149,878
        // ["x", "x"] → 4,801
        // [0,1,2,3,4] → 28,660,961 (int overflow is handled by Java automatically)
        // [true, false] → 40,359
        return Stream.of(Arguments.of(List.of("foo", 123), 3149878), Arguments.of(List.of("x", "x"), 4801), Arguments.of(List.of(0, 1, 2, 3, 4), 28660961), Arguments.of(List.of(true, false), 40359));
    }

//     @Test
//     void hashCode_ofEmptyStandaloneList_matchesArrayList() {
//         List<Integer> concurrentList = new ConcurrentList<>();
//         List<Integer> referenceList = new ArrayList<>();
//         assertEquals(referenceList.hashCode(), concurrentList.hashCode(), "hashCode of an empty ConcurrentList should match that of an empty ArrayList");
//     }

//     @Test
//     void hashCode_ofListWithElements_matchesArrayList() {
//         List<String> concurrentList = new ConcurrentList<>();
//         concurrentList.add("alpha");
//         concurrentList.add("beta");
//         concurrentList.add("gamma");
//         List<String> referenceList = new ArrayList<>();
//         referenceList.add("alpha");
//         referenceList.add("beta");
//         referenceList.add("gamma");
//         assertEquals(referenceList.hashCode(), concurrentList.hashCode(), "hashCode should be based on the list contents");
//     }

//     @Test
//     void hashCode_isConsistentAcrossMultipleCalls() {
//         List<Integer> concurrentList = new ConcurrentList<>();
//         concurrentList.add(10);
//         concurrentList.add(20);
//         concurrentList.add(30);
//         int first = concurrentList.hashCode();
//         int second = concurrentList.hashCode();
//         int third = concurrentList.hashCode();
//         assertEquals(first, second, "hashCode should be consistent on repeated calls");
//         assertEquals(second, third, "hashCode should be consistent on repeated calls");
//     }

//     @Test
//     void hashCode_ofWrappedList_reflectsUnderlyingListChanges() {
//         // Create a backing list and wrap it
//         List<Integer> backingList = new ArrayList<>();
//         backingList.add(1);
//         backingList.add(2);
//         List<Integer> concurrentList = new ConcurrentList<>(backingList);
//         // Initial hashCode should match the backing list
//         assertEquals(backingList.hashCode(), concurrentList.hashCode(), "Initial hashCode must match the underlying list");
//         // Modify the backing list directly
//         backingList.add(3);
//         backingList.remove(Integer.valueOf(1));
//         // The ConcurrentList should see the same changes because it shares the same instance
//         assertEquals(backingList.hashCode(), concurrentList.hashCode(), "hashCode must reflect changes made to the wrapped list");
//     }

//     @Test
//     void hashCode_ofListContainingNulls_behavesLikeArrayList() {
//         List<String> concurrentList = new ConcurrentList<>();
//         concurrentList.add(null);
//         concurrentList.add("test");
//         concurrentList.add(null);
//         List<String> referenceList = new ArrayList<>();
//         referenceList.add(null);
//         referenceList.add("test");
//         referenceList.add(null);
//         assertEquals(referenceList.hashCode(), concurrentList.hashCode(), "hashCode should correctly handle null elements");
//     }

    /**
     * Empty list should have the same hash code as an empty ArrayList (value 1).
     */
//     @Test
//     void hashCode_emptyList_expectedConstant() {
//         List<Object> concurrentList = new ConcurrentList<>();
//         assertEquals(1, concurrentList.hashCode(), "Empty ConcurrentList must return hash code 1 (same as empty ArrayList)");
//     }

    /**
     * Single element "a" – expected 31*1 + 'a'.hashCode() = 128.
     */
//     @Test
//     void hashCode_singleElement_a() {
//         List<String> concurrentList = new ConcurrentList<>();
//         concurrentList.add("a");
//         assertEquals(128, concurrentList.hashCode(), "Hash code for list ['a'] should be 128");
//     }

    /**
     * List ["a", null, "b"] – expected 123106.
     */
//     @Test
//     void hashCode_threeElements_withNull() {
//         List<String> concurrentList = new ConcurrentList<>();
//         concurrentList.add("a");
//         concurrentList.add(null);
//         concurrentList.add("b");
//         assertEquals(123106, concurrentList.hashCode(), "Hash code for list ['a', null, 'b'] should be 123106");
//     }

    /**
     * Two custom objects whose hashCode() always returns 42 – expected 2305.
     */
//     @Test
//     void hashCode_twoCustomObjects_fixedHash() {
//         List<FixedHash> concurrentList = new ConcurrentList<>();
//         concurrentList.add(new FixedHash());
//         concurrentList.add(new FixedHash());
//         assertEquals(2305, concurrentList.hashCode(), "Hash code for two objects with hashCode=42 should be 2305");
//     }

    /**
     * Underlying list throws ConcurrentModificationException – hashCode() must propagate it.
     */
//     @Test
//     void hashCode_propagatesConcurrentModificationException() {
//         @SuppressWarnings("unchecked")
//         List<Object> mockedList = mock(List.class);
//         when(mockedList.hashCode()).thenThrow(new ConcurrentModificationException("simulated CME"));
//         ConcurrentList<Object> concurrentList = new ConcurrentList<>(mockedList);
//         assertThrows(ConcurrentModificationException.class, concurrentList::hashCode, "ConcurrentModificationException should be propagated from the underlying list");
//     }

    /**
     * Underlying list throws IllegalStateException – hashCode() must propagate it.
     */
//     @Test
//     void hashCode_propagatesIllegalStateException() {
//         @SuppressWarnings("unchecked")
//         List<Object> mockedList = mock(List.class);
//         when(mockedList.hashCode()).thenThrow(new IllegalStateException("simulated ISE"));
//         ConcurrentList<Object> concurrentList = new ConcurrentList<>(mockedList);
//         assertThrows(IllegalStateException.class, concurrentList::hashCode, "IllegalStateException should be propagated from the underlying list");
//     }

    /**
     * Null backing list – constructor accepts null, but hashCode() should NPE.
     */
//     @Test
//     void hashCode_nullBackingList_throwsNullPointerException() {
//         // Directly instantiate with a null backing list
//         ConcurrentList<Object> concurrentList = new ConcurrentList<>(null);
//         assertThrows(NullPointerException.class, concurrentList::hashCode, "Calling hashCode on a ConcurrentList with a null backing list should throw NPE");
//     }

    /**
     * Verifies that {@code hashCode()} produces the exact values documented in the JSON test suite
     * for a variety of element combinations.
     */
//     @ParameterizedTest(name = "hashCode for list {0} should be {1}")
//     @MethodSource("additionalScenarioProvider")
//     void hashCode_additionalScenarios(List<Object> elements, int expectedHash) {
//         // Build a ConcurrentList with the same elements
//         ConcurrentList<Object> concurrentList = new ConcurrentList<>();
//         concurrentList.addAll(elements);
//         // Build a reference ArrayList to double‑check the expected value
//         List<Object> reference = new ArrayList<>(elements);
//         assertEquals(reference.hashCode(), expectedHash, "Pre‑condition: reference list hashCode must match the expected value from the spec");
//         // Actual test – compare ConcurrentList hashCode with the reference
//         assertEquals(expectedHash, concurrentList.hashCode(), "ConcurrentList hashCode should match the expected value for the given elements");
//     }
}