package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.io.IOException;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapUtilities_getOrThrow_Test {

    private static Stream<Arguments> nullCheckProvider() {
        // case 1: map is null
        Throwable t1 = new IllegalArgumentException("missing");
        // case 2: throwable is null
        Map<String, String> mapWithEntry = new HashMap<>();
        mapWithEntry.put("key", "value");
        return Stream.of(Arguments.of(null, "anyKey", t1, NullPointerException.class, "Map parameter cannot be null"), Arguments.of(mapWithEntry, "key", null, NullPointerException.class, "Throwable object cannot be null"));
    }

    private static Stream<Arguments> keyPresentProvider() {
        // 1. Normal key/value
        Map<String, String> map1 = new HashMap<>();
        map1.put("presentKey", "found");
        // 2. Null key with a value
        Map<Object, String> map2 = new HashMap<>();
        map2.put(null, "nullKeyValue");
        // 3. Key with a null value
        Map<String, String> map3 = new HashMap<>();
        map3.put("nullValueKey", null);
        return Stream.of(Arguments.of(map1, "presentKey", new IllegalStateException("should not be thrown"), "found"), Arguments.of(map2, null, new IllegalArgumentException("should not be thrown"), "nullKeyValue"), Arguments.of(map3, "nullValueKey", new RuntimeException("should not be thrown"), null));
    }

    private static Stream<Arguments> keyAbsentProvider() {
        // 1. IllegalArgumentException
        Map<String, String> map1 = new HashMap<>();
        map1.put("presentKey", "presentValue");
        IllegalArgumentException iae = new IllegalArgumentException("Key not found");
        // 2. RuntimeException with null key missing
        Map<String, String> map2 = new HashMap<>();
        RuntimeException rte = new RuntimeException("null key missing");
        // 3. Checked IOException
        Map<String, Integer> map3 = new HashMap<>();
        map3.put("a", 1);
        IOException ioEx = new IOException("IO error");
        return Stream.of(Arguments.of(map1, "absentKey", iae, IllegalArgumentException.class, "Key not found"), Arguments.of(map2, null, rte, RuntimeException.class, "null key missing"), Arguments.of(map3, "b", ioEx, IOException.class, "IO error"));
    }

    @Test
    void returnsValueWhenKeyExists() {
        Map<String, Object> map = new TreeMap<>();
        map.put("foo", Boolean.TRUE);
        Object result = MapUtilities.getOrThrow(map, "foo", new RuntimeException("should not be thrown"));
        assertTrue((Boolean) result, "Expected the stored Boolean value to be returned");
    }

    @Test
    void returnsNullWhenKeyExistsWithNullValue() {
        Map<String, Object> map = new TreeMap<>();
        map.put("bar", null);
        Object result = MapUtilities.getOrThrow(map, "bar", new IllegalStateException("should not be thrown"));
        assertNull(result, "Expected null value to be returned when map contains the key with null");
    }

    @Test
    void throwsProvidedThrowableWhenKeyMissing() {
        Map<String, Object> map = new TreeMap<>();
        map.put("foo", Boolean.TRUE);
        RuntimeException thrown = new RuntimeException("key not present");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> MapUtilities.getOrThrow(map, "baz", thrown));
        assertEquals("key not present", ex.getMessage(), "Expected the supplied throwable to be re‑thrown with its original message");
    }

    @Test
    void throwsNullPointerExceptionWhenMapIsNull() {
        NullPointerException npe = assertThrows(NullPointerException.class, () -> MapUtilities.getOrThrow(null, "any", new RuntimeException("ignored")));
        assertEquals("Map parameter cannot be null", npe.getMessage(), "Expected specific NPE message for null map argument");
    }

    @Test
    void throwsNullPointerExceptionWhenThrowableIsNull() {
        Map<String, Object> map = new TreeMap<>();
        map.put("key", "value");
        NullPointerException npe = assertThrows(NullPointerException.class, () -> MapUtilities.getOrThrow(map, "key", null));
        assertEquals("Throwable object cannot be null", npe.getMessage(), "Expected specific NPE message for null throwable argument");
    }

    @ParameterizedTest(name = "[{index}] mapIsNull={0}, throwableIsNull={1}")
    @MethodSource("nullCheckProvider")
    void nullArgumentChecks(Map<?, ?> map, Object key, Throwable throwable, Class<? extends Throwable> expectedException, String expectedMessage) {
        // Act & Assert
        Throwable ex = assertThrows(expectedException, () -> MapUtilities.getOrThrow(map, key, throwable));
        assertEquals(expectedMessage, ex.getMessage(), "Exception message should match the contract");
    }

//     @ParameterizedTest(name = "[{index}] key={1}, expected={3}")
//     @MethodSource("keyPresentProvider")
//     void returnsValueWhenKeyPresent(Map<?, ?> map, Object key, Throwable throwable, Object expectedResult) throws Exception {
//         // Act
//         Object result = MapUtilities.getOrThrow(map, key, throwable);
//         // Assert
//         assertEquals(expectedResult, result, "Method should return the value associated with the present key");
//     }

    @ParameterizedTest(name = "[{index}] key={1}, throwable={2}")
    @MethodSource("keyAbsentProvider")
    void throwsProvidedThrowableWhenKeyAbsent(Map<?, ?> map, Object key, Throwable throwable, Class<? extends Throwable> expectedException, String expectedMessage) {
        // Act & Assert
        Throwable ex = assertThrows(expectedException, () -> MapUtilities.getOrThrow(map, key, throwable));
        assertEquals(expectedMessage, ex.getMessage(), "The supplied throwable must be re‑thrown unchanged");
    }
}