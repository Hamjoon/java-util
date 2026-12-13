package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentSkipListSet;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_tailSet_Test {

    private NavigableSet<String> set;

    /* -------------------------------------------------------------
     *  Non‑Comparable elements without comparator – ClassCastException
     * ------------------------------------------------------------- */
    static class Foo {

        final String name;

        Foo(String name) {
            this.name = name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for each test and populate it with a known order
        set = new ConcurrentNavigableSetNullSafe<>();
        // Natural ordering: null (sentinel) < "apple" < "banana" < "cherry"
        set.add(null);
        set.add("apple");
        set.add("banana");
        set.add("cherry");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared between tests
        set.clear();
    }

    @Test
    void tailSet_InclusiveTrue_ShouldContainFromElementAndHigher() {
        NavigableSet<String> tail = set.tailSet("banana", true);
        assertNotNull(tail);
        // Expected order: "banana", "cherry", null (null sentinel is considered highest when iterating)
        List<String> expected = Arrays.asList("banana", "cherry", null);
        List<String> actual = new ArrayList<>(tail);
        assertEquals(expected, actual);
    }

    @Test
    void tailSet_InclusiveFalse_ShouldExcludeFromElement() {
        NavigableSet<String> tail = set.tailSet("banana", false);
        assertNotNull(tail);
        // Expected order: "cherry", null
        List<String> expected = Arrays.asList("cherry", null);
        List<String> actual = new ArrayList<>(tail);
        assertEquals(expected, actual);
    }

    @Test
    void tailSet_FromNull_InclusiveTrue_ShouldReturnWholeSet() {
        NavigableSet<String> tail = set.tailSet(null, true);
        assertNotNull(tail);
        // Whole set in natural order (null sentinel first)
        List<String> expected = Arrays.asList(null, "apple", "banana", "cherry");
        List<String> actual = new ArrayList<>(tail);
        assertEquals(expected, actual);
    }

    @Test
    void tailSet_FromNull_InclusiveFalse_ShouldExcludeNullOnly() {
        NavigableSet<String> tail = set.tailSet(null, false);
        assertNotNull(tail);
        // All non‑null elements, natural order
        List<String> expected = Arrays.asList("apple", "banana", "cherry");
        List<String> actual = new ArrayList<>(tail);
        assertEquals(expected, actual);
    }

    @Test
    void tailSet_WithLengthComparator_InclusiveTrue() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        lengthSet.add(null);
        // length 4
        lengthSet.add("kiwi");
        // length 5
        lengthSet.add("apple");
        // length 6
        lengthSet.add("banana");
        // Tail from "apple" inclusive should contain "apple" and "banana"
        NavigableSet<String> tail = lengthSet.tailSet("apple", true);
        List<String> expected = Arrays.asList("apple", "banana");
        List<String> actual = new ArrayList<>(tail);
        assertEquals(expected, actual);
    }

    @Test
    void tailSet_WithLengthComparator_InclusiveFalse() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        lengthSet.add(null);
        // length 4
        lengthSet.add("kiwi");
        // length 5
        lengthSet.add("apple");
        // length 6
        lengthSet.add("banana");
        // Tail from "apple" exclusive should contain only "banana"
        NavigableSet<String> tail = lengthSet.tailSet("apple", false);
        List<String> expected = Collections.singletonList("banana");
        List<String> actual = new ArrayList<>(tail);
        assertEquals(expected, actual);
    }

    @Test
    void tailSet_FromNull_WithComparator_InclusiveTrue_ShouldReturnAll() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        lengthSet.add(null);
        lengthSet.add("a");
        lengthSet.add("bb");
        lengthSet.add("ccc");
        NavigableSet<String> tail = lengthSet.tailSet(null, true);
        List<String> expected = Arrays.asList(null, "a", "bb", "ccc");
        List<String> actual = new ArrayList<>(tail);
        assertEquals(expected, actual);
    }

    @Test
    void tailSet_FromNull_WithComparator_InclusiveFalse_ShouldExcludeNullOnly() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        lengthSet.add(null);
        lengthSet.add("a");
        lengthSet.add("bb");
        lengthSet.add("ccc");
        NavigableSet<String> tail = lengthSet.tailSet(null, false);
        List<String> expected = Arrays.asList("a", "bb", "ccc");
        List<String> actual = new ArrayList<>(tail);
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------------------
     *  Beyond maximum element
     * ------------------------------------------------------------- */
    @Test
    void tailSet_FromElementBeyondMaximum_ShouldReturnEmpty_InclusiveTrue() {
        NavigableSet<String> tail = set.tailSet("e", true);
        assertTrue(tail.isEmpty(), "Tail set should be empty when fromElement > max");
    }

    @Test
    void tailSet_FromElementBeyondMaximum_ShouldReturnEmpty_InclusiveFalse() {
        NavigableSet<String> tail = set.tailSet("e", false);
        assertTrue(tail.isEmpty(), "Tail set should be empty when fromElement > max");
    }

    /* -------------------------------------------------------------
     *  From element equal to minimum
     * ------------------------------------------------------------- */
    @Test
    void tailSet_FromMinimum_InclusiveTrue_ShouldReturnWholeSet() {
        NavigableSet<String> tail = set.tailSet("a", true);
        List<String> expected = Arrays.asList("a", "b", "c", "d");
        assertEquals(expected, new ArrayList<>(tail));
    }

    @Test
    void tailSet_FromMinimum_InclusiveFalse_ShouldExcludeMinimum() {
        NavigableSet<String> tail = set.tailSet("a", false);
        List<String> expected = Arrays.asList("b", "c", "d");
        assertEquals(expected, new ArrayList<>(tail));
    }

    /* -------------------------------------------------------------
     *  Empty underlying set
     * ------------------------------------------------------------- */
    @Test
    void tailSet_OnEmptySet_ShouldAlwaysReturnEmpty() {
        NavigableSet<String> empty = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(empty.tailSet("any", true).isEmpty());
        assertTrue(empty.tailSet(null, false).isEmpty());
    }

    /* -------------------------------------------------------------
     *  Reverse order comparator
     * ------------------------------------------------------------- */
    @Test
    void tailSet_WithReverseComparator_InclusiveTrue() {
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> revSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        revSet.addAll(Arrays.asList("a", "b", "c"));
        // In reverse order the natural ordering is d > c > b > a, so tailSet("c", true) yields c, b, a
        NavigableSet<String> tail = revSet.tailSet("c", true);
        List<String> expected = Arrays.asList("c", "b", "a");
        assertEquals(expected, new ArrayList<>(tail));
    }

    @Test
    void tailSet_WithReverseComparator_InclusiveFalse() {
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> revSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        revSet.addAll(Arrays.asList("a", "b", "c"));
        NavigableSet<String> tail = revSet.tailSet("c", false);
        List<String> expected = Arrays.asList("b", "a");
        assertEquals(expected, new ArrayList<>(tail));
    }

    /* -------------------------------------------------------------
     *  Type mismatch – expecting ClassCastException
     * ------------------------------------------------------------- */
    @Test
    void tailSet_TypeMismatch_ShouldThrowClassCastException() {
        // The set holds Strings; we pass an Integer as fromElement via a raw view to force a runtime CCE.
        assertThrows(ClassCastException.class, () -> ((NavigableSet) set).tailSet(123, true));
    }

    /* -------------------------------------------------------------
     *  View semantics – modifications on the tail view affect the original set
     * ------------------------------------------------------------- */
    @Test
    void tailSet_ViewIsLive_AdditionReflectedInOriginalSet() {
        NavigableSet<String> tail = set.tailSet("b", true);
        // add new element via the view
        tail.add("x");
        assertTrue(set.contains("x"), "Element added to tail view must appear in the original set");
        // Verify ordering – the new element should be after "d"
        List<String> expected = Arrays.asList(null, "a", "b", "c", "d", "x");
        assertEquals(expected, new ArrayList<>(set));
    }

    /* -------------------------------------------------------------
     *  Null internalSet – should throw NullPointerException immediately
     * ------------------------------------------------------------- */
    @Test
    void tailSet_NullInternalSet_ShouldThrowNullPointerException() throws Exception {
        // Create instance via reflection and force internalSet to null.
        ConcurrentNavigableSetNullSafe<String> broken = new ConcurrentNavigableSetNullSafe<>();
        Field internal = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internal.setAccessible(true);
        internal.set(broken, null);
        assertThrows(NullPointerException.class, () -> broken.tailSet("any", true));
    }

    @Test
    void tailSet_NonComparableElementsWithoutComparator_ShouldThrowClassCastException() throws Exception {
        // Use raw type to bypass generic compile‑time checks.
        ConcurrentNavigableSetNullSafe raw = new ConcurrentNavigableSetNullSafe();
        // Populate internalSet via reflection with a Foo instance.
        Field internal = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internal.setAccessible(true);
        NavigableSet<Object> internalSet = new ConcurrentSkipListSet<>();
        internalSet.add(new Foo("x"));
        internal.set(raw, internalSet);
        // The call to tailSet must trigger a comparison of Foo, causing CCE.
        assertThrows(ClassCastException.class, () -> raw.tailSet(new Foo("y"), true));
    }

    /* -------------------------------------------------------------
     *  Comparator that throws RuntimeException – IllegalArgumentException
     * ------------------------------------------------------------- */
    @Test
    void tailSet_ComparatorThrowsException_ShouldPropagateIllegalArgumentException_InclusiveTrue() {
        Comparator<String> badComparator = (s1, s2) -> {
            if ("bad".equals(s1) || "bad".equals(s2)) {
                throw new IllegalArgumentException("bad value not allowed");
            }
            return s1.compareTo(s2);
        };
        NavigableSet<String> setWithBad = new ConcurrentNavigableSetNullSafe<>(badComparator);
        setWithBad.addAll(Arrays.asList("good", "bad", "ugly"));
        assertThrows(IllegalArgumentException.class, () -> setWithBad.tailSet("bad", true));
    }

    @Test
    void tailSet_ComparatorThrowsException_ShouldPropagateIllegalArgumentException_InclusiveFalse() {
        Comparator<String> badComparator = (s1, s2) -> {
            if ("bad".equals(s1) || "bad".equals(s2)) {
                throw new IllegalArgumentException("bad value not allowed");
            }
            return s1.compareTo(s2);
        };
        NavigableSet<String> setWithBad = new ConcurrentNavigableSetNullSafe<>(badComparator);
        setWithBad.addAll(Arrays.asList("good", "bad", "ugly"));
        assertThrows(IllegalArgumentException.class, () -> setWithBad.tailSet("bad", false));
    }
}
