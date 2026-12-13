package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_tailMap_2_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    private ConcurrentNavigableMapNullSafe<String, Integer> stringMap;

    // -----------------------------------------------------------------
    static class Foo {

        final int id;

        Foo(int id) {
            this.id = id;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to guarantee isolation.
        stringMap = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        stringMap = null;
    }

    @Test
    void tailMap_InclusiveFromExistingKey_IncludesKeyAndHigher() {
        // Arrange – populate map with a few keys and a null key.
        stringMap.put("a", 1);
        stringMap.put("b", 2);
        stringMap.put("c", 3);
        // null is considered the greatest key
        stringMap.put(null, 99);
        // Act – obtain a tail map starting at "b".
        ConcurrentNavigableMap<String, Integer> tail = stringMap.tailMap("b");
        // Assert – the view must contain "b", "c" and the null key, in order.
        assertEquals(3, tail.size(), "Tail map should contain three entries");
        assertTrue(tail.containsKey("b"));
        assertTrue(tail.containsKey("c"));
        assertTrue(tail.containsKey(null));
        // The first key in the tail view should be "b".
        assertEquals("b", tail.firstKey());
        // Verify that modifications on the view affect the original map.
        tail.put("d", 4);
        assertEquals(4, stringMap.get("d"));
        assertTrue(stringMap.containsKey("d"));
    }

    @Test
    void tailMap_InclusiveFromNullKey_ReturnsOnlyNullKey() {
        // Arrange – map with normal keys and a null key.
        stringMap.put("x", 10);
        stringMap.put("y", 20);
        stringMap.put(null, 30);
        // Act – tail map starting at null (null is the greatest key).
        ConcurrentNavigableMap<String, Integer> tail = stringMap.tailMap(null);
        // Assert – only the null entry should be present.
        assertEquals(1, tail.size());
        assertTrue(tail.containsKey(null));
        assertEquals(30, tail.get(null));
        // The first (and only) key must be null.
        assertNull(tail.firstKey());
    }

    @Test
    void tailMap_FromKeyGreaterThanAllExisting_ReturnsEmptyMap() {
        // Arrange – simple map without null.
        stringMap.put("a", 1);
        stringMap.put("b", 2);
        // Act – request a tail map from a key that is greater than any present key.
        ConcurrentNavigableMap<String, Integer> tail = stringMap.tailMap("z");
        // Assert – the view should be empty but still be a valid map instance.
        assertTrue(tail.isEmpty(), "Tail map from a key beyond the greatest should be empty");
        assertEquals(0, tail.size());
    }

    @Test
    void tailMap_IsAConcurrentNavigableMapAndRespectsComparator() {
        // Arrange – use a custom comparator that orders strings in reverse.
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        reverseMap.put("a", 1);
        reverseMap.put("b", 2);
        // null is still considered last (greatest) irrespective of comparator
        reverseMap.put(null, 99);
        // Act – tail map from "b". With reverse ordering, "b" is actually *smaller* than "a".
        NavigableMap<String, Integer> tail = reverseMap.tailMap("b");
        // Assert – because of reverse ordering, the tail should contain "b", "a" and null.
        assertEquals(3, tail.size());
        assertTrue(tail.containsKey("b"));
        assertTrue(tail.containsKey("a"));
        assertTrue(tail.containsKey(null));
        // The first key according to the reverse comparator should be "b".
        assertEquals("b", tail.firstKey());
    }

    @Test
    void tailMap_ModificationsDoNotAffectUnrelatedEntries() {
        // Arrange – populate map.
        stringMap.put("one", 1);
        stringMap.put("two", 2);
        stringMap.put("three", 3);
        stringMap.put(null, 100);
        // Act – obtain tail map from "two".
        ConcurrentNavigableMap<String, Integer> tail = stringMap.tailMap("two");
        // Remove an entry via the tail view.
        tail.remove("two");
        // Assert – original map reflects the removal, but entries before "two" stay untouched.
        assertFalse(stringMap.containsKey("two"));
        assertTrue(stringMap.containsKey("one"));
        // "one", "three", null remain
        assertEquals(3, stringMap.size());
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_NullFromKey_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> stringMap.tailMap(null), "Calling tailMap(null) should throw NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_EmptyMap_ReturnsEmptyView() {
        // map is freshly created and therefore empty
        ConcurrentNavigableMap<String, Integer> tail = stringMap.tailMap("anyKey");
        assertEquals(0, tail.size(), "Tail map of an empty map must be empty");
        assertTrue(tail.isEmpty());
        assertThrows(NoSuchElementException.class, tail::firstKey, "firstKey on an empty view should throw NoSuchElementException");
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_IntegerKeys_BasicInclusiveRange() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(2);
        assertEquals(2, tail.size(), "Expected keys 2 and 3");
        assertEquals(2, tail.firstKey());
        assertEquals(3, tail.lastKey());
        assertTrue(tail.containsKey(2));
        assertTrue(tail.containsKey(3));
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_IntegerKeys_LiveViewAfterAddition() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "b");
        intMap.put(3, "c");
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(2);
        assertEquals(2, tail.size());
        // add a new entry that belongs to the tail view
        intMap.put(4, "d");
        assertEquals(3, tail.size(), "Tail view should reflect the newly added key 4");
        assertTrue(tail.containsKey(4));
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_FromKeyBeyondGreatest_ReturnsEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(5);
        assertEquals(0, tail.size());
        assertTrue(tail.isEmpty());
        assertThrows(NoSuchElementException.class, tail::firstKey, "firstKey on an empty view should throw NoSuchElementException");
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_IntegerKeys_LiveViewAfterRemoval() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "b");
        intMap.put(3, "c");
        intMap.put(4, "d");
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(2);
        assertEquals(3, tail.size());
        assertEquals(2, tail.firstKey());
        // remove the first key from the original map
        intMap.remove(2);
        // view must shrink and its new firstKey must be 3
        assertEquals(2, tail.size());
        assertEquals(3, tail.firstKey());
        assertFalse(tail.containsKey(2));
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_ReverseComparator_IntegerKeys() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> revMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        revMap.put(1, "a");
        revMap.put(2, "b");
        revMap.put(3, "c");
        // In reverse order, keys >= 2 are 2 and 1
        NavigableMap<Integer, String> tail = revMap.tailMap(2);
        assertEquals(2, tail.size());
        // according to reverse ordering
        assertEquals(2, tail.firstKey());
        assertTrue(tail.containsKey(2));
        assertTrue(tail.containsKey(1));
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_IncompatibleKeyType_StringAgainstIntegerMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        // Use a raw type cast to bypass compile‑time generics checking.
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMap) intMap).tailMap("string"), "Supplying a String key to an Integer‑keyed map must throw ClassCastException");
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_IncompatibleKeyType_IntegerAgainstStringMap() {
        ConcurrentNavigableMapNullSafe<String, Integer> strMap = new ConcurrentNavigableMapNullSafe<>();
        strMap.put("a", 1);
        strMap.put("b", 2);
        // Use a raw type cast to bypass compile‑time generics checking.
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMap) strMap).tailMap(123), "Supplying an Integer key to a String‑keyed map must throw ClassCastException");
    }

    @Test
    void tailMap_NonComparableKey_ThrowsClassCastException() {
        ConcurrentNavigableMapNullSafe<Foo, String> fooMap = new ConcurrentNavigableMapNullSafe<>();
        fooMap.put(new Foo(1), "one");
        fooMap.put(new Foo(2), "two");
        // The map has no comparator and Foo does not implement Comparable
        assertThrows(ClassCastException.class, () -> fooMap.tailMap(new Foo(3)), "Calling tailMap with a non‑Comparable key on a map without a comparator must throw ClassCastException");
    }
}
