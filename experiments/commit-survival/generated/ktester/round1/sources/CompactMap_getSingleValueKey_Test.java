package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CompactMap_getSingleValueKey_Test {

    private TestCompactMap map;

    /**
     * Simple concrete subclass that makes {@code getSingleValueKey()} public.
     */
    private static class TestCompactMap extends CompactMap<String, Integer> {

        @Override
        public String getSingleValueKey() {
            // The original implementation already returns the literal "key",
            // but we expose it publicly so the test can call it.
            return super.getSingleValueKey();
        }
        // The abstract methods of CompactMap are already implemented in the library,
        // so we do not need to override anything else for these tests.
    }

    /**
     * Concrete subclass for {@code Object} generic parameters.
     */
    private static class ObjectCompactMap extends CompactMap<Object, Object> {

        @Override
        public Object getSingleValueKey() {
            return super.getSingleValueKey();
        }
    }

    /**
     * Concrete subclass for {@code Integer} generic key (used to provoke a ClassCastException).
     */
    private static class IntegerCompactMap extends CompactMap<Integer, Object> {

        @Override
        public Integer getSingleValueKey() {
            // The cast will succeed at compile time but fail at runtime when the caller expects an Integer.
            return super.getSingleValueKey();
        }
    }

    /**
     * Concrete subclass for a custom key type (used to provoke a ClassCastException).
     */
    private static class MyKeyCompactMap extends CompactMap<MyKey, Object> {

        @Override
        public MyKey getSingleValueKey() {
            return super.getSingleValueKey();
        }
    }

    /**
     * Simple custom key class for the custom‑type test case.
     */
    private static class MyKey {
        // No members needed – the class exists solely for type checking.
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestCompactMap();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to ensure isolation between tests.
        map.clear();
    }

    @Test
    void getSingleValueKey_returnsExpectedLiteral() {
        // The contract of CompactMap states that the default implementation returns "key".
        assertEquals("key", map.getSingleValueKey(), "The default getSingleValueKey() should return the literal \"key\".");
    }

    @Test
    void put_WithSingleValueKeyStoresOnlyValue() {
        // Arrange
        // should be "key"
        String key = map.getSingleValueKey();
        Integer value = 42;
        // Act
        map.put(key, value);
        // Assert
        assertEquals(1, map.size(), "Map size should be 1 after inserting the single-value key.");
        assertTrue(map.containsKey(key), "Map must report containing the single-value key.");
        assertEquals(value, map.get(key), "Retrieving the value with the single-value key should return the stored value.");
        // When the key matches the single-value key, the internal representation does not store the key.
        // The public API should still behave as a normal map, which we verify above.
    }

    @Test
    void put_WithDifferentKeyStoresKeyAndValue() {
        // Arrange
        String key = "differentKey";
        Integer value = 7;
        // Act
        map.put(key, value);
        // Assert
        assertEquals(1, map.size(), "Map size should be 1 after inserting a non‑single‑value key.");
        assertTrue(map.containsKey(key), "Map must report containing the inserted key.");
        assertEquals(value, map.get(key), "Retrieving the value with the inserted key should return the stored value.");
        // Verify that the key returned by getSingleValueKey() is *not* used for this entry.
        assertNull(map.get(map.getSingleValueKey()), "The single‑value key should not map to any value when a different key is used.");
    }

    @Test
    void put_OverwriteExistingSingleValueKey() {
        // Arrange
        // "key"
        String key = map.getSingleValueKey();
        Integer first = 1;
        Integer second = 2;
        map.put(key, first);
        // Act
        Integer previous = map.put(key, second);
        // Assert
        assertEquals(first, previous, "The previous value should be returned on overwrite.");
        assertEquals(1, map.size(), "Size must remain 1 after overwriting the single‑value entry.");
        assertEquals(second, map.get(key), "The new value should replace the old one.");
    }

    /**
     * Verify that when the map is typed as {@code CompactMap<String, Object>},
     * the returned key is the literal string {@code "key"}.
     */
    @Test
    void getSingleValueKey_successfulCastToString() {
        // inherits <String, Integer> but we treat as <String, Object>
        TestCompactMap stringMap = new TestCompactMap();
        // compile‑time type is String
        String result = stringMap.getSingleValueKey();
        assertEquals("key", result, "Expected literal \"key\" for String generic type.");
    }

    /**
     * Verify that when the map is typed as {@code CompactMap<Object, Object>},
     * the returned key is the literal string {@code "key"} (as an {@code Object}).
     */
    @Test
    void getSingleValueKey_successfulCastToObject() {
        ObjectCompactMap objectMap = new ObjectCompactMap();
        // compile‑time type is Object
        Object result = objectMap.getSingleValueKey();
        assertEquals("key", result, "Raw Object generic should still yield the literal \"key\".");
    }

    /**
     * Verify that casting the returned key to {@code Integer} throws a {@code ClassCastException}.
     */
    @Test
    void getSingleValueKey_classCastExceptionWhenCastToInteger() {
        IntegerCompactMap intMap = new IntegerCompactMap();
        // The method itself returns a String; the exception occurs when the caller expects an Integer.
        assertThrows(ClassCastException.class, () -> {
            // Force a cast to Integer at runtime.
            Integer value = (Integer) intMap.getSingleValueKey();
        }, "Casting the returned String to Integer should throw ClassCastException.");
    }

    /**
     * Verify that casting the returned key to a custom type {@code MyKey} throws a {@code ClassCastException}.
     */
    @Test
    void getSingleValueKey_classCastExceptionWhenCastToCustomType() {
        MyKeyCompactMap customMap = new MyKeyCompactMap();
        assertThrows(ClassCastException.class, () -> {
            MyKey key = (MyKey) customMap.getSingleValueKey();
        }, "Casting the returned String to a custom type should throw ClassCastException.");
    }

    /**
     * Verify that using the raw type (no generic parameters) still returns the literal string {@code "key"}.
     */
    @Test
    void getSingleValueKey_rawTypeUsageReturnsString() {
        // Use the existing concrete subclass but reference it via a raw type.
        // raw reference
        CompactMap rawMap = new TestCompactMap();
        // The public wrapper returns a String, which is assignable to Object.
        Object result = ((TestCompactMap) rawMap).getSingleValueKey();
        assertEquals("key", result, "Raw type should return the literal \"key\" as an Object.");
    }
}