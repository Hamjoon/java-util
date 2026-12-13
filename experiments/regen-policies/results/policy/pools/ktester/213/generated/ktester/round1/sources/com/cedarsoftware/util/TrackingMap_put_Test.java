package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class TrackingMap_put_Test {

    @Mock
    private Map<String, Integer> // mocked backing map
    mockMap;

    // system under test
    private TrackingMap<String, Integer> trackingMap;

    /**
     * Simple POJO used to verify that custom objects are stored correctly.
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
            Person person = (Person) o;
            return age == person.age && Objects.equals(name, person.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }

        @Override
        public String toString() {
            return "Person{name='" + name + "', age=" + age + '}';
        }
    }

    /**
     * Key class that deliberately returns a constant hash code to force collisions.
     * Equality is based on the {@code id} field.
     */
    static class CollidingKey {

        private final String id;

        CollidingKey(String id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            // constant hash to cause collisions
            return 42;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (!(obj instanceof CollidingKey))
                return false;
            CollidingKey other = (CollidingKey) obj;
            return Objects.equals(id, other.id);
        }

        @Override
        public String toString() {
            return "CollidingKey{id='" + id + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock instance for us (field annotated with @Mock)
        // Create a fresh TrackingMap that wraps the mock backing map
        trackingMap = new TrackingMap<>(mockMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure a clean state for the next test
        trackingMap = null;
        mockMap = null;
    }

    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// Insert a new key/value pair.
        arguments("alpha", "first", null, "Insert a new key/value pair. Should return null and store entry."), // Insert a mapping with a null key.
        arguments(null, "nullKeyValue", null, "Insert a mapping with a null key. Should return null and store entry."), // Insert a mapping with a null value.
        arguments("beta", null, null, "Insert a mapping with a null value. Should return null and store entry."), // Overwrite an existing key.
        arguments("alpha", "second", "first", "Overwrite existing key; should return previous value 'first'."), // Put the same value for an existing key.
        arguments("alpha", "second", "second", "Put same value again; should return previous value which is also 'second'."));
    }

    @Test
    void putReturnsNullWhenKeyWasAbsent() {
        // GIVEN – the backing map will return null for a new key
        when(mockMap.put("apple", 1)).thenReturn(null);
        // WHEN
        Integer previous = trackingMap.put("apple", 1);
        // THEN
        assertNull(previous, "put should return null when the key did not previously exist");
        verify(mockMap, times(1)).put("apple", 1);
        // The wrapped map should still be the mock we supplied
        assertSame(mockMap, trackingMap.getWrappedMap(), "getWrappedMap should return the original backing map");
    }

    @Test
    void putReturnsPreviousValueWhenKeyAlreadyExists() {
        // GIVEN – the backing map already contains the key and will return the old value
        when(mockMap.put("banana", 2)).thenReturn(5);
        // WHEN
        Integer previous = trackingMap.put("banana", 2);
        // THEN
        assertEquals(5, previous, "put should return the previous value associated with the key");
        verify(mockMap, times(1)).put("banana", 2);
    }

    @Test
    void putAllowsNullKeyAndNullValue() {
        // GIVEN – the backing map accepts nulls and returns null for the first insertion
        when(mockMap.put(null, null)).thenReturn(null);
        when(mockMap.put(null, 10)).thenReturn(null);
        // WHEN – first insertion of a null key/value
        Integer firstResult = trackingMap.put(null, null);
        // WHEN – second insertion replaces the null value
        Integer secondResult = trackingMap.put(null, 10);
        // THEN
        assertNull(firstResult, "First put with null key/value should return null");
        assertNull(secondResult, "Second put (replacing null) should return the previous null value");
        verify(mockMap, times(2)).put(eq(null), any());
    }

    @Test
    void putDelegatesExactlyOncePerCall() {
        // GIVEN
        when(mockMap.put("key", 100)).thenReturn(null);
        // WHEN
        trackingMap.put("key", 100);
        // second call with same key but different value
        trackingMap.put("key", 200);
        // THEN
        verify(mockMap, times(2)).put(eq("key"), anyInt());
    }

    @ParameterizedTest(name = "{index}: put({0}, {1}) → expected {2}")
    @MethodSource("basicBehaviorProvider")
    void putBasicBehavior(String key, Object value, Object expectedReturn, String description) {
        // Use a real HashMap so we can assert the internal state after the call
        Map<String, Object> realMap = new HashMap<>();
        TrackingMap<String, Object> map = new TrackingMap<>(realMap);
        // WHEN
        Object previous = map.put(key, value);
        // THEN
        assertEquals(expectedReturn, previous, description);
        // Verify that the map now contains the expected entry
        assertTrue(map.getWrappedMap().containsKey(key), "After put, the map must contain the key");
        assertEquals(value, map.getWrappedMap().get(key), "After put, the map must contain the new value");
    }

    @Test
    void putOverwriteWithPreviousNull() {
        Map<String, String> realMap = new HashMap<>();
        TrackingMap<String, String> map = new TrackingMap<>(realMap);
        // first insertion (null value)
        assertNull(map.put("delta", null));
        assertTrue(realMap.containsKey("delta"));
        assertNull(realMap.get("delta"));
        // overwrite with non‑null value
        assertNull(map.put("delta", "nonNull"));
        assertEquals("nonNull", realMap.get("delta"));
    }

    @Test
    void putCustomObjectValue() {
        Map<String, Person> realMap = new HashMap<>();
        TrackingMap<String, Person> map = new TrackingMap<>(realMap);
        Person john = new Person("John", 30);
        Person jane = new Person("Jane", 25);
        // first insertion
        assertNull(map.put("personKey", john));
        assertSame(john, realMap.get("personKey"));
        // overwrite with a different Person
        Person previous = map.put("personKey", jane);
        assertEquals(john, previous, "Previous value should be the original Person instance");
        assertSame(jane, realMap.get("personKey"));
    }

    @Test
    void putEqualButDistinctKeyObject() {
        Map<String, String> realMap = new HashMap<>();
        TrackingMap<String, String> map = new TrackingMap<>(realMap);
        // distinct String instance with same content
        String distinct = new String("gamma");
        assertNull(map.put(distinct, "firstValue"));
        assertEquals("firstValue", realMap.get("gamma"));
        // literal "gamma" should be considered equal
        String previous = map.put("gamma", "secondValue");
        assertEquals("firstValue", previous);
        assertEquals("secondValue", realMap.get("gamma"));
    }

    @Test
    void putHashCollisionDistinctKeys() {
        Map<CollidingKey, String> realMap = new HashMap<>();
        TrackingMap<CollidingKey, String> map = new TrackingMap<>(realMap);
        CollidingKey keyA1 = new CollidingKey("A");
        // equal according to equals()
        CollidingKey keyA2 = new CollidingKey("A");
        CollidingKey keyB = new CollidingKey("B");
        // first insertion
        assertNull(map.put(keyA1, "valueA"));
        // second insertion with a different logical key but same hash
        assertNull(map.put(keyB, "valueB"));
        // overwrite first colliding key
        String previous = map.put(keyA2, "newValueA");
        assertEquals("valueA", previous);
        assertEquals("newValueA", realMap.get(keyA1));
        assertEquals("valueB", realMap.get(keyB));
    }

    @Test
    void putCollectionAsKey() {
        Map<List<Integer>, String> realMap = new HashMap<>();
        TrackingMap<List<Integer>, String> map = new TrackingMap<>(realMap);
        List<Integer> listKey = Arrays.asList(1, 2, 3);
        assertNull(map.put(listKey, "listKeyValue"));
        assertEquals("listKeyValue", realMap.get(listKey));
        // overwrite using an equal list instance (Arrays.asList creates equal list)
        String previous = map.put(Arrays.asList(1, 2, 3), "updatedListKeyValue");
        assertEquals("listKeyValue", previous);
        assertEquals("updatedListKeyValue", realMap.get(listKey));
    }

    @Test
    void putCollectionAsValue() {
        Map<String, List<String>> realMap = new HashMap<>();
        TrackingMap<String, List<String>> map = new TrackingMap<>(realMap);
        List<String> firstList = Arrays.asList("a", "b");
        List<String> secondList = Collections.emptyList();
        assertNull(map.put("listValueKey", firstList));
        assertEquals(firstList, realMap.get("listValueKey"));
        List<String> previous = map.put("listValueKey", secondList);
        assertEquals(firstList, previous);
        assertEquals(secondList, realMap.get("listValueKey"));
    }

    @Test
    void putSelfReferentialEntry() {
        Map<String, String> realMap = new HashMap<>();
        TrackingMap<String, String> map = new TrackingMap<>(realMap);
        assertNull(map.put("selfKey", "selfKey"));
        assertEquals("selfKey", realMap.get("selfKey"));
        String previous = map.put("selfKey", "newSelfValue");
        assertEquals("selfKey", previous);
        assertEquals("newSelfValue", realMap.get("selfKey"));
    }

    @Test
    void putWhenInternalMapIsNullThrowsNPE() throws Exception {
        // Create a TrackingMap with a non‑null map, then force internalMap to null via reflection
        TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
        // Use reflection to nullify the private field
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        // Expect NPE when invoking put
        assertThrows(NullPointerException.class, () -> map.put("anyKey", "anyValue"), "Calling put when internalMap is null should throw NullPointerException");
    }

    @Test
    void putOnUnmodifiableWrappedMapThrowsUnsupportedOperationException() {
        Map<String, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        TrackingMap<String, String> map = new TrackingMap<>(unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> map.put("testKey", "testValue"), "put on an unmodifiable wrapped map must throw UnsupportedOperationException");
    }

    @Test
    void putNullKeyOnTreeMapThrowsNullPointerException() {
        Map<String, String> treeMap = new TreeMap<>();
        TrackingMap<String, String> map = new TrackingMap<>(treeMap);
        assertThrows(NullPointerException.class, () -> map.put(null, "someValue"), "TreeMap does not allow null keys, should throw NullPointerException");
    }

    @Test
    void putNonComparableKeyOnTreeMapThrowsClassCastException() {
        Map<Object, String> treeMap = new TreeMap<>();
        TrackingMap<Object, String> map = new TrackingMap<>(treeMap);
        Object nonComparable = new Object();
        assertThrows(ClassCastException.class, () -> map.put(nonComparable, "value"), "TreeMap requires keys to be Comparable; non‑Comparable key should cause ClassCastException");
    }

    @Test
    void putNullKeyOnConcurrentHashMapThrowsNullPointerException() {
        Map<String, String> chm = new ConcurrentHashMap<>();
        TrackingMap<String, String> map = new TrackingMap<>(chm);
        assertThrows(NullPointerException.class, () -> map.put(null, "value"), "ConcurrentHashMap does not permit null keys; should throw NullPointerException");
    }

    @Test
    void putNullValueOnConcurrentHashMapThrowsNullPointerException() {
        Map<String, String> chm = new ConcurrentHashMap<>();
        TrackingMap<String, String> map = new TrackingMap<>(chm);
        assertThrows(NullPointerException.class, () -> map.put("key", null), "ConcurrentHashMap does not permit null values; should throw NullPointerException");
    }
}
