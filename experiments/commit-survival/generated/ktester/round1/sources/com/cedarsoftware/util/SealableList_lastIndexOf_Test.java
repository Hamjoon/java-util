package com.cedarsoftware.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class SealableList_lastIndexOf_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * Simple point class where equality is based solely on the {@code x} field.
     */
    private static final class Point {

        private final int x;

        Point(int x) {
            this.x = x;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Point))
                return false;
            return this.x == ((Point) o).x;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(x);
        }

        @Override
        public String toString() {
            return "Point(" + x + ")";
        }
    }

    /**
     * An object whose {@code equals} method always throws a {@link RuntimeException}.
     */
    private static final class BadEquals {

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("equals failure");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        sealedState = false;
        // Use the constructor that accepts a backing collection and a sealed supplier
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        // Populate with a known sequence for the basic tests
        list.add(10);
        list.add(20);
        list.add(30);
    }

    private static Stream<Arguments> lastIndexOfProvider() {
        return Stream.of(// 1. Empty list → -1
        Arguments.of(Collections.emptyList(), 42, -1, "Empty underlying list; searching for any element should return -1."), // 2. Single element "apple" → index 0
        Arguments.of(List.of("apple"), "apple", 0, "List contains a single element \"apple\"; lastIndexOf should return its index 0."), // 3. Banana appears once, last at index 2
        Arguments.of(List.of("apple", "orange", "banana", "grape", "pear"), "banana", 2, "List where \"banana\" appears only once at index 2; verify correct return."), // 4. Banana appears twice, last at index 4
        Arguments.of(List.of("apple", "orange", "banana", "grape", "banana"), "banana", 4, "List [\"apple\", \"orange\", \"banana\", \"grape\", \"banana\"]; last occurrence of \"banana\" is at index 4."), // 5. Null elements, last null at index 3
        Arguments.of(List.of(null, "x", null, null, "y"), null, 3, "List [null, \"x\", null, null, \"y\"]; searching for null should return index 3."), // 6. No nulls present → -1
        Arguments.of(List.of("a", "b", "c"), null, -1, "List [\"a\", \"b\", \"c\"] without any null entries; searching for null should return -1."), // 7. Integer list, missing element → -1
        Arguments.of(List.of(1, 2, 3, 4), 100, -1, "List contains integers [1,2,3,4]; searching for an integer not present (100) should return -1."), // 8. Single element, different search → -1
        Arguments.of(List.of("apple"), "pear", -1, "List contains a single element \"apple\"; searching for a different element \"pear\" should return -1."), // 9. Single occurrence of \"c\" at index 2
        Arguments.of(List.of("a", "b", "c", "d"), "c", 2, "List [\"a\", \"b\", \"c\", \"d\"] has the element \"c\" only once at index 2; lastIndexOf should return 2."), // 10. Custom Point objects, equality based on x field
        Arguments.of(List.of(new Point(1), new Point(2), new Point(1)), new Point(1), 2, "List contains Point(1), Point(2), Point(1); searching with new Point(1) should match both first and third entries and return the last index 2."), // 11. Duplicate strings, last at index 2
        Arguments.of(List.of("dup", "mid", "dup"), "dup", 2, "List [\"dup\", \"mid\", \"dup\"] has the element \"dup\" at indices 0 and 2; lastIndexOf should return the highest index 2."));
    }

    @Test
    void testLastIndexOfExistingElement() {
        // 20 is at index 1
        assertEquals(1, list.lastIndexOf(20));
        // 10 is at index 0
        assertEquals(0, list.lastIndexOf(10));
        // 30 is at index 2
        assertEquals(2, list.lastIndexOf(30));
    }

    @Test
    void testLastIndexOfDuplicateElements() {
        // Add duplicates to verify that the *last* occurrence is reported
        // now list = [10,20,30,20]
        list.add(20);
        // now list = [10,20,30,20,10]
        list.add(10);
        // last occurrence of 20 should be index 3
        assertEquals(3, list.lastIndexOf(20));
        // last occurrence of 10 should be index 4
        assertEquals(4, list.lastIndexOf(10));
    }

    @Test
    void testLastIndexOfMissingElement() {
        // Element not present should yield -1
        assertEquals(-1, list.lastIndexOf(99));
    }

    @Test
    void testLastIndexOfOnEmptyList() {
        SealableList<String> empty = new SealableList<>(sealedSupplier);
        assertEquals(-1, empty.lastIndexOf("anything"));
    }

    @Test
    void testLastIndexOfWithNullElement() {
        // Add a null element and verify handling
        list.add(null);
        list.add(40);
        // list now ends with a null at index 5
        list.add(null);
        assertEquals(5, list.lastIndexOf(null));
        // Also verify that a non‑null element still works
        assertEquals(2, list.lastIndexOf(30));
    }

    @Test
    void testLastIndexOfWhenSealed() {
        // Sealing should not affect read‑only operations like lastIndexOf
        sealedState = true;
        assertEquals(1, list.lastIndexOf(20));
        assertEquals(-1, list.lastIndexOf(99));
    }

    @Test
    void testLastIndexOfAfterModificationsWhenSealedAndUnsealed() {
        // Verify that the method reflects the current state of the underlying list
        // duplicate
        list.add(20);
        assertEquals(3, list.lastIndexOf(20));
        // now sealed
        sealedState = true;
        // Still should see the duplicate
        assertEquals(3, list.lastIndexOf(20));
        // unseal and modify again
        sealedState = false;
        list.add(20);
        assertEquals(4, list.lastIndexOf(20));
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("lastIndexOfProvider")
    void testLastIndexOfParameterized(List<Object> initialData, Object search, int expected, String description) {
        // Build a fresh SealableList for each case
        SealableList<Object> sut = new SealableList<>(new ArrayList<>(), sealedSupplier);
        for (Object e : initialData) {
            sut.add(e);
        }
        assertEquals(expected, sut.lastIndexOf(search), description);
    }

    @Test
    void testLastIndexOf_NullUnderlyingList_throwsNPE() throws Exception {
        // Create a normal instance first
        SealableList<Object> sut = new SealableList<>(new ArrayList<>(), sealedSupplier);
        // Use reflection to set the private 'list' field to null
        Field listField = SealableList.class.getDeclaredField("list");
        listField.setAccessible(true);
        listField.set(sut, null);
        // Expect a NullPointerException when delegating to the null list
        assertThrows(NullPointerException.class, () -> sut.lastIndexOf(42));
    }

    @Test
    void testLastIndexOf_UnderlyingListThrowsUnsupportedOperationException() throws Exception {
        // Custom List that throws UnsupportedOperationException from lastIndexOf
        List<Object> throwingList = new ArrayList<Object>() {

            @Override
            public int lastIndexOf(Object o) {
                throw new UnsupportedOperationException("deliberate");
            }
        };
        // Populate with a dummy element so that other list methods work
        throwingList.add("dummy");
        SealableList<Object> sut = new SealableList<>(new ArrayList<>(), sealedSupplier);
        // Replace the delegate list via reflection
        Field listField = SealableList.class.getDeclaredField("list");
        listField.setAccessible(true);
        listField.set(sut, throwingList);
        // The exception should propagate unchanged
        assertThrows(UnsupportedOperationException.class, () -> sut.lastIndexOf("any"));
    }

    @Test
    void testLastIndexOf_ElementWithBadEquals_throwsRuntimeException() throws Exception {
        // List containing an element whose equals throws a RuntimeException
        List<Object> backing = new ArrayList<>();
        backing.add(new BadEquals());
        SealableList<Object> sut = new SealableList<>(backing, sealedSupplier);
        // The search object can be anything; the BadEquals.equals will be invoked during traversal
        assertThrows(RuntimeException.class, () -> sut.lastIndexOf("search"));
    }
}
