package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_add_Test {

    /**
     * Simple POJO with proper equals/hashCode for equality tests
     */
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
            Person p = (Person) o;
            return age == p.age && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }
    }

    /**
     * Object with constant hashCode to test collision handling
     */
    private static final class BadHash {

        private final String value;

        BadHash(String value) {
            this.value = value;
        }

        @Override
        public int hashCode() {
            // constant hash to force collisions
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof BadHash))
                return false;
            BadHash other = (BadHash) o;
            return Objects.equals(value, other.value);
        }

        @Override
        public String toString() {
            return "BadHash{" + value + '}';
        }
    }

    /**
     * 1. Adding a brand‑new element should return true and store the element **
     */
    @Test
    void testAddNewElement() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add("alpha"), "Adding a new element must return true");
        assertTrue(set.contains("alpha"), "Set must contain the newly added element");
        assertEquals(1, set.size(), "Size must be 1 after a single addition");
    }

    /**
     * 2. Adding a duplicate element must return false and must not change the size **
     */
    @Test
    void testAddDuplicateElement() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertTrue(set.add(42), "First insertion should succeed");
        assertFalse(set.add(42), "Second insertion of the same value must return false");
        assertEquals(1, set.size(), "Size must stay 1 after attempting to add a duplicate");
    }

    /**
     * 3. The set must accept a null element (the implementation wraps null internally) **
     */
    @Test
    void testAddNullElement() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add(null), "Adding null for the first time must return true");
        assertTrue(set.contains(null), "Set must report that it contains null");
        assertEquals(1, set.size(), "Size must be 1 after adding null");
        // Adding null again should behave like a duplicate
        assertFalse(set.add(null), "Adding null a second time must return false");
        assertEquals(1, set.size(), "Size must remain 1 after duplicate null addition");
    }

    /**
     * 4. Adding a collection of elements uses the add(T) implementation for each entry **
     */
    @Test
    void testAddAllUsesAdd() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        // addAll internally calls add() for each element – we verify the final state
        assertTrue(set.addAll(Arrays.asList("x", "y", "z")), "addAll should report modification");
        assertTrue(set.containsAll(Arrays.asList("x", "y", "z")), "All elements must be present after addAll");
        assertEquals(3, set.size(), "Size must reflect all added elements");
    }

    /**
     * 5. Simple concurrent scenario – many threads add distinct values **
     */
    @Test
    void testConcurrentAdd() throws InterruptedException {
        final ConcurrentSet<Integer> set = new ConcurrentSet<>();
        final int threadCount = 4;
        final int perThread = 2500;
        final CountDownLatch latch = new CountDownLatch(threadCount);
        for (int t = 0; t < threadCount; t++) {
            final int offset = t * perThread;
            new Thread(() -> {
                for (int i = 0; i < perThread; i++) {
                    set.add(offset + i);
                }
                latch.countDown();
            }).start();
        }
        // wait for all threads to finish
        latch.await();
        // All distinct values must be present; size should equal total inserts
        assertEquals(threadCount * perThread, set.size(), "Set size must equal total number of distinct inserted elements");
        // Spot‑check a few values
        assertTrue(set.contains(0));
        assertTrue(set.contains(threadCount * perThread - 1));
    }

    /**
     * 6. Adding after construction with an initial collection **
     */
    @Test
    void testAddAfterConstructionFromCollection() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>(Collections.singleton(7));
        assertTrue(set.contains(7), "Constructor should have added the initial element");
        assertTrue(set.add(8), "Adding a new element after construction must succeed");
        assertFalse(set.add(7), "Re‑adding the constructor element must return false");
        assertEquals(2, set.size(), "Size must reflect both distinct elements");
    }

    /**
     * 7. Adding after a clear operation **
     */
    @Test
    void testAddAfterClear() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(42);
        assertEquals(1, set.size());
        set.clear();
        assertEquals(0, set.size(), "Set must be empty after clear");
        assertTrue(set.add(42), "Adding after clear should return true");
        assertEquals(1, set.size());
    }

    /**
     * 8. Re‑adding after removal **
     */
    @Test
    void testReAddAfterRemoval() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.remove("alpha"));
        assertFalse(set.contains("alpha"));
        assertTrue(set.add("alpha"), "Element should be addable again after removal");
        assertEquals(1, set.size());
    }

    /**
     * 9. Equality via different instance (Person) **
     */
    @Test
    void testAddEqualityWithDifferentInstance() {
        ConcurrentSet<Person> set = new ConcurrentSet<>();
        Person p1 = new Person("John", 30);
        // equal to p1 but a different instance
        Person p2 = new Person("John", 30);
        assertTrue(set.add(p1), "First insertion of equal Person must return true");
        assertFalse(set.add(p2), "Second insertion of equal Person must return false");
        assertEquals(1, set.size());
    }

    /**
     * 10. Concurrent duplicate addition – one true, one false **
     */
    @Test
    void testConcurrentDuplicateAddition() throws InterruptedException, ExecutionException {
        final ConcurrentSet<String> set = new ConcurrentSet<>();
        final String key = "concurrentKey";
        Callable<Boolean> task = () -> set.add(key);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Future<Boolean> f1 = exec.submit(task);
        Future<Boolean> f2 = exec.submit(task);
        boolean r1 = f1.get();
        boolean r2 = f2.get();
        exec.shutdown();
        // Exactly one thread should see true, the other false
        assertTrue(r1 ^ r2, "One thread must succeed (true) and the other must see duplicate (false)");
        assertEquals(1, set.size());
    }

    /**
     * 11. Adding different types (String then Integer) **
     */
    @Test
    void testAddDifferentTypes() {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        assertTrue(set.add("stringValue"));
        assertTrue(set.add(12345), "Adding an Integer after a String must succeed");
        assertEquals(2, set.size());
        assertTrue(set.contains("stringValue"));
        assertTrue(set.contains(12345));
    }

    /**
     * 12. Adding after retainAll **
     */
    @Test
    void testAddAfterRetainAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("preserved");
        set.add("removed");
        // retain only "preserved"
        set.retainAll(Collections.singleton("preserved"));
        assertTrue(set.contains("preserved"));
        assertFalse(set.contains("removed"));
        assertEquals(1, set.size());
        // now add a new element
        assertTrue(set.add("newElement"));
        assertEquals(2, set.size());
        assertTrue(set.contains("newElement"));
    }

    /**
     * 13. Adding after removeAll **
     */
    @Test
    void testAddAfterRemoveAll() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("a", "b", "c"));
        assertEquals(3, set.size());
        // remove all current elements
        set.removeAll(Arrays.asList("a", "b", "c"));
        assertEquals(0, set.size());
        // add a fresh element
        assertTrue(set.add("fresh"));
        assertEquals(1, set.size());
        assertTrue(set.contains("fresh"));
    }

    /**
     * 14. Handling hash collisions (BadHash) **
     */
    @Test
    void testHashCollisionHandling() {
        ConcurrentSet<BadHash> set = new ConcurrentSet<>();
        BadHash a1 = new BadHash("A");
        // equal to a1
        BadHash a2 = new BadHash("A");
        // different logical value but same hash
        BadHash b = new BadHash("B");
        assertTrue(set.add(a1), "First insertion of BadHash('A') must return true");
        assertTrue(set.add(b), "Insertion of BadHash('B') with same hash must return true");
        assertFalse(set.add(a2), "Second insertion of equal BadHash('A') must return false");
        assertEquals(2, set.size());
    }

    /**
     * 15. Adding a collection object as an element **
     */
    @Test
    void testAddCollectionObject() {
        ConcurrentSet<List<Integer>> set = new ConcurrentSet<>();
        List<Integer> list = Arrays.asList(1, 2, 3);
        assertTrue(set.add(list), "First addition of the list must return true");
        assertFalse(set.add(list), "Adding the same list instance again must return false");
        assertEquals(1, set.size());
    }

    /**
     * 16. Null element causing NullPointerException when underlying set forbids null **
     */
    @Test
    void testAddNullWhenUnderlyingSetDisallowsNull() throws Exception {
        // Create a ConcurrentSet instance
        ConcurrentSet<String> set = new ConcurrentSet<>();
        // Replace the private 'set' field with a keySet backed by a ConcurrentHashMap,
        // which does NOT allow null keys.
        Field setField = ConcurrentSet.class.getDeclaredField("set");
        setField.setAccessible(true);
        Set<Object> disallowNullSet = Collections.newSetFromMap(new ConcurrentHashMap<>());
        setField.set(set, disallowNullSet);
        // Adding null should now throw NPE (ConcurrentHashMap rejects null keys)
        assertThrows(NullPointerException.class, () -> set.add(null), "Adding null to a set backed by ConcurrentHashMap must throw NPE");
    }
}
