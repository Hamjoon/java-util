package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_contains_Test {

    /**
     * The list under test – created with the no‑arg constructor.
     */
    private ConcurrentList<Integer> list;

    /**
     * A list created by wrapping an existing mutable list.
     */
    private ConcurrentList<Integer> wrappedList;

    /**
     * Simple POJO with proper equals/hashCode for custom‑equals test.
     */
    static final class Person {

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
    }

    /**
     * Class whose equals method deliberately throws a RuntimeException.
     */
    static final class FaultyEquals {

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("Faulty equals invoked");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for every test to guarantee isolation.
        list = new ConcurrentList<>();
        wrappedList = new ConcurrentList<>(new ArrayList<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the GC and make sure no stray references survive between tests.
        list = null;
        wrappedList = null;
    }

    /**
     * Helper data provider for basic functionality (apple/banana).
     */
    static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of("apple", true, "The underlying list contains the element \"apple\"; contains should return true."), Arguments.of("banana", false, "The underlying list does not contain the element \"banana\"; contains should return false."));
    }

    /**
     * Helper data provider for null‑handling cases.
     */
    static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(Arguments.of(true, "List contains null; contains(null) should return true."), Arguments.of(false, "List does NOT contain null; contains(null) should return false."));
    }

    @Test
    void containsOnEmptyListReturnsFalse() {
        assertTrue(list.isEmpty(), "Pre‑condition: list must be empty");
        assertFalse(list.contains(1), "Empty list should not contain any element");
    }

    @Test
    void containsFindsExistingElement() {
        list.add(10);
        list.add(20);
        list.add(30);
        assertTrue(list.contains(20), "List should contain the element that was added");
        assertTrue(list.contains(10), "List should contain the first element");
        assertTrue(list.contains(30), "List should contain the last element");
    }

    @Test
    void containsReturnsFalseForMissingElement() {
        list.add(1);
        list.add(2);
        list.add(3);
        assertFalse(list.contains(4), "List should return false for an element that was never added");
    }

    @Test
    void containsHandlesNullWhenListHasNull() {
        list.add(null);
        list.add(5);
        assertTrue(list.contains(null), "List should report true when it contains a null element");
        assertTrue(list.contains(5), "Non‑null elements must still be found");
    }

    @Test
    void containsHandlesNullWhenListDoesNotHaveNull() {
        list.add(1);
        list.add(2);
        assertFalse(list.contains(null), "List without a null element should return false for null");
    }

    @Test
    void containsWorksWhenListWrapsAnExistingList() {
        // Populate the underlying list directly to simulate external modifications.
        List<Integer> backing = new ArrayList<>();
        backing.add(100);
        backing.add(200);
        wrappedList = new ConcurrentList<>(backing);
        // The wrapped list should reflect the current state of the backing list.
        assertTrue(wrappedList.contains(100));
        assertTrue(wrappedList.contains(200));
        assertFalse(wrappedList.contains(300));
        // Modify the backing list after the wrapper has been created.
        backing.add(300);
        assertTrue(wrappedList.contains(300), "Wrapper must see changes made to the backing list");
    }

    @Test
    void containsIsThreadSafeUnderConcurrentAdds() throws InterruptedException {
        final int threadCount = 5;
        final int addsPerThread = 200;
        Thread[] threads = new Thread[threadCount];
        for (int t = 0; t < threadCount; t++) {
            final int base = t * addsPerThread;
            threads[t] = new Thread(() -> {
                for (int i = 0; i < addsPerThread; i++) {
                    list.add(base + i);
                }
            });
            threads[t].start();
        }
        for (Thread t : threads) {
            t.join();
        }
        // Verify a few random values that should have been added.
        assertTrue(list.contains(0));
        assertTrue(list.contains(threadCount * addsPerThread - 1));
        assertTrue(list.contains(123));
        assertTrue(list.contains(456));
        // Verify a value that was never added.
        assertFalse(list.contains(-1));
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicFunctionalityProvider")
    void containsBasicFunctionality(String element, boolean expected, String description) {
        // Populate list with a single known element.
        ConcurrentList<String> stringList = new ConcurrentList<>();
        // only "apple" is present
        stringList.add("apple");
        boolean result = stringList.contains(element);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("nullHandlingProvider")
    void containsNullHandling(boolean listHasNull, String description) {
        ConcurrentList<String> stringList = new ConcurrentList<>();
        if (listHasNull) {
            stringList.add(null);
            stringList.add("value");
        } else {
            stringList.add("a");
            stringList.add("b");
        }
        assertEquals(listHasNull, stringList.contains(null), description);
    }

    @Test
    void containsOnEmptyListAlwaysFalse() {
        // The list is freshly created (empty) by @BeforeEach.
        assertFalse(list.contains("anyValue"), "When the ConcurrentList is empty, contains should always return false.");
    }

    @Test
    void containsDuplicateElementsReturnsTrue() {
        ConcurrentList<String> dupList = new ConcurrentList<>();
        dupList.add("dup");
        dupList.add("dup");
        dupList.add("other");
        assertTrue(dupList.contains("dup"), "The list contains the element \"dup\" multiple times; contains should return true on the first match.");
    }

    @Test
    void containsDifferentTypeReturnsFalse() {
        ConcurrentList<String> stringList = new ConcurrentList<>();
        stringList.add("one");
        stringList.add("two");
        // Searching for an Integer in a List<String>
        assertFalse(stringList.contains(123), "The list holds String objects only; searching for an Integer should return false.");
    }

    @Test
    void containsCustomEqualsObjectFound() {
        ConcurrentList<Person> personList = new ConcurrentList<>();
        personList.add(new Person("John", 30));
        personList.add(new Person("Jane", 25));
        // A different instance but logically equal to the first element.
        Person query = new Person("John", 30);
        assertTrue(personList.contains(query), "A Person object with the same logical state as an element in the list should be found.");
    }

    @Test
    void containsWhenEqualsThrowsExceptionPropagates() {
        ConcurrentList<FaultyEquals> faultyList = new ConcurrentList<>();
        faultyList.add(new FaultyEquals());
        FaultyEquals query = new FaultyEquals();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> faultyList.contains(query), "If the object's equals method throws a RuntimeException, contains should propagate that exception.");
        assertEquals("Faulty equals invoked", thrown.getMessage());
    }

    @Test
    void containsWhenInternalListIsNullThrowsNPE() {
        // Construct a ConcurrentList with a null backing list.
        ConcurrentList<String> nullBacking = new ConcurrentList<>(null);
        // Any call that delegates to the internal list should now NPE.
        assertThrows(NullPointerException.class, () -> nullBacking.contains("any"), "The ConcurrentList was constructed with a null internal list; calling contains should throw NullPointerException.");
    }
}