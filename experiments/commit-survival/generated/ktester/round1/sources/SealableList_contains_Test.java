package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SealableList_contains_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * Simple POJO with overridden equals that only checks the {@code id} field.
     */
    static class Person {

        final int id;

        Person(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            return ((Person) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "Person{id=" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the sealed flag starts as false for each test
        sealedState = false;
        // Initialise the SealableList with a mutable backing list
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        // Populate with a few known values (used by the original tests)
        list.add(1);
        list.add(2);
        list.add(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy
        list = null;
    }

    /**
     * Helper that injects a mock or custom backing list into the SealableList instance.
     */
    private <T> void setBackingList(SealableList<T> sealable, List<T> backing) throws Exception {
        Field f = SealableList.class.getDeclaredField("list");
        f.setAccessible(true);
        f.set(sealable, backing);
    }

    @Test
    void contains_ElementPresent_ReturnsTrue() {
        assertTrue(list.contains(2), "List should contain the element 2");
        assertTrue(list.contains(1), "List should contain the element 1");
        assertTrue(list.contains(3), "List should contain the element 3");
    }

    @Test
    void contains_ElementAbsent_ReturnsFalse() {
        assertFalse(list.contains(99), "List should not contain an element that was never added");
        assertFalse(list.contains(null), "List should not contain null when none was added");
    }

    @Test
    void contains_NullElementWhenPresent_ReturnsTrue() {
        // Add a null element explicitly
        list.add(null);
        assertTrue(list.contains(null), "List should report containing null after it is added");
    }

    @Test
    void contains_WhenSealed_StillWorks() {
        // Seal the list – write operations should now fail, but reads remain allowed
        sealedState = true;
        assertTrue(list.contains(1), "Contains should still work when the list is sealed");
        assertFalse(list.contains(100), "Contains should correctly report false for missing elements when sealed");
    }

    @Test
    void contains_DifferentObjectType_ReturnsFalse() {
        // The list holds Integer objects; passing a String should return false
        assertFalse(list.contains("2"), "Contains should return false when the argument type differs from list element type");
    }

    @Test
    void contains_OnEmptyList_ReturnsFalse() throws Exception {
        // Arrange: an empty backing list
        SealableList<String> empty = new SealableList<>(new ArrayList<>(), sealedSupplier);
        // Act & Assert
        assertFalse(empty.contains("any"), "Empty list must return false for any non‑null argument");
    }

    @Test
    void contains_WithPresentElementInSingleItemList_ReturnsTrue() throws Exception {
        // Arrange: list containing only "alpha"
        List<String> backing = new ArrayList<>();
        backing.add("alpha");
        SealableList<String> single = new SealableList<>(backing, sealedSupplier);
        // Act & Assert
        assertTrue(single.contains("alpha"), "Single‑item list should return true for the present element");
    }

    @Test
    void contains_WithAbsentElement_ReturnsFalse() throws Exception {
        // Arrange: list ["alpha", "gamma"]
        List<String> backing = new ArrayList<>(Arrays.asList("alpha", "gamma"));
        SealableList<String> list = new SealableList<>(backing, sealedSupplier);
        // Act & Assert
        assertFalse(list.contains("beta"), "Contains should return false when the element is not present");
    }

    @Test
    void contains_NullArgumentWhenListContainsNull_ReturnsTrue() throws Exception {
        // Arrange: list [null, "x"]
        List<String> backing = new ArrayList<>(Arrays.asList(null, "x"));
        SealableList<String> list = new SealableList<>(backing, sealedSupplier);
        // Act & Assert
        assertTrue(list.contains(null), "contains(null) must be true when a null element exists");
    }

    @Test
    void contains_NullArgumentWhenListDoesNotContainNull_ReturnsFalse() throws Exception {
        // Arrange: list ["a", "b"]
        List<String> backing = new ArrayList<>(Arrays.asList("a", "b"));
        SealableList<String> list = new SealableList<>(backing, sealedSupplier);
        // Act & Assert
        assertFalse(list.contains(null), "contains(null) must be false when no null element is stored");
    }

    @Test
    void contains_DifferentRuntimeTypeSameLogicalValue_ReturnsFalse() throws Exception {
        // Arrange: list with Integer 42
        List<Integer> backing = new ArrayList<>(Collections.singletonList(42));
        SealableList<Integer> list = new SealableList<>(backing, sealedSupplier);
        // Act & Assert
        assertFalse(list.contains(42L), "Integer list should not consider a Long with same numeric value equal");
    }

    @Test
    void contains_WithDuplicateElements_ReturnsTrue() throws Exception {
        // Arrange: list ["dup", "dup", "other"]
        List<String> backing = new ArrayList<>(Arrays.asList("dup", "dup", "other"));
        SealableList<String> list = new SealableList<>(backing, sealedSupplier);
        // Act & Assert
        assertTrue(list.contains("dup"), "contains should be true even when element appears multiple times");
    }

    @Test
    void contains_CustomObjectUsingOverriddenEquals_ReturnsTrue() throws Exception {
        // Arrange: list containing a Person with id=1
        Person stored = new Person(1);
        List<Person> backing = new ArrayList<>(Collections.singletonList(stored));
        SealableList<Person> list = new SealableList<>(backing, sealedSupplier);
        // Act: a *different* instance but same id
        Person query = new Person(1);
        // Assert
        assertTrue(list.contains(query), "contains should use Person.equals and therefore return true for equal ids");
    }

    @Test
    void contains_ThrowsNullPointerExceptionWhenUnderlyingListDisallowsNull() throws Exception {
        // Arrange: mock list that throws NPE on contains(null)
        @SuppressWarnings("unchecked")
        List<String> mock = mock(List.class);
        when(mock.contains(null)).thenThrow(new NullPointerException("null not allowed"));
        // Inject mock into a SealableList
        SealableList<String> sealable = new SealableList<>(new ArrayList<>(), sealedSupplier);
        setBackingList(sealable, mock);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> sealable.contains(null), "SealableList should propagate NullPointerException from the underlying list");
    }

    @Test
    void contains_ThrowsClassCastExceptionForIncompatibleElementType() throws Exception {
        // Arrange: mock list that throws ClassCastException when a String is queried
        @SuppressWarnings("unchecked")
        List<Integer> mock = mock(List.class);
        when(mock.contains(any())).thenThrow(new ClassCastException("Incompatible type"));
        SealableList<Integer> sealable = new SealableList<>(new ArrayList<>(), sealedSupplier);
        setBackingList(sealable, mock);
        // Act & Assert
        assertThrows(ClassCastException.class, () -> sealable.contains("string"), "SealableList should propagate ClassCastException from the underlying list");
    }

    @Test
    void contains_ThrowsConcurrentModificationExceptionOnConcurrentModification() throws Exception {
        // Arrange: a real list that will be modified from another thread while contains runs
        List<Integer> backing = Collections.synchronizedList(new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5)));
        SealableList<Integer> sealable = new SealableList<>(backing, sealedSupplier);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch modifyLatch = new CountDownLatch(1);
        AtomicBoolean exceptionThrown = new AtomicBoolean(false);
        Thread modifier = new Thread(() -> {
            try {
                // wait until the main thread starts contains()
                startLatch.await();
                // modify the list while iteration is in progress
                backing.add(99);
                // signal modification done
                modifyLatch.countDown();
            } catch (InterruptedException ignored) {
            }
        });
        modifier.start();
        // Act
        try {
            // Trigger contains; the iterator inside ArrayList will notice the concurrent change
            // let the modifier thread run
            startLatch.countDown();
            // Loop until the modifier has performed the change to increase chance of CME
            while (modifyLatch.getCount() != 0) {
                sealable.contains(3);
            }
        } catch (ConcurrentModificationException e) {
            exceptionThrown.set(true);
        } finally {
            modifier.interrupt();
        }
        // Assert
        assertTrue(exceptionThrown.get(), "contains should throw ConcurrentModificationException when the backing list is modified concurrently");
    }

    @Test
    void contains_ThrowsUnsupportedOperationExceptionIfUnderlyingListDoesNotSupportContains() throws Exception {
        // Arrange: mock list whose contains method always throws UOE
        @SuppressWarnings("unchecked")
        List<String> mock = mock(List.class);
        when(mock.contains(any())).thenThrow(new UnsupportedOperationException("contains not supported"));
        SealableList<String> sealable = new SealableList<>(new ArrayList<>(), sealedSupplier);
        setBackingList(sealable, mock);
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> sealable.contains("any"), "SealableList should propagate UnsupportedOperationException from the underlying list");
    }
}
