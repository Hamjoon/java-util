package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.CountDownLatch;

@ExtendWith(MockitoExtension.class)
class SealableList_hashCode_Test {

    /* --------------------------------------------------------------------- *
     *  Test fixture fields
     * --------------------------------------------------------------------- */
    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * Helper class whose {@code hashCode()} always returns 42.
     */
    private static final class ConstantHash {

        @Override
        public int hashCode() {
            return 42;
        }
    }

    /**
     * Helper element that throws IllegalStateException from hashCode().
     */
    private static final class BadHash {

        @Override
        public int hashCode() {
            throw new IllegalStateException("Bad hash");
        }
    }

    /**
     * List implementation whose hashCode() always throws UnsupportedOperationException.
     */
    private static class ThrowingHashList<E> extends ArrayList<E> {

        @Override
        public int hashCode() {
            throw new UnsupportedOperationException("hashCode not supported");
        }
    }

    /**
     * List whose {@code hashCode()} iterates using an {@link Iterator}
     * and therefore reacts to concurrent modifications with a {@link ConcurrentModificationException}.
     */
    private static class ConcurrentModList<E> extends ArrayList<E> {

        private final CountDownLatch iterationStarted = new CountDownLatch(1);

        private final CountDownLatch modificationDone = new CountDownLatch(1);

        @Override
        public int hashCode() {
            int result = 1;
            // iterator captures modCount
            Iterator<E> it = iterator();
            // signal that iteration is about to begin
            iterationStarted.countDown();
            while (it.hasNext()) {
                E e = it.next();
                result = 31 * result + (e == null ? 0 : e.hashCode());
            }
            // Ensure the test thread knows we finished (not strictly required)
            modificationDone.countDown();
            return result;
        }

        /**
         * Helper to expose the latch for the test thread.
         */
        CountDownLatch getIterationStartedLatch() {
            return iterationStarted;
        }

        CountDownLatch getModificationDoneLatch() {
            return modificationDone;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the sealed flag starts as *unsealed* for each test.
        sealedState = false;
        // Initialise a SealableList with a mutable backing collection.
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        // Populate with a deterministic data set used by the hashCode tests.
        list.add(10);
        list.add(20);
        list.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the GC and guarantees a clean slate.
        list = null;
    }

    /* --------------------------------------------------------------------- *
     *  Tests for hashCode()
     * --------------------------------------------------------------------- */
    @Test
    void testHashCodeMatchesWhenContentsEqual() {
        // GIVEN a second SealableList with the same elements and the same supplier
        SealableList<Integer> other = new SealableList<>(sealedSupplier);
        other.add(10);
        other.add(20);
        other.add(30);
        // THEN the hash codes must be equal
        assertEquals(list.hashCode(), other.hashCode(), "Hash codes should be equal for lists with identical contents");
    }

    @Test
    void testHashCodeDiffersWhenContentsDiffer() {
        // GIVEN a second SealableList that starts equal but then diverges
        SealableList<Integer> other = new SealableList<>(sealedSupplier);
        other.add(10);
        other.add(20);
        other.add(30);
        assertEquals(list.hashCode(), other.hashCode(), "Initial hash codes should match");
        // WHEN an extra element is added to the second list
        other.add(40);
        // THEN the hash codes must no longer be equal
        assertNotEquals(list.hashCode(), other.hashCode(), "Hash codes should differ after the lists diverge");
    }

    @Test
    void testHashCodeUnaffectedBySealState() {
        // GIVEN the same logical contents, but the seal state is toggled
        SealableList<Integer> other = new SealableList<>(sealedSupplier);
        other.add(10);
        other.add(20);
        other.add(30);
        // Seal both lists (the supplier is shared, so toggling once affects both)
        sealedState = true;
        // THEN hash codes should still be equal – seal state does not influence hashCode()
        assertEquals(list.hashCode(), other.hashCode(), "Hash code must be based solely on underlying list contents");
    }

    @Test
    @DisplayName("hashCode - empty list returns 1")
    void testHashCodeEmptyList() {
        SealableList<Object> empty = new SealableList<>(sealedSupplier);
        assertEquals(1, empty.hashCode(), "Empty list should have hash code 1 (same as java.util.List)");
    }

    @Test
    @DisplayName("hashCode - two non‑null strings")
    void testHashCodeTwoStrings() {
        SealableList<String> sl = new SealableList<>(sealedSupplier);
        sl.add("a");
        sl.add("b");
        assertEquals(4066, sl.hashCode(), "Hash code must match List contract for [\"a\",\"b\"]");
    }

    @Test
    @DisplayName("hashCode - null element followed by a string")
    void testHashCodeNullAndString() {
        SealableList<String> sl = new SealableList<>(sealedSupplier);
        sl.add(null);
        sl.add("x");
        assertEquals(1081, sl.hashCode(), "Null contributes 0; verify hash for [null,\"x\"]");
    }

    @Test
    @DisplayName("hashCode - after adding elements to an empty list")
    void testHashCodeAfterAddingElements() {
        SealableList<String> sl = new SealableList<>(sealedSupplier);
        sl.add("a");
        sl.add("b");
        assertEquals(4066, sl.hashCode(), "After adding \"a\",\"b\" the hash must be 4066");
    }

