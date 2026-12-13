package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

import org.mockito.*;
import static org.mockito.Mockito.*;

import java.util.*;
import java.util.stream.*;

import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_indexOf_Test {

    /* --------------------------------------------------------------------- */
    /*  Lifecycle hooks – nothing special is required for these tests.      */
    /* --------------------------------------------------------------------- */
    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialisation required.
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    /* --------------------------------------------------------------------- */
    /*  1️⃣  Basic behaviour – element present                                   */
    /* --------------------------------------------------------------------- */
    @Test
    void indexOf_returnsCorrectIndex_whenElementIsPresent() {
        // given
        List<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // when
        int idx = list.indexOf(20);

        // then
        assertEquals(1, idx, "indexOf should return the position of the element");
    }

    /* --------------------------------------------------------------------- */
    /*  2️⃣  Basic behaviour – element absent                                    */
    /* --------------------------------------------------------------------- */
    @Test
    void indexOf_returnsMinusOne_whenElementIsAbsent() {
        // given
        List<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");

        // when
        int idx = list.indexOf("gamma");

        // then
        assertEquals(-1, idx, "indexOf should return -1 when the element is not in the list");
    }

    /* --------------------------------------------------------------------- */
    /*  3️⃣  Null handling – list allows null                                    */
    /* --------------------------------------------------------------------- */
    @Test
    void indexOf_handlesNullElement_correctly() {
        // given
        List<String> list = new ConcurrentList<>();
        list.add(null);
        list.add("first");
        list.add(null); // second null

        // when
        int firstNullIdx = list.indexOf(null);
        int missingIdx   = list.indexOf("missing");

        // then
        assertEquals(0, firstNullIdx, "The first occurrence of null should be at index 0");
        assertEquals(-1, missingIdx, "Missing element should yield -1");
    }

    /* --------------------------------------------------------------------- */
    /*  4️⃣  Wrapper mode – delegating to an external List (mocked)            */
    /* --------------------------------------------------------------------- */
    @Test
    void indexOf_delegatesToUnderlyingList_whenWrapped(@Mock List<String> backingList) {
        // given
        when(backingList.indexOf("hello")).thenReturn(42);
        ConcurrentList<String> concurrent = new ConcurrentList<>(backingList);

        // when
        int result = concurrent.indexOf("hello");

        // then
        assertEquals(42, result, "Result should be whatever the backing list returns");
        verify(backingList, times(1)).indexOf("hello");
    }

    /* --------------------------------------------------------------------- */
    /*  5️⃣  Concurrency – multiple threads reading indexOf concurrently      */
    /* --------------------------------------------------------------------- */
    @Test
    void indexOf_isThreadSafe_underConcurrentReads() throws InterruptedException {
        // given
        List<Integer> list = new ConcurrentList<>();
        for (int i = 0; i < 100; i++) {
            list.add(i);
        }

        // when – launch many threads that repeatedly call indexOf
        int threadCount = 20;
        Thread[] threads = new Thread[threadCount];
        Runnable task = () -> {
            for (int i = 0; i < 1000; i++) {
                // any value is fine – we only care that no exception is thrown
                assertTrue(list.indexOf(i % 100) >= 0);
            }
        };
        for (int t = 0; t < threadCount; t++) {
            threads[t] = new Thread(task);
            threads[t].start();
        }
        for (Thread t : threads) {
            t.join();
        }

        // then – if we reach this point without deadlock or exception the test passes
        assertEquals(100, list.size(), "List size must remain unchanged after concurrent reads");
    }

    /* --------------------------------------------------------------------- */
    /*  Parameterised tests – cover the extensive JSON test matrix            */
    /* --------------------------------------------------------------------- */

    // ---------- Helper classes for special test cases ----------
    static class Point {
        final int x;
        Point(int x) { this.x = x; }
        @Override public boolean equals(Object o) {
            return (o instanceof Point) && ((Point) o).x == this.x;
        }
        @Override public int hashCode() { return Objects.hash(x); }
    }

    static class BadEquals {
        final String value;
        BadEquals(String v) { this.value = v; }
        @Override public boolean equals(Object o) {
            throw new RuntimeException("Deliberate exception in equals");
        }
        @Override public int hashCode() { return Objects.hash(value); }
    }

    static class BadEqualsNPE {
        final String value;
        BadEqualsNPE(String v) { this.value = v; }
        @Override public boolean equals(Object o) {
            throw new NullPointerException("Deliberate NPE in equals");
        }
        @Override public int hashCode() { return Objects.hash(value); }
    }

    /** List implementation whose indexOf always throws UnsupportedOperationException */
    static class IndexOfUnsupportedList<E> extends ArrayList<E> {
        @Override public int indexOf(Object o) {
            throw new UnsupportedOperationException("indexOf not supported");
        }
    }

    // ---------- Element present ----------
    @ParameterizedTest(name = "{index} => list={0}, o={1}, expected={2}")
    @MethodSource("provideElementsPresent")
    void indexOf_returnsExpected_whenElementPresent(List<?> list, Object o, int expected) {
        // given
        ConcurrentList<?> concurrent = new ConcurrentList<>(list);

        // when
        int result = concurrent.indexOf(o);

        // then
        assertEquals(expected, result);
    }

    static Stream<Arguments> provideElementsPresent() {
        return Stream.of(
                // underlying list contains the element 42 at index 0
                Arguments.of(new ArrayList<>(Collections.singletonList(42)), 42, 0),

                // ["first", "second", "middle", "fourth"] -> "middle" at index 2
                Arguments.of(new ArrayList<>(Arrays.asList("first", "second", "middle", "fourth")), "middle", 2),

                // ["a", "b", "c", "last"] -> "last" at index 3
                Arguments.of(new ArrayList<>(Arrays.asList("a", "b", "c", "last")), "last", 3),

                // ten string elements "0".."9" -> "9" at index 9
                Arguments.of(IntStream.range(0, 10)
                        .mapToObj(i -> String.valueOf(i))
                        .collect(Collectors.toCollection(ArrayList::new)), "9", 9)
        );
    }

    // ---------- Element absent ----------
    @ParameterizedTest(name = "{index} => list={0}, o={1}, expected=-1")
    @MethodSource("provideElementsAbsent")
    void indexOf_returnsMinusOne_whenElementAbsent(List<?> list, Object o) {
        // given
        ConcurrentList<?> concurrent = new ConcurrentList<>(list);

        // when
        int result = concurrent.indexOf(o);

        // then
        assertEquals(-1, result);
    }

    static Stream<Arguments> provideElementsAbsent() {
        return Stream.of(
                // list does not contain 99
                Arguments.of(new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5)), 99),

                // ["x","y","z"] does not contain "missing"
                Arguments.of(new ArrayList<>(Arrays.asList("x", "y", "z")), "missing")
        );
    }

    // ---------- Null element handling ----------
    @Test
    void indexOf_nullElement_firstOccurrenceReturned() {
        // underlying list ["a", null, "b"]
        List<Object> backing = new ArrayList<>(Arrays.asList("a", null, "b"));
        ConcurrentList<Object> concurrent = new ConcurrentList<>(backing);

        int idx = concurrent.indexOf(null);
        assertEquals(1, idx, "First null should be at index 1");
    }

    @Test
    void indexOf_nullElement_notFoundReturnsMinusOne() {
        // underlying list ["x", "y"]
        List<Object> backing = new ArrayList<>(Arrays.asList("x", "y"));
        ConcurrentList<Object> concurrent = new ConcurrentList<>(backing);

        int idx = concurrent.indexOf(null);
        assertEquals(-1, idx, "Null not present should yield -1");
    }

    @Test
    void indexOf_multipleNulls_returnsFirstIndex() {
        // ["a", null, null, "b"]
        List<Object> backing = new ArrayList<>(Arrays.asList("a", null, null, "b"));
        ConcurrentList<Object> concurrent = new ConcurrentList<>(backing);

        int idx = concurrent.indexOf(null);
        assertEquals(1, idx, "First null occurrence should be returned even with duplicates");
    }

    // ---------- Empty list ----------
    @Test
    void indexOf_onEmptyList_returnsMinusOne_forAnyObject() {
        ConcurrentList<String> empty = new ConcurrentList<>();
        assertEquals(-1, empty.indexOf("any"));
        assertEquals(-1, empty.indexOf(null));
    }

    // ---------- First occurrence among duplicates ----------
    @Test
    void indexOf_firstOccurrenceAmongDuplicates() {
        List<String> backing = new ArrayList<>(Arrays.asList("dup", "dup", "unique"));
        ConcurrentList<String> concurrent = new ConcurrentList<>(backing);
        assertEquals(0, concurrent.indexOf("dup"));
    }

    // ---------- Search for equal but different type ----------
    @Test
    void indexOf_differentRuntimeTypesAreNotEqual() {
        List<Integer> backing = new ArrayList<>(Collections.singletonList(5));
        ConcurrentList<Integer> concurrent = new ConcurrentList<>(backing);
        // searching with Long 5L should not match Integer 5
        assertEquals(-1, concurrent.indexOf(5L));
    }

    // ---------- Search using overridden equals ----------
    @Test
    void indexOf_usesOverriddenEquals() {
        List<Point> backing = new ArrayList<>(Arrays.asList(new Point(1), new Point(2)));
        ConcurrentList<Point> concurrent = new ConcurrentList<>(backing);
        assertEquals(1, concurrent.indexOf(new Point(2)));
    }

    // ---------- Non‑null search when nulls are present ----------
    @Test
    void indexOf_nonNullWhenNullsPresent() {
        List<String> backing = new ArrayList<>(Arrays.asList(null, "x"));
        ConcurrentList<String> concurrent = new ConcurrentList<>(backing);
        assertEquals(1, concurrent.indexOf("x"));
    }

    // ---------- Underlying list implementation variation (LinkedList) ----------
    @Test
    void indexOf_worksWithLinkedListBacking() {
        List<String> linked = new LinkedList<>(Arrays.asList("linked", "list"));
        ConcurrentList<String> concurrent = new ConcurrentList<>(linked);
        assertEquals(1, concurrent.indexOf("list"));
    }

    // ---------- Underlying list is null ----------
    @Test
    void indexOf_throwsNPE_whenBackingListIsNull() {
        ConcurrentList<String> concurrent = new ConcurrentList<>(null);
        assertThrows(NullPointerException.class, () -> concurrent.indexOf("anyValue"));
    }

    // ---------- Underlying list indexOf throws UnsupportedOperationException ----------
    @Test
    void indexOf_propagatesUnsupportedOperationException_fromBackingList() {
        List<String> badList = new IndexOfUnsupportedList<>();
        badList.add("trigger"); // element irrelevant
        ConcurrentList<String> concurrent = new ConcurrentList<>(badList);
        assertThrows(UnsupportedOperationException.class, () -> concurrent.indexOf("trigger"));
    }

    // ---------- Parameter object's equals throws RuntimeException ----------
    @Test
    void indexOf_propagatesRuntimeException_fromArgumentEquals() {
        List<BadEquals> backing = new ArrayList<>(Collections.singletonList(new BadEquals("a")));
        ConcurrentList<BadEquals> concurrent = new ConcurrentList<>(backing);
        BadEquals bad = new BadEquals("b");
        assertThrows(RuntimeException.class, () -> concurrent.indexOf(bad));
    }

    // ---------- Parameter object's equals throws NullPointerException ----------
    @Test
    void indexOf_propagatesNullPointerException_fromArgumentEquals() {
        List<BadEqualsNPE> backing = new ArrayList<>(Collections.singletonList(new BadEqualsNPE("a")));
        ConcurrentList<BadEqualsNPE> concurrent = new ConcurrentList<>(backing);
        BadEqualsNPE bad = new BadEqualsNPE("b");
        assertThrows(NullPointerException.class, () -> concurrent.indexOf(bad));
    }
}