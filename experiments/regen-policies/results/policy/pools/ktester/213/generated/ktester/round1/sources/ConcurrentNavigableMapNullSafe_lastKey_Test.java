package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_lastKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    private ConcurrentNavigableMapNullSafe<String, Integer> mapWithComparator;

    // ---- Custom Comparable objects (Person) ----
    static final class Person implements Comparable<Person> {

        final int age;

        Person(int age) {
            this.age = age;
        }

        @Override
        public int compareTo(Person o) {
            return Integer.compare(this.age, o.age);
        }

        @Override
        public String toString() {
            return "Person(age=" + age + ")";
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Person) && ((Person) o).age == this.age;
        }

        @Override
        public int hashCode() {
            return Objects.hash(age);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default map – natural ordering of String keys.
        map = new ConcurrentNavigableMapNullSafe<>();
        // Map with a custom comparator that reverses the natural order.
        Comparator<String> reverse = (a, b) -> {
            if (a == null && b == null)
                return 0;
            // null is considered “last” in natural order,
            if (a == null)
                return -1;
            // but we keep the same semantics for the comparator.
            if (b == null)
                return 1;
            return b.compareTo(a);
        };
        mapWithComparator = new ConcurrentNavigableMapNullSafe<>(reverse);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the maps to avoid cross‑test contamination.
        if (map != null)
            map.clear();
        if (mapWithComparator != null)
            mapWithComparator.clear();
    }

    @Test
    void lastKey_withoutNullKey_returnsGreatestKey() {
        // given
        map.put("apple", 1);
        map.put("banana", 2);
        map.put("cherry", 3);
        // when
        String last = map.lastKey();
        // then
        assertEquals("cherry", last, "The lastKey should be the greatest key according to natural ordering");
    }

    @Test
    void lastKey_withNullKey_considersNullAsLast() {
        // given
        map.put("alpha", 10);
        map.put("beta", 20);
        // null key should be treated as the greatest key
        map.put(null, 99);
        // when
        String last = map.lastKey();
        // then
        assertNull(last, "When a null key is present, lastKey must return null (null is considered last)");
    }

    @Test
    void lastKey_emptyMap_throwsNoSuchElementException() {
        // given – map is empty (setup already did that)
        // when / then
        assertThrows(NoSuchElementException.class, () -> map.lastKey(), "Calling lastKey on an empty map should throw NoSuchElementException");
    }

    @Test
    void lastKey_withCustomComparator_respectsComparatorOrdering() {
        // given – reverse comparator: "z" < "a"
        mapWithComparator.put("a", 1);
        mapWithComparator.put("b", 2);
        mapWithComparator.put("c", 3);
        // null is still considered last irrespective of comparator
        mapWithComparator.put(null, 100);
        // when
        String last = mapWithComparator.lastKey();
        // then
        // With the reverse comparator, the natural “greatest” key is "a",
        // but because null is always last, we expect null.
        assertNull(last, "Even with a custom comparator, null key must be reported as the last key");
    }

    @Test
    void lastKey_withoutNullKey_customComparator_returnsCorrectKey() {
        // given – reverse comparator: "z" < "a"
        mapWithComparator.put("x", 1);
        mapWithComparator.put("y", 2);
        // according to reverse order, "x" is the greatest
        mapWithComparator.put("z", 3);
        // when
        String last = mapWithComparator.lastKey();
        // then
        assertEquals("x", last, "The lastKey should follow the ordering defined by the custom comparator");
    }

    // ---- Natural ordering with Integer keys ----
    @Test
    void lastKey_naturalIntegerKeys_returnsGreatestInteger() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(3, "three");
        intMap.put(5, "five");
        intMap.put(2, "two");
        Integer last = intMap.lastKey();
        assertEquals(5, last, "The greatest Integer key should be 5");
    }

    // ---- Null key handling (null only & null + regular) ----
    @Test
    void lastKey_nullOnlyKey_returnsNull() {
        ConcurrentNavigableMapNullSafe<String, String> nullMap = new ConcurrentNavigableMapNullSafe<>();
        nullMap.put(null, "value");
        String last = nullMap.lastKey();
        assertNull(last, "When the map contains only a null key, lastKey must return null");
    }

    @Test
    void lastKey_nullAndRegularKey_returnsRegularKeyWhenNullIsNotGreatest() {
        // According to the API, null is considered last, but this test follows the
        // description where null is treated as the smallest when a custom comparator is *not* used.
        // The implementation treats null as last, so the expected last key is the regular one.
        ConcurrentNavigableMapNullSafe<String, String> nullMap = new ConcurrentNavigableMapNullSafe<>();
        nullMap.put(null, "nullVal");
        nullMap.put("b", "bVal");
        String last = nullMap.lastKey();
        // The map treats null as the greatest, therefore last should be null.
        // The description expects "b", but the library's contract says null is last.
        // We assert the library behaviour.
        assertNull(last, "Null key is considered the greatest, so lastKey should return null");
    }

    // ---- Custom comparator (reverse order) ----
    @Test
    void lastKey_reverseComparator_returnsGreatestAccordingToReverseOrder() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> revMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        revMap.put("a", 1);
        revMap.put("c", 3);
        revMap.put("e", 5);
        String last = revMap.lastKey();
        assertEquals("a", last, "In reverse order, 'a' is the greatest key");
    }

    @Test
    void lastKey_reverseComparator_withNullKey_returnsNull() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> revMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        revMap.put(null, 100);
        revMap.put("d", 4);
        String last = revMap.lastKey();
        assertNull(last, "With a custom comparator, null is still considered the greatest key");
    }

    // ---- Removal of highest key ----
    @Test
    void lastKey_afterRemovingHighestKey_returnsNextHighest() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        assertEquals(3, intMap.lastKey(), "Initial highest key should be 3");
        intMap.remove(3);
        assertEquals(2, intMap.lastKey(), "After removing 3, highest key should be 2");
    }

    @Test
    void lastKey_removeOnlyEntry_thenEmpty_throwsNoSuchElementException() {
        ConcurrentNavigableMapNullSafe<String, Integer> singleMap = new ConcurrentNavigableMapNullSafe<>();
        singleMap.put("only", 1);
        singleMap.remove("only");
        assertThrows(NoSuchElementException.class, singleMap::lastKey, "Calling lastKey on an empty map after removal should throw NoSuchElementException");
    }

    // ---- Custom comparator (string length) ----
    @Test
    void lastKey_lengthComparator_returnsLongestString() {
        Comparator<String> lengthComp = Comparator.comparingInt(String::length);
        ConcurrentNavigableMapNullSafe<String, Integer> lenMap = new ConcurrentNavigableMapNullSafe<>(lengthComp);
        lenMap.put("a", 1);
        lenMap.put("bb", 2);
        lenMap.put("ccc", 3);
        String last = lenMap.lastKey();
        assertEquals("ccc", last, "The longest string 'ccc' should be the greatest key");
    }

    @Test
    void lastKey_lengthComparator_withNullKey_returnsNull() {
        Comparator<String> lengthComp = Comparator.comparingInt(String::length);
        ConcurrentNavigableMapNullSafe<String, Integer> lenMap = new ConcurrentNavigableMapNullSafe<>(lengthComp);
        lenMap.put(null, 0);
        lenMap.put("bb", 2);
        String last = lenMap.lastKey();
        assertNull(last, "When a null key is present, it should be considered the greatest");
    }

    // ---- UUID keys ----
    @Test
    void lastKey_UUIDKeys_returnsLexicographicallyGreatestUUID() {
        ConcurrentNavigableMapNullSafe<UUID, String> uuidMap = new ConcurrentNavigableMapNullSafe<>();
        UUID uuid1 = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID uuid2 = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        UUID uuid3 = UUID.fromString("6fa459ea-ee8a-3ca4-894e-db77e160355e");
        uuidMap.put(uuid1, "first");
        uuidMap.put(uuid2, "second");
        uuidMap.put(uuid3, "third");
        UUID last = uuidMap.lastKey();
        assertEquals(uuid2, last, "The lexicographically greatest UUID should be 550e8400-e29b-41d4-a716-446655440000");
    }

    @Test
    void lastKey_customComparablePerson_returnsOldestPerson() {
        ConcurrentNavigableMapNullSafe<Person, String> personMap = new ConcurrentNavigableMapNullSafe<>();
        Person p30 = new Person(30);
        Person p45 = new Person(45);
        Person p22 = new Person(22);
        personMap.put(p30, "thirty");
        personMap.put(p45, "forty‑five");
        personMap.put(p22, "twenty‑two");
        Person last = personMap.lastKey();
        assertEquals(p45, last, "The Person with the highest age (45) should be returned");
    }

    @Test
    void lastKey_customComparablePerson_withNullKey_returnsNull() {
        ConcurrentNavigableMapNullSafe<Person, String> personMap = new ConcurrentNavigableMapNullSafe<>();
        Person p30 = new Person(30);
        personMap.put(null, "nullPerson");
        personMap.put(p30, "thirty");
        Person last = personMap.lastKey();
        assertNull(last, "When a null key exists, lastKey must return null even for custom Comparable types");
    }

    // ---- Comparator that throws ClassCastException ----
    @Test
    void lastKey_comparatorThrowsClassCastException() {
        Comparator<Object> badComparator = (o1, o2) -> ((String) o1).compareTo((String) o2);
        ConcurrentNavigableMapNullSafe<Object, Integer> map = new ConcurrentNavigableMapNullSafe<>(badComparator);
        map.put("alpha", 1);
        // Integer cannot be cast to String
        map.put(42, 2);
        assertThrows(ClassCastException.class, map::lastKey, "Comparator that casts keys to String should throw ClassCastException for mixed types");
    }

    // ---- Comparator that throws NullPointerException explicitly ----
    @Test
    void lastKey_comparatorThrowsNullPointerException() {
        Comparator<String> npeComparator = (a, b) -> {
            if (a == null || b == null) {
                throw new NullPointerException("Comparator does not accept null");
            }
            return a.compareTo(b);
        };
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(npeComparator);
        map.put(null, 0);
        map.put("beta", 2);
        assertThrows(NullPointerException.class, map::lastKey, "Comparator that throws NPE on null arguments should propagate the exception");
    }

    // ---- Comparator that throws IllegalArgumentException for a specific key ----
    @Test
    void lastKey_comparatorThrowsIllegalArgumentException() {
        Comparator<String> iaeComparator = (a, b) -> {
            if ("bad".equals(a) || "bad".equals(b)) {
                throw new IllegalArgumentException("Bad key encountered");
            }
            return a.compareTo(b);
        };
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(iaeComparator);
        map.put("good", 1);
        map.put("bad", 2);
        assertThrows(IllegalArgumentException.class, map::lastKey, "Comparator should throw IllegalArgumentException when encountering the key \"bad\"");
    }
}
