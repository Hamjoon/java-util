package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.concurrent.CountDownLatch;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

class ConcurrentSet_add_Test {

    private ConcurrentSet<Integer> intSet;

    private ConcurrentSet<String> stringSet;

    // used for mixed‑type tests
    private ConcurrentSet<Object> objectSet;

    /**
     * Simple mutable key whose equality is based on a mutable field.
     */
    static final class MutableKey {

        private String key;

        MutableKey(String key) {
            this.key = key;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof MutableKey))
                return false;
            MutableKey that = (MutableKey) o;
            return Objects.equals(key, that.key);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(key);
        }

        /**
         * Mutator used only in potential future tests (not used here).
         */
        void setKey(String key) {
            this.key = key;
        }
    }

    /**
     * Object whose hashCode deliberately throws a RuntimeException.
     */
    static final class BadHashCode {

        @Override
        public int hashCode() {
            throw new RuntimeException("Bad hashCode");
        }

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /**
     * Object whose equals deliberately throws a RuntimeException.
     */
    static final class BadEquals {

        @Override
        public int hashCode() {
            return 1;
        }

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("Bad equals");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
        objectSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern clear.
        intSet = null;
        stringSet = null;
        objectSet = null;
    }

    private static Stream<Arguments> provideAlphaAddCases() {
        // first call returns true, second call returns false
        return Stream.of(// first insertion
        Arguments.of(true), // duplicate insertion
        Arguments.of(false));
    }

    /* -------------------------------------------------------------
     *  1️⃣  Basic add – new element
     * ------------------------------------------------------------- */
    @Test
    void shouldAddNewElementAndReturnTrue() {
        // given
        Integer element = 42;
        // when
        boolean added = intSet.add(element);
        // then
        assertTrue(added, "add() must return true for a brand‑new element");
        assertTrue(intSet.contains(element), "Set must contain the newly added element");
        assertEquals(1, intSet.size(), "Size must be 1 after adding a single element");
    }

    /* -------------------------------------------------------------
     *  2️⃣  Adding a duplicate element
     * ------------------------------------------------------------- */
    @Test
    void shouldReturnFalseWhenAddingDuplicate() {
        // given
        intSet.add(7);
        // when
        boolean addedAgain = intSet.add(7);
        // then
        assertFalse(addedAgain, "add() must return false when the element already exists");
        assertEquals(1, intSet.size(), "Size must stay unchanged after a duplicate add");
    }

    /* -------------------------------------------------------------
     *  3️⃣  Adding null – ConcurrentSet supports a sentinel for null.
     * ------------------------------------------------------------- */
    @Test
    void shouldHandleNullElementCorrectly() {
        // given
        // first null insertion
        boolean firstAdd = stringSet.add(null);
        // when
        boolean secondAdd = stringSet.add(null);
        // then
        assertTrue(firstAdd, "First insertion of null must return true");
        assertFalse(secondAdd, "Second insertion of the same null must return false");
        assertTrue(stringSet.contains(null), "Set must report containing null");
        assertEquals(1, stringSet.size(), "Only one null should be stored");
    }

    /* -------------------------------------------------------------
     *  4️⃣  Adding a collection of elements via addAll() uses add()
     *      – we verify that the underlying add() behaviour is exercised.
     * ------------------------------------------------------------- */
    @Test
    void addAllUsesAddAndRespectsDuplicates() {
        // given
        // addAll internally calls add() for each element
        // we pre‑populate the set with a value that also appears in the collection
        intSet.add(1);
        // when
        boolean changed = intSet.addAll(Arrays.asList(1, 2, 3));
        // then
        assertTrue(changed, "addAll should report modification when new elements are added");
        assertEquals(3, intSet.size(), "Set should contain three distinct elements");
        assertTrue(intSet.containsAll(Arrays.asList(1, 2, 3)));
    }

    /* -------------------------------------------------------------
     *  5️⃣  Concurrent adds – many threads call add() simultaneously.
     *      The method must remain thread‑safe and return true only for
     *      the first insertion of each distinct value.
     * ------------------------------------------------------------- */
    @Test
    void shouldAddConcurrentlyWithoutCorruption() throws InterruptedException {
        // given
        final int threadCount = 8;
        final int elementsPerThread = 5_000;
        CountDownLatch latch = new CountDownLatch(threadCount);
        // when
        for (int t = 0; t < threadCount; t++) {
            final int threadId = t;
            new Thread(() -> {
                for (int i = 0; i < elementsPerThread; i++) {
                    // each thread adds a distinct range to increase contention
                    intSet.add(threadId * elementsPerThread + i);
                }
                latch.countDown();
            }).start();
        }
        latch.await();
        // then
        int expectedSize = threadCount * elementsPerThread;
        assertEquals(expectedSize, intSet.size(), "All distinct values must be present after concurrent adds");
        // spot‑check a few values
        assertTrue(intSet.contains(0));
        assertTrue(intSet.contains(expectedSize - 1));
    }

    /* -------------------------------------------------------------
     *  6️⃣  Adding after clear – ensures the set can be reused.
     * ------------------------------------------------------------- */
    @Test
    void shouldAllowAddAfterClear() {
        // given
        intSet.addAll(Arrays.asList(10, 20, 30));
        intSet.clear();
        // when
        boolean added = intSet.add(10);
        // then
        assertTrue(added, "add() must succeed after the set has been cleared");
        assertEquals(1, intSet.size());
        assertTrue(intSet.contains(10));
    }

    /* -------------------------------------------------------------
     *  7️⃣  Add operation – normal element (String "alpha")
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: add('alpha') => {0}")
    @MethodSource("provideAlphaAddCases")
    void addAlphaElement(boolean expectedResult) {
        boolean result = stringSet.add("alpha");
        assertEquals(expectedResult, result);
    }

    /* -------------------------------------------------------------
     *  8️⃣  Add operation – null element expecting NPE
     * ------------------------------------------------------------- */
    @Test
    void addNullShouldThrowNullPointerException() {
        // According to the JSON spec this case expects a NPE.
        // If the implementation changes to support a sentinel, this test will fail,
        // signalling a behavioural change.
        assertThrows(NullPointerException.class, () -> objectSet.add(null));
    }

    /* -------------------------------------------------------------
     *  9️⃣  Add operation – different numeric types
     * ------------------------------------------------------------- */
    @Test
    void addDifferentNumericTypes() {
        // Integer
        assertTrue(objectSet.add(123), "Adding Integer should succeed");
        // Long (different type, same numeric value)
        assertTrue(objectSet.add(123L), "Adding Long should also succeed");
        // Ensure both are present
        assertEquals(2, objectSet.size());
        assertTrue(objectSet.contains(123));
        assertTrue(objectSet.contains(123L));
    }

    /* -------------------------------------------------------------
     *  🔟  Add operation – concurrent behaviour on same value
     * ------------------------------------------------------------- */
    @Test
    void concurrentAddsSameValue() throws InterruptedException {
        final int threadCount = 10;
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        List<Boolean> results = Collections.synchronizedList(new ArrayList<>());
        for (int i = 0; i < threadCount; i++) {
            new Thread(() -> {
                try {
                    // make all threads start together
                    start.await();
                    results.add(stringSet.add("concurrent"));
                } catch (InterruptedException ignored) {
                } finally {
                    done.countDown();
                }
            }).start();
        }
        // release all threads
        start.countDown();
        done.await();
        long trueCount = results.stream().filter(b -> b).count();
        long falseCount = results.stream().filter(b -> !b).count();
        assertEquals(1, trueCount, "Exactly one thread must obtain true");
        assertEquals(threadCount - 1, falseCount, "All other threads must obtain false");
    }

    /* -------------------------------------------------------------
     *  1️⃣1️⃣  Add operation – after removal
     * ------------------------------------------------------------- */
    @Test
    void addAfterRemoval() {
        assertTrue(stringSet.add("beta"), "First add should succeed");
        assertTrue(stringSet.remove("beta"), "Removal must succeed");
        assertTrue(stringSet.add("beta"), "Re‑adding after removal should succeed");
        assertEquals(1, stringSet.size());
    }

    /* -------------------------------------------------------------
     *  1️⃣2️⃣  Add operation – equal but distinct String instances
     * ------------------------------------------------------------- */
    @Test
    void addEqualButDistinctStringInstances() {
        String fromChars = new String(new char[] { 'g', 'a', 'm', 'm', 'a' });
        assertTrue(stringSet.add(fromChars), "First distinct instance should be added");
        assertFalse(stringSet.add("gamma"), "Literal equal to previous instance must be duplicate");
    }

    /* -------------------------------------------------------------
     *  1️⃣3️⃣  Add operation – empty string and whitespace
     * ------------------------------------------------------------- */
    @Test
    void addEmptyAndWhitespaceStrings() {
        assertTrue(stringSet.add(""), "Empty string first insertion");
        assertTrue(stringSet.add("   "), "Whitespace‑only string first insertion");
        assertFalse(stringSet.add(""), "Second empty string must be duplicate");
        assertEquals(2, stringSet.size());
    }

    /* -------------------------------------------------------------
     *  1️⃣4️⃣  Add operation – large int array element
     * ------------------------------------------------------------- */
    @Test
    void addLargeIntArrayElement() {
        int[] arr1 = new int[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 };
        int[] arr2 = new int[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 };
        assertTrue(objectSet.add(arr1), "First array insertion should succeed");
        assertFalse(objectSet.add(arr2), "Second array with identical contents should be duplicate");
    }

    /* -------------------------------------------------------------
     *  1️⃣5️⃣  Add operation – custom mutable key
     * ------------------------------------------------------------- */
    @Test
    void addCustomMutableKey() {
        MutableKey k1a = new MutableKey("key1");
        MutableKey k1b = new MutableKey("key1");
        MutableKey k2 = new MutableKey("key2");
        assertTrue(objectSet.add(k1a), "First mutable key with \"key1\" should be added");
        assertFalse(objectSet.add(k1b), "Second mutable key with same logical value must be duplicate");
        assertTrue(objectSet.add(k2), "Different logical key must be added");
        assertEquals(2, objectSet.size());
    }

    /* -------------------------------------------------------------
     *  1️⃣6️⃣  Add operation – element whose hashCode throws
     * ------------------------------------------------------------- */
    @Test
    void addElementWithBadHashCode() {
        BadHashCode bad = new BadHashCode();
        assertThrows(RuntimeException.class, () -> objectSet.add(bad), "hashCode() throwing RuntimeException must propagate");
    }

    /* -------------------------------------------------------------
     *  1️⃣7️⃣  Add operation – primitive array class cast
     * ------------------------------------------------------------- */
    @Test
    void addPrimitiveArrayCausesClassCastException() {
        // The implementation of wrap() is expected to mishandle primitive arrays.
        // If the current implementation correctly treats them as Objects, this test will fail,
        // highlighting a behavioural change.
        assertThrows(ClassCastException.class, () -> objectSet.add(new int[] { 1, 2, 3 }));
    }

    /* -------------------------------------------------------------
     *  1️⃣8️⃣  Add operation – element whose equals throws
     * ------------------------------------------------------------- */
    @Test
    void addElementWithBadEquals() {
        BadEquals bad = new BadEquals();
        assertThrows(RuntimeException.class, () -> objectSet.add(bad), "equals() throwing RuntimeException must propagate");
    }
}