    @Test
    @DisplayName("hashCode - backing list is null should throw NPE")
    void testHashCodeBackingListNullThrowsNPE() throws Exception {
        SealableList<Integer> sl = new SealableList<>(sealedSupplier);
        // Use reflection to corrupt the internal list reference.
        Field f = SealableList.class.getDeclaredField("list");
        f.setAccessible(true);
        f.set(sl, null);
        assertThrows(NullPointerException.class, sl::hashCode, "Calling hashCode when internal list is null must throw NPE");
    }

    @Test
    @DisplayName("hashCode - single element string")
    void testHashCodeSingleElementString() {
        SealableList<String> sl = new SealableList<>(sealedSupplier);
        sl.add("foo");
        assertEquals(101605, sl.hashCode(), "Hash for [\"foo\"] should be 101605");
    }

    @Test
    @DisplayName("hashCode - three duplicate strings")
    void testHashCodeDuplicateElements() {
        SealableList<String> sl = new SealableList<>(sealedSupplier);
        sl.add("a");
        sl.add("a");
        sl.add("a");
        assertEquals(126112, sl.hashCode(), "Hash for [\"a\",\"a\",\"a\"] should be 126112");
    }

    @Test
    @DisplayName("hashCode - all null elements")
    void testHashCodeAllNullElements() {
        SealableList<Object> sl = new SealableList<>(sealedSupplier);
        sl.add(null);
        sl.add(null);
        assertEquals(961, sl.hashCode(), "Hash for [null,null] should be 961");
    }

    @Test
    @DisplayName("hashCode - after removal")
    void testHashCodeAfterRemoval() {
        SealableList<String> sl = new SealableList<>(sealedSupplier);
        sl.add("a");
        sl.add("b");
        sl.add("c");
        // remove "b"
        sl.remove(1);
        assertEquals(4067, sl.hashCode(), "Hash for [\"a\",\"c\"] should be 4067");
    }

    @Test
    @DisplayName("hashCode - after clear")
    void testHashCodeAfterClear() {
        SealableList<String> sl = new SealableList<>(sealedSupplier);
        sl.add("x");
        sl.clear();
        assertEquals(1, sl.hashCode(), "Cleared list must have hash code 1");
    }

    @Test
    @DisplayName("hashCode - custom object elements with constant hashCode")
    void testHashCodeCustomObjectElements() {
        SealableList<ConstantHash> sl = new SealableList<>(sealedSupplier);
        sl.add(new ConstantHash());
        sl.add(new ConstantHash());
        assertEquals(2305, sl.hashCode(), "Two objects with hashCode 42 should yield 2305");
    }

    @Test
    @DisplayName("hashCode - mixed type elements")
    void testHashCodeMixedTypeElements() {
        SealableList<Object> sl = new SealableList<>(sealedSupplier);
        // Integer hash = 5
        sl.add(5);
        // String hash = 97
        sl.add("a");
        assertEquals(1213, sl.hashCode(), "Hash for [5,\"a\"] should be 1213");
    }

    @Test
    @DisplayName("hashCode - consistency across multiple calls")
    void testHashCodeConsistencyAcrossCalls() {
        SealableList<String> sl = new SealableList<>(sealedSupplier);
        sl.add("a");
        sl.add("b");
        int first = sl.hashCode();
        int second = sl.hashCode();
        assertEquals(4066, first, "First call should return 4066");
        assertEquals(first, second, "Subsequent calls must return the same value");
    }

    @Test
    @DisplayName("hashCode - after set operation")
    void testHashCodeAfterSetOperation() {
        SealableList<String> sl = new SealableList<>(sealedSupplier);
        sl.add("a");
        sl.add("b");
        sl.set(1, "c");
        assertEquals(4067, sl.hashCode(), "Hash for [\"a\",\"c\"] after set should be 4067");
    }

    @Test
    @DisplayName("hashCode - element hashCode throws IllegalStateException")
    void testHashCodeElementHashCodeException() {
        SealableList<BadHash> sl = new SealableList<>(sealedSupplier);
        sl.add(new BadHash());
        assertThrows(IllegalStateException.class, sl::hashCode, "Exception from element.hashCode() must propagate");
    }

    @Test
    @DisplayName("hashCode - backing list hashCode throws UnsupportedOperationException")
    void testHashCodeBackingListHashCodeException() {
        ThrowingHashList<Integer> backing = new ThrowingHashList<>();
        backing.add(1);
        SealableList<Integer> sl = new SealableList<>(backing, sealedSupplier);
        assertThrows(UnsupportedOperationException.class, sl::hashCode, "Exception from backing list.hashCode() must be forwarded");
    }

    @Test
    @DisplayName("hashCode - concurrent modification should surface ConcurrentModificationException")
    void testHashCodeConcurrentModificationException() throws Exception {
        ConcurrentModList<Integer> backing = new ConcurrentModList<>();
        backing.add(1);
        backing.add(2);
        backing.add(3);
        SealableList<Integer> sl = new SealableList<>(backing, sealedSupplier);
        Thread modifier = new Thread(() -> {
            try {
                // Wait until hashCode() has obtained the iterator.
                backing.getIterationStartedLatch().await();
                // Perform a structural modification while iteration is in progress.
                backing.add(99);
                // Signal that modification is done.
                // just to keep thread alive
                backing.getModificationDoneLatch().await();
            } catch (InterruptedException ignored) {
            }
        });
        modifier.start();
        // The underlying iterator should detect the modification and throw CME.
        assertThrows(ConcurrentModificationException.class, sl::hashCode, "Concurrent modification during hashCode() must throw CME");
        // clean up the helper thread
        modifier.interrupt();
    }
}
