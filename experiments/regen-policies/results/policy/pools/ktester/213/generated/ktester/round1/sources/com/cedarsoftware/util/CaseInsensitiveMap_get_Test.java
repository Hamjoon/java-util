package com.cedarsoftware.util;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_get_Test {

    /**
     * Simple POJO used to verify that non‑String keys are left untouched.
     */
    private static final class Person {

        private final String name;

        Person(String name) {
            this.name = name;
        }

        // Equality based on object identity only (default), matching the test expectations.
        @Override
        public String toString() {
            return "Person{" + "name='" + name + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the cache is in its default state before each test.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5_000, LRUCache.StrategyType.THREADED));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset to defaults so that other test classes are not affected.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5_000, LRUCache.StrategyType.THREADED));
    }

    @Test
    void get_ShouldReturnValue_IgnoringStringCase() {
        // given
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("One", "Alpha");
        map.put("Two", "Beta");
        map.put("THREE", "Gamma");
        // when / then
        assertEquals("Alpha", map.get("one"));
        assertEquals("Alpha", map.get("ONE"));
        assertEquals("Alpha", map.get("OnE"));
        assertEquals("Beta", map.get("two"));
        assertEquals("Beta", map.get("TWO"));
        assertEquals("Beta", map.get("tWo"));
        assertEquals("Gamma", map.get("three"));
        assertEquals("Gamma", map.get("THREE"));
        assertEquals("Gamma", map.get("ThReE"));
    }

    @Test
    void get_ShouldTreatNonStringKeysExactlyAsUnderlyingMap() {
        // given
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        map.put(42, "Answer");
        map.put(3.14, "Pi");
        map.put(Boolean.TRUE, "Yes");
        // when / then
        assertEquals("Answer", map.get(42));
        assertEquals("Pi", map.get(3.14));
        assertEquals("Yes", map.get(Boolean.TRUE));
        // non‑String keys must not be affected by case logic
        // different type → not found
        assertNull(map.get("42"));
        // different type → not found
        assertNull(map.get("true"));
    }

    @Test
    void get_ShouldReturnNull_WhenKeyIsAbsent() {
        // given
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Existing", 1);
        // when / then
        assertNull(map.get("nonexistent"));
        // similar but not equal
        assertNull(map.get("EXISTINGX"));
    }

    @Test
    void get_ShouldHandleNullKey() {
        // given
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put(null, "nullValue");
        map.put("Key", "value");
        // when / then
        assertEquals("nullValue", map.get(null));
        // still case‑insensitive for non‑null keys
        assertEquals("value", map.get("KEY"));
    }

    @Test
    void get_ShouldReturnSameInstanceStored() {
        // given
        CaseInsensitiveMap<String, Object> map = new CaseInsensitiveMap<>();
        Object payload = new Object();
        map.put("Payload", payload);
        // when
        Object retrieved = map.get("payload");
        // then
        assertSame(payload, retrieved, "The exact stored instance should be returned");
    }

    @Test
    void get_CaseInsensitiveStringKey_LowerCaseLookup() {
        // Map contains "Hello" -> "World"
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Hello", "World");
        assertEquals("World", map.get("hello"));
        assertEquals("World", map.get("HeLLo"));
    }

    @Test
    void get_CaseInsensitiveStringKey_MixedCaseLookup() {
        // Map contains "HELLO" -> "World2"
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("HELLO", "World2");
        assertEquals("World2", map.get("HeLLo"));
    }

    @Test
    void get_NonStringIntegerKey() {
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        map.put(42, "Answer");
        // distinct instance but equals true
        map.put(new Integer(42), "Answer");
        assertEquals("Answer", map.get(42));
        assertEquals("Answer", map.get(new Integer(42)));
    }

    @Test
    void get_NonStringCustomObjectKey() {
        Person alice = new Person("Alice");
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        map.put(alice, "personValue");
        // same instance → success
        assertEquals("personValue", map.get(alice));
        // different instance with same internal data → not equal
        Person aliceCopy = new Person("Alice");
        assertNull(map.get(aliceCopy));
    }

    @Test
    void get_NullKey_StoredValueReturned() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put(null, "nullValue");
        map.put("Key", "value");
        assertEquals("nullValue", map.get(null));
        assertEquals("value", map.get("KEY"));
    }

    @Test
    void get_NullKey_NotPresentReturnsNull() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("something", "else");
        assertNull(map.get(null));
    }

    @Test
    void get_NullKey_StoredNullValueReturnsNull() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("nullValKey", null);
        assertNull(map.get("nullValKey"));
    }

    @Test
    void get_AbsentKeyReturnsNull() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Existing", 1);
        assertNull(map.get("missing"));
        assertNull(map.get("EXISTINGX"));
    }

    @Test
    void get_EmptyStringKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("", "emptyValue");
        assertEquals("emptyValue", map.get(""));
        assertNull(map.get(" "));
    }

    @Test
    void get_StringWithWhitespacePreserved() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("  spaced  ", "spacedValue");
        assertEquals("spacedValue", map.get("  spaced  "));
        assertEquals("spacedValue", map.get("  SPACED  "));
    }

    @Test
    void get_BooleanKey() {
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        map.put(Boolean.TRUE, "boolTrue");
        // distinct instance but equal
        map.put(new Boolean(true), "boolTrue");
        assertEquals("boolTrue", map.get(Boolean.TRUE));
        assertEquals("boolTrue", map.get(new Boolean(true)));
    }

    @Test
    void get_StringBuilderKey_DifferentInstanceFails() {
        StringBuilder sbKey = new StringBuilder("builder");
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        map.put(sbKey, "builderVal");
        // Different instance with same content – StringBuilder does not override equals
        assertNull(map.get(new StringBuilder("builder")));
    }

    @Test
    void get_StringBuilderKey_SameInstanceSucceeds() {
        StringBuilder sbKey = new StringBuilder("builder");
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        map.put(sbKey, "builderVal");
        assertEquals("builderVal", map.get(sbKey));
    }

    @Test
    void get_IncompatibleKeyType_ThrowsClassCastException() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("key", "value");
        // Integer is not assignable to K (String) – convertKey will attempt a cast
        assertThrows(ClassCastException.class, () -> map.get(123));
    }

    @Test
    void get_StringBuilderWhenKeyTypeIsString_ThrowsClassCastException() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("builder", "value");
        assertThrows(ClassCastException.class, () -> map.get(new StringBuilder("builder")));
    }

    @Test
    void get_NullBackingMap_ThrowsNullPointerException() throws Exception {
        // Use reflection to create an instance with a null backing map
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        Field mapField = CaseInsensitiveMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        // force null backing map
        mapField.set(map, null);
        assertThrows(NullPointerException.class, () -> map.get("anyKey"));
    }

    @Test
    void get_NullKeyOnConcurrentHashMap_ThrowsNullPointerException() {
        // Build a CaseInsensitiveMap that wraps a ConcurrentHashMap (which disallows null keys)
        Map<String, String> concurrent = new ConcurrentHashMap<>();
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(concurrent);
        map.put("present", "value");
        // ConcurrentHashMap.get(null) throws NPE
        assertThrows(NullPointerException.class, () -> map.get(null));
    }
}
