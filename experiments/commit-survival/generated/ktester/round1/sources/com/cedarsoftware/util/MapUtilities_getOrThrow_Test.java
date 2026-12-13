package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class MapUtilities_getOrThrow_Test {

    /**
     * A reusable map for the positive test cases.
     */
    private Map<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh map before each test to avoid cross‑test contamination.
        map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to release references; not strictly necessary but keeps the pattern clean.
        if (map != null) {
            map.clear();
        }
    }

    @Test
    void getOrThrow_returnsValueWhenKeyExists() throws Exception {
        // given
        String key = "one";
        IllegalArgumentException throwable = new IllegalArgumentException("should not be thrown");
        // when
        Object result = MapUtilities.getOrThrow(map, key, throwable);
        // then
        assertEquals(1, result);
    }

    @Test
    void getOrThrow_throwsProvidedThrowableWhenKeyMissing() {
        // given
        String missingKey = "three";
        IllegalStateException expected = new IllegalStateException("key not found");
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> MapUtilities.getOrThrow(map, missingKey, expected));
        assertSame(expected, thrown);
    }

    @Test
    void getOrThrow_throwsNPEWhenMapIsNull() {
        // given
        Map<?, ?> nullMap = null;
        IllegalArgumentException throwable = new IllegalArgumentException("won't be used");
        // when / then
        NullPointerException npe = assertThrows(NullPointerException.class, () -> MapUtilities.getOrThrow(nullMap, "anyKey", throwable));
        assertEquals("Map parameter cannot be null", npe.getMessage());
    }

    @Test
    void getOrThrow_throwsNPEWhenThrowableIsNull() {
        // given
        IllegalArgumentException nullThrowable = null;
        // when / then
        NullPointerException npe = assertThrows(NullPointerException.class, () -> MapUtilities.getOrThrow(map, "anyKey", nullThrowable));
        assertEquals("Throwable object cannot be null", npe.getMessage());
    }

    @Test
    void getOrThrow_keyPresentWithNullValueReturnsNull() {
        // given a map that contains a key whose associated value is null
        Map<String, String> localMap = new HashMap<>();
        localMap.put("nullVal", null);
        IllegalArgumentException throwable = new IllegalArgumentException("should not be thrown");
        // when
        Object result = MapUtilities.getOrThrow(localMap, "nullVal", throwable);
        // then
        assertNull(result, "Method should return null when the stored value is null");
    }

    @Test
    void getOrThrow_nullKeyPresentInMapReturnsValue() {
        // given a map with a null key
        Map<Object, String> localMap = new HashMap<>();
        localMap.put(null, "nullKeyValue");
        IllegalStateException throwable = new IllegalStateException("should not be thrown");
        // when
        Object result = MapUtilities.getOrThrow(localMap, null, throwable);
        // then
        assertEquals("nullKeyValue", result);
    }

    @Test
    void getOrThrow_mapContainsNullKeyButSuppliedKeyIsNonNull_throwsProvidedThrowable() {
        // given a map that only has a null key
        Map<Object, String> localMap = new HashMap<>();
        localMap.put(null, "value");
        IllegalStateException expected = new IllegalStateException("not found");
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> MapUtilities.getOrThrow(localMap, "someKey", expected));
        assertSame(expected, thrown);
    }

    @Test
    void getOrThrow_emptyMapThrowsProvidedThrowable() {
        // given an immutable empty map
        Map<String, Integer> emptyMap = Collections.emptyMap();
        NoSuchElementException expected = new NoSuchElementException("empty");
        // when / then
        NoSuchElementException thrown = assertThrows(NoSuchElementException.class, () -> MapUtilities.getOrThrow(emptyMap, "any", expected));
        assertSame(expected, thrown);
    }

    @Test
    void getOrThrow_customCheckedExceptionIsPropagated() {
        // given a map that does not contain the key
        Map<String, Integer> localMap = Map.of("x", 1);
        IOException expected = new IOException("IO missing");
        // when / then
        IOException thrown = assertThrows(IOException.class, () -> MapUtilities.getOrThrow(localMap, "y", expected));
        assertSame(expected, thrown);
    }

    @Test
    void getOrThrow_nullKeyWithTreeMapThrowsNullPointerException() {
        // given a TreeMap that does not allow null keys
        TreeMap<Integer, String> treeMap = new TreeMap<>();
        treeMap.put(1, "one");
        IllegalArgumentException throwable = new IllegalArgumentException("missing");
        // when / then
        NullPointerException npe = assertThrows(NullPointerException.class, () -> MapUtilities.getOrThrow(treeMap, null, throwable));
        // TreeMap's own NPE message may vary; we only assert the type.
        assertNotNull(npe.getMessage());
    }

    @Test
    void getOrThrow_incompatibleKeyTypeWithTreeMapThrowsClassCastException() {
        // given a TreeMap<Integer, String>
        TreeMap<Integer, String> treeMap = new TreeMap<>();
        treeMap.put(1, "one");
        IllegalStateException throwable = new IllegalStateException("missing");
        // when / then
        ClassCastException cce = assertThrows(ClassCastException.class, () -> MapUtilities.getOrThrow(treeMap, "stringKey", throwable));
        assertNotNull(cce.getMessage());
    }
}
