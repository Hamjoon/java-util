package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class TTLCache_containsValue_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * Simple POJO with proper equals / hashCode based on name & age.
     */
    static class Person {

        final String name;

        final int age;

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
     * Subclass that only cares about name for equality.
     */
    static final class Employee extends Person {

        final double salary;

        Employee(String name, double salary) {
            super(name, 0);
            this.salary = salary;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o instanceof Person) {
                Person p = (Person) o;
                return Objects.equals(name, p.name);
            }
            return false;
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

    static final class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Bad equals invoked");
        }
    }

    /**
     * Create a fresh cache before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Default TTL of 10 seconds, no size limit, default cleanup interval (60 seconds)
        ttlCache = new TTLCache<>(10_000L, -1);
    }

    /**
     * Clear the cache after each test to avoid cross‑test interference.
     */
    @AfterEach
    void teardownAfterEach() {
        ttlCache.clear();
    }

    /**
     * Global clean‑up of the background purge thread used by all TTLCache instances.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    private static Stream<Arguments> emptyCacheProvider() {
        return Stream.of(Arguments.of("any", false));
    }

    private static Stream<Arguments> singleEntryProvider() {
        return Stream.of(Arguments.of("foo", true, "present"), Arguments.of("bar", false, "absent"));
    }

    @Test
    void containsValue_returnsTrueWhenValueIsPresent() {
        ttlCache.put(1, "Alpha");
        ttlCache.put(2, "Beta");
        assertTrue(ttlCache.containsValue("Alpha"), "Cache should contain value \"Alpha\"");
        assertTrue(ttlCache.containsValue("Beta"), "Cache should contain value \"Beta\"");
    }

    @Test
    void containsValue_returnsFalseWhenValueIsAbsent() {
        ttlCache.put(1, "Alpha");
        ttlCache.put(2, "Beta");
        assertFalse(ttlCache.containsValue("Gamma"), "Cache should not contain value \"Gamma\"");
        assertFalse(ttlCache.containsValue(null), "Cache should not contain null when none was stored");
    }

    @Test
    void containsValue_correctlyHandlesNullValues() {
        // Cache supports null values
        ttlCache.put(10, null);
        ttlCache.put(20, "NotNull");
        assertTrue(ttlCache.containsValue(null), "Cache should report presence of a null value");
        assertTrue(ttlCache.containsValue("NotNull"), "Cache should still report other values correctly");
    }

    @Test
    void containsValue_returnsFalseAfterEntryExpiration() throws InterruptedException {
        // TTL = 200 ms, cleanup interval = 100 ms (fast enough for the test)
        ttlCache = new TTLCache<>(200L, -1, 100L);
        ttlCache.put(1, "SoonGone");
        ttlCache.put(2, "AlsoGone");
        // Ensure the values are present initially
        assertTrue(ttlCache.containsValue("SoonGone"));
        assertTrue(ttlCache.containsValue("AlsoGone"));
        // Wait longer than the TTL so the background purge task removes the entries
        Thread.sleep(350L);
        // After expiration the values must no longer be reported as present
        assertFalse(ttlCache.containsValue("SoonGone"));
        assertFalse(ttlCache.containsValue("AlsoGone"));
        assertFalse(ttlCache.containsValue(null), "No null values should be present after expiration");
    }

    @ParameterizedTest(name = "[Empty cache] containsValue({0}) → {1}")
    @MethodSource("emptyCacheProvider")
    void containsValue_emptyCache(String value, boolean expected) {
        // cache is empty by default
        assertEquals(expected, ttlCache.containsValue(value));
    }

    @ParameterizedTest(name = "[Single entry] containsValue({0}) → {1} ({2})")
    @MethodSource("singleEntryProvider")
    void containsValue_singleEntry(String value, boolean expected, String _desc) {
        ttlCache.put(1, "foo");
        assertEquals(expected, ttlCache.containsValue(value));
    }

    @Test
    void containsValue_nullSearchValueWithNonNullEntries() {
        ttlCache.put(1, "value1");
        ttlCache.put(2, "value2");
        assertFalse(ttlCache.containsValue(null), "Searching for null must return false when cache holds only non‑null values");
    }

    @Test
    void containsValue_multipleEntries_matchFoundLater() {
        ttlCache.put(1, "a");
        ttlCache.put(2, "b");
        ttlCache.put(3, "target");
        ttlCache.put(4, "c");
        assertTrue(ttlCache.containsValue("target"));
    }

    @Test
    void containsValue_multipleEntries_noMatch() {
        ttlCache.put(1, "a");
        ttlCache.put(2, "b");
        ttlCache.put(3, "c");
        ttlCache.put(4, "d");
        assertFalse(ttlCache.containsValue("missing"));
    }

    @Test
    void containsValue_duplicateValuesAcrossKeys() {
        ttlCache.put(1, "shared");
        ttlCache.put(2, "shared");
        assertTrue(ttlCache.containsValue("shared"));
    }

    @Test
    void containsValue_valueRemainsAfterUnrelatedRemoval() {
        ttlCache.put(1, "keep");
        ttlCache.put(2, "remove");
        ttlCache.remove(2);
        assertTrue(ttlCache.containsValue("keep"));
    }

//     @Test
//     void containsValue_customObjectEquality_match() {
//         Person stored = new Person("Alice", 30);
//         ttlCache.put(1, stored);
//         Person search = new Person("Alice", 30);
//         assertTrue(ttlCache.containsValue(search));
//     }

//     @Test
//     void containsValue_customObjectEquality_noMatch() {
//         Person stored = new Person("Alice", 30);
//         ttlCache.put(1, stored);
//         Person search = new Person("Bob", 25);
//         assertFalse(ttlCache.containsValue(search));
//     }

//     @Test
//     void containsValue_subclassInstanceEquality_match() {
//         // Store a Person with name "John"
//         ttlCache.put(1, new Person("John", 40));
//         // Search with an Employee having the same name
//         assertTrue(ttlCache.containsValue(new Employee("John", 1000)));
//     }

//     @Test
//     void containsValue_nanDoubleValueHandling() {
//         ttlCache.put(1, Double.NaN);
//         assertTrue(ttlCache.containsValue(Double.NaN), "Objects.equals should treat two NaN values as equal");
//     }

//     @Test
//     void containsValue_exceptionPropagationFromEquals() {
//         BadEquals stored = new BadEquals();
//         ttlCache.put(1, stored);
//         BadEquals search = new BadEquals();
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ttlCache.containsValue(search), "Exception from equals() should propagate");
//         assertEquals("Bad equals invoked", ex.getMessage());
//     }

    @Test
    void containsValue_nullNodeInCacheEntry_throwsNPE() throws Exception {
        // Insert a well‑formed entry first so the map is not empty
        ttlCache.put(1, "valid");
        // Access the private cacheMap field via reflection
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Integer, Object> cacheMap = (ConcurrentMap<Integer, Object>) mapField.get(ttlCache);
        // Create a CacheEntry instance with a null node using reflection
        Class<?> entryClass = Class.forName("com.cedarsoftware.util.TTLCache$CacheEntry");
        Object malformedEntry = entryClass.getDeclaredConstructor().newInstance();
        // Force the internal 'node' field to null (it is already null, but we make it explicit)
        Field nodeField = entryClass.getDeclaredField("node");
        nodeField.setAccessible(true);
        nodeField.set(malformedEntry, null);
        // Put the malformed entry into the map under a new key
        cacheMap.put(999, malformedEntry);
        // The next call should hit the malformed entry and throw NPE
        NullPointerException npe = assertThrows(NullPointerException.class, () -> ttlCache.containsValue("any"), "Accessing entry.node.value when node is null must throw NPE");
        assertNotNull(npe);
    }

    @Test
    void containsValue_expiredEntryIsNotConsidered() throws InterruptedException {
        // TTL = 10 ms, cleanup interval = 5 ms
        ttlCache = new TTLCache<>(10L, -1, 5L);
        ttlCache.put(1, "old");
        assertTrue(ttlCache.containsValue("old"));
        // wait past TTL
        Thread.sleep(30L);
        assertFalse(ttlCache.containsValue("old"));
    }
}