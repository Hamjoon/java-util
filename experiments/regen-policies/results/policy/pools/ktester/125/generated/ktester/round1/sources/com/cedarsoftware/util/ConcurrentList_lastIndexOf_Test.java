import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_lastIndexOf_Test {

    @Mock
    private List<Integer> mockBackingList;

//     private ConcurrentList<Integer> concurrentList;

    class Custom {

        private final String value;

        Custom(String v) {
            this.value = v;
        }

        @Override
        public boolean equals(Object o) {
            if (o instanceof String) {
                return value.equals(o);
            }
            if (o instanceof Custom) {
                return value.equals(((Custom) o).value);
            }
            return false;
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }
    }

    /**
     * Helper class used by a few tests to verify custom equals handling.
     */
//     class Custom {

        private final String value;

        Custom(String v) {
            this.value = v;
        }

        @Override
        public boolean equals(Object o) {
            if (o instanceof String) {
                return value.equals(o);
            }
            if (o instanceof Custom) {
                return value.equals(((Custom) o).value);
            }
            return false;
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }
    }

//     class Custom {

        private final String value;

        Custom(String v) {
            this.value = v;
        }

        @Override
        public boolean equals(Object o) {
            if (o instanceof String) {
                return value.equals(o);
            }
            if (o instanceof Custom) {
                return value.equals(((Custom) o).value);
            }
            return false;
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }
    }

    /**
     * Helper class used by a few tests to verify custom equals handling.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Wrap the mocked list with ConcurrentList for the mocked‑backing‑list tests.
//         concurrentList = new ConcurrentList<>(mockBackingList);
    }

    @Test
    void testLastIndexOfFound() {
        // Arrange
        Integer element = 42;
        when(mockBackingList.lastIndexOf(element)).thenReturn(5);
        // Act
        int result = concurrentList.lastIndexOf(element);
        // Assert
        assertEquals(5, result, "lastIndexOf should return the index supplied by the backing list");
        verify(mockBackingList, times(1)).lastIndexOf(element);
    }

    @Test
    void testLastIndexOfNotFound() {
        // Arrange
        String element = "missing";
        when(mockBackingList.lastIndexOf(element)).thenReturn(-1);
        // Act
        int result = concurrentList.lastIndexOf(element);
        // Assert
        assertEquals(-1, result, "lastIndexOf should return -1 when the element is not present");
        verify(mockBackingList, times(1)).lastIndexOf(element);
    }

    @Test
    void testLastIndexOfWithNullElement() {
        // Arrange
        when(mockBackingList.lastIndexOf(null)).thenReturn(0);
        // Act
        int result = concurrentList.lastIndexOf(null);
        // Assert
        assertEquals(0, result, "lastIndexOf should correctly handle null elements");
        verify(mockBackingList, times(1)).lastIndexOf(null);
    }

//     @Test
//     void testLastIndexOfWithRealBackingList() {
//         // Use the no‑arg constructor which creates its own ArrayList backing store
//         ConcurrentList<Integer> realList = new ConcurrentList<>();
//         realList.add(1);
//         realList.add(2);
//         realList.add(3);
//         // duplicate element
//         realList.add(2);
//         // The last occurrence of 2 should be at index 3
//         assertEquals(3, realList.lastIndexOf(2), "Should return the last index of the element");
//         // Element not present should yield -1
//         assertEquals(-1, realList.lastIndexOf(99), "Should return -1 when element is absent");
//         // Null handling (ArrayList permits null)
//         realList.add(null);
//         realList.add(5);
//         assertEquals(4, realList.lastIndexOf(null), "Should return the index of the last null element");
//     }

//     @Test
//     @DisplayName("Empty list should return -1 for any searched element")
//     void testEmptyList() {
//         ConcurrentList<String> list = new ConcurrentList<>();
//         assertEquals(-1, list.lastIndexOf("any"), "Empty list must return -1");
//     }

//     @Test
//     @DisplayName("Single element list – present and absent cases")
//     void testSingleElementList() {
//         ConcurrentList<String> list = new ConcurrentList<>();
//         list.add("A");
//         assertEquals(0, list.lastIndexOf("A"), "Existing element should be found at index 0");
//         assertEquals(-1, list.lastIndexOf("B"), "Non‑existent element should yield -1");
//     }

//     @Test
//     @DisplayName("Multiple elements without duplicates")
//     void testMultipleElementsNoDuplicates() {
//         ConcurrentList<String> list = new ConcurrentList<>();
//         list.add("A");
//         list.add("B");
//         list.add("C");
//         list.add("D");
//         assertEquals(2, list.lastIndexOf("C"), "Should return the sole index of C");
//         assertEquals(-1, list.lastIndexOf("E"), "Missing element should return -1");
//     }

//     @Test
//     @DisplayName("Multiple elements with duplicates")
//     void testMultipleElementsWithDuplicates() {
//         ConcurrentList<String> list = new ConcurrentList<>();
//         list.add("X");
//         list.add("Y");
//         list.add("X");
//         list.add("Z");
//         list.add("X");
//         assertEquals(4, list.lastIndexOf("X"), "Should return the index of the last X");
//         assertEquals(1, list.lastIndexOf("Y"), "Y occurs only once at index 1");
//     }

//     @Test
//     @DisplayName("Null element handling – list with nulls and empty list")
//     void testNullElementHandling() {
//         // List containing nulls
//         ConcurrentList<String> listWithNulls = new ConcurrentList<>();
//         listWithNulls.add("A");
//         listWithNulls.add(null);
//         listWithNulls.add("B");
//         listWithNulls.add(null);
//         assertEquals(3, listWithNulls.lastIndexOf(null), "Should return index of the last null (3)");
//         // Empty list – searching for null
//         ConcurrentList<String> emptyList = new ConcurrentList<>();
//         assertEquals(-1, emptyList.lastIndexOf(null), "Empty list should return -1 for null search");
//     }

//     @Test
//     @DisplayName("Boundary indices – first and last elements")
//     void testBoundaryIndices() {
//         ConcurrentList<String> list = new ConcurrentList<>();
//         list.add("first");
//         list.add("middle");
//         list.add("last");
//         assertEquals(0, list.lastIndexOf("first"), "First element should be found at index 0");
//         assertEquals(2, list.lastIndexOf("last"), "Last element should be found at index 2");
//     }

//     @Test
//     @DisplayName("All identical elements")
//     void testAllIdenticalElements() {
//         ConcurrentList<String> list = new ConcurrentList<>();
//         list.add("G");
//         list.add("G");
//         list.add("G");
//         assertEquals(2, list.lastIndexOf("G"), "Should return the last index (2) when all elements are identical");
//     }

//     @Test
//     @DisplayName("Mixed type elements")
//     void testMixedTypeElements() {
//         ConcurrentList<Object> list = new ConcurrentList<>();
//         list.add("A");
//         list.add(1);
//         list.add("A");
//         list.add(2);
//         assertEquals(1, list.lastIndexOf(1), "Integer 1 should be found at index 1");
//         assertEquals(2, list.lastIndexOf("A"), "Last occurrence of \"A\" should be at index 2");
//     }

//     @Test
//     @DisplayName("Custom equals object")
//     void testCustomEqualsObject() {
//         // Custom class whose equals() returns true when compared to a matching String
//         class Custom {
// 
//             private final String value;
// 
//             Custom(String v) {
//                 this.value = v;
//             }
// 
//             @Override
//             public boolean equals(Object o) {
//                 if (o instanceof String) {
//                     return value.equals(o);
//                 }
//                 if (o instanceof Custom) {
//                     return value.equals(((Custom) o).value);
//                 }
//                 return false;
//             }
// 
//             @Override
//             public int hashCode() {
//                 return value.hashCode();
//             }
//         }
//         ConcurrentList<Object> list = new ConcurrentList<>();
//         list.add("ignore");
//         list.add(new Custom("match"));
//         list.add("other");
//         assertEquals(1, list.lastIndexOf("match"), "Custom instance should be found via its overridden equals when searching for a matching String");
//     }

//     @Test
//     @DisplayName("Null‑only list")
//     void testNullOnlyList() {
//         ConcurrentList<Object> list = new ConcurrentList<>();
//         list.add(null);
//         list.add(null);
//         assertEquals(1, list.lastIndexOf(null), "Should return the last null's index (1)");
//     }

//     @Test
//     @DisplayName("Non‑null list searching for null")
//     void testNonNullListSearchingNull() {
//         ConcurrentList<String> list = new ConcurrentList<>();
//         list.add("A");
//         list.add("B");
//         list.add("C");
//         assertEquals(-1, list.lastIndexOf(null), "Should return -1 when null is not present");
//     }

//     @Test
//     @DisplayName("Duplicate element at last position")
//     void testDuplicateElementAtLastPosition() {
//         ConcurrentList<String> list = new ConcurrentList<>();
//         list.add("Z");
//         list.add("Y");
//         list.add("X");
//         list.add("Y");
//         list.add("W");
//         list.add("Z");
//         assertEquals(5, list.lastIndexOf("Z"), "Should return the final index (5) for element Z");
//     }

//     @Test
//     @DisplayName("Null underlying list should throw NullPointerException")
//     void testNullUnderlyingList() {
//         ConcurrentList<Integer> list = new ConcurrentList<>(null);
//         assertThrows(NullPointerException.class, () -> list.lastIndexOf(1), "Calling lastIndexOf on a ConcurrentList with a null backing list must throw NPE");
//     }

    @Test
    @DisplayName("Underlying list throws UnsupportedOperationException")
    void testUnderlyingListUnsupportedOperation() {
        // Configure the mock to throw when lastIndexOf is invoked
        when(mockBackingList.lastIndexOf("test")).thenThrow(new UnsupportedOperationException("not supported"));
        assertThrows(UnsupportedOperationException.class, () -> concurrentList.lastIndexOf("test"), "UnsupportedOperationException should propagate from the backing list");
        verify(mockBackingList, times(1)).lastIndexOf("test");
    }

    @Test
    @DisplayName("Underlying list throws a runtime exception (IllegalStateException)")
    void testUnderlyingListRuntimeException() {
        when(mockBackingList.lastIndexOf("trigger")).thenThrow(new IllegalStateException("illegal state"));
        assertThrows(IllegalStateException.class, () -> concurrentList.lastIndexOf("trigger"), "IllegalStateException should bubble up through ConcurrentList.lastIndexOf");
        verify(mockBackingList, times(1)).lastIndexOf("trigger");
    }
}