import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_get_Test {

//     private TrackingMap<String, String> trackingMap;

    private Map<String, String> backingMap;

    class CustomKey {

        final String id;

        CustomKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomKey) && Objects.equals(id, ((CustomKey) o).id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    /**
     * Simple key class used by a few tests.
     */
//     class CustomKey {

        final String id;

        CustomKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomKey) && Objects.equals(id, ((CustomKey) o).id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

//     class CustomKey {

        final String id;

        CustomKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomKey) && Objects.equals(id, ((CustomKey) o).id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    /* --------------------------------------------------------------------- */
    @BeforeEach
    void setupBeforeEach() {
        // Use the CaseInsensitiveMap that is part of the library for most tests.
        // For the test that needs a plain HashMap we will replace it inside the test method.
//         backingMap = new CaseInsensitiveMap<>();
//         trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse between tests
        trackingMap = null;
        backingMap = null;
    }

    // Not used currently but kept for future extensibility.
    static Stream<Arguments> existingKeyProvider() {
        return Stream.of(Arguments.of("alpha", "valueAlpha"));
    }

    @Test
    void getExistingKeyReturnsValueAndMarksKeyAsUsed() {
        trackingMap.put("alpha", "A");
        trackingMap.put("beta", "B");
        String result = trackingMap.get("alpha");
        assertEquals("A", result, "get should return the stored value");
        assertTrue(trackingMap.keysUsed().contains("alpha"), "keysUsed should contain the accessed key");
        assertEquals(1, trackingMap.keysUsed().size(), "Only one key should be recorded as used");
    }

    @Test
    void getNonExistentKeyReturnsNullAndStillMarksKeyAsUsed() {
        trackingMap.put("x", "X");
        trackingMap.put("y", "Y");
        String result = trackingMap.get("missing");
        assertNull(result, "get on a missing key should return null");
        assertTrue(trackingMap.keysUsed().contains("missing"), "keysUsed should contain the missing key");
        assertEquals(1, trackingMap.keysUsed().size(), "Only the missing key should be recorded");
    }

    @Test
    void getNullValueCountsAsAccess() {
        trackingMap.put("nullKey", null);
        trackingMap.put("other", "value");
        String result = trackingMap.get("nullKey");
        assertNull(result, "Value stored as null should be returned as null");
        assertTrue(trackingMap.keysUsed().contains("nullKey"), "Accessing a null value must still be recorded");
        assertEquals(1, trackingMap.keysUsed().size(), "Only one key should be recorded");
    }

    @Test
    void getIsCaseInsensitiveWhenBackingMapIsCaseInsensitive() {
        trackingMap.put("First", "value1");
        trackingMap.put("Second", "value2");
        // Access with different case variants
        assertEquals("value1", trackingMap.get("first"));
        assertEquals("value1", trackingMap.get("FIRST"));
        assertEquals("value1", trackingMap.get("FiRsT"));
        // The set of used keys should contain each distinct request (because TrackingMap stores the exact key passed)
        assertTrue(trackingMap.keysUsed().containsAll(List.of("first", "FIRST", "FiRsT")), "All case variants used for get should be recorded");
        assertEquals(3, trackingMap.keysUsed().size(), "Each distinct case variant should be recorded separately");
    }

    @Test
    void getMultipleCallsWithSameKeyAreRecordedOnlyOnce() {
        trackingMap.put("dup", "DUPLICATE");
        trackingMap.get("dup");
        trackingMap.get("dup");
        trackingMap.get("dup");
        assertTrue(trackingMap.keysUsed().contains("dup"));
        assertEquals(1, trackingMap.keysUsed().size(), "Repeated gets of the same key should not create duplicate entries in keysUsed");
    }

//     @Test
//     void getWorksWithPlainHashMapBacking() {
//         // Replace the default CaseInsensitiveMap with a plain HashMap for this test
//         backingMap = new HashMap<>();
//         trackingMap = new TrackingMap<>(backingMap);
//         trackingMap.put("plain", "plainValue");
//         assertEquals("plainValue", trackingMap.get("plain"));
//         assertTrue(trackingMap.keysUsed().contains("plain"));
//     }

    /**
     * Parameterized test for a simple existing key scenario.
     */
    @ParameterizedTest(name = "[{index}] get({0}) returns {1}")
    @CsvSource({ "'alpha', valueAlpha" })
    void getExistingKeyParameterized(String key, String expected) {
        // Setup
        trackingMap.put(key, expected);
        // Exercise
        String actual = trackingMap.get(key);
        // Verify
        assertEquals(expected, actual);
        assertTrue(trackingMap.keysUsed().contains(key));
        assertEquals(1, trackingMap.keysUsed().size());
    }

    /**
     * Parameterized test for a missing key – should return null but still be recorded.
     */
    @ParameterizedTest(name = "[{index}] get({0}) returns null")
    @CsvSource({ "'nonexistent'" })
    void getMissingKeyParameterized(String key) {
        // No entry is put into the map
        String actual = trackingMap.get(key);
        assertNull(actual);
        assertTrue(trackingMap.keysUsed().contains(key));
        assertEquals(1, trackingMap.keysUsed().size());
    }

    /**
     * Verify that a null key is accepted (when the backing map permits it) and recorded.
     */
//     @Test
//     void getNullKeyIsRecorded() {
//         // Use a plain HashMap because CaseInsensitiveMap does not allow null keys
//         backingMap = new HashMap<>();
//         trackingMap = new TrackingMap<>(backingMap);
//         trackingMap.put(null, "nullValue");
//         String result = trackingMap.get(null);
//         assertEquals("nullValue", result);
//         assertTrue(trackingMap.keysUsed().contains(null));
//         assertEquals(1, trackingMap.keysUsed().size());
//     }

    /**
     * When the map is parametrised with String keys, passing an Integer should cause a
     * {@link ClassCastException} when the key is added to {@code readKeys}.
     */
    @Test
    void getKeyOfWrongTypeThrowsClassCastException() {
        trackingMap.put("stringKey", "value");
        assertThrows(ClassCastException.class, () -> trackingMap.get(123), "Getting with a key of the wrong generic type must throw ClassCastException");
    }

    /**
     * TrackingMap with Integer keys – normal operation.
     */
//     @Test
//     void getExistingIntegerKey() {
//         TrackingMap<Integer, String> intMap = new TrackingMap<>(new HashMap<>());
//         intMap.put(42, "answer");
//         String result = intMap.get(42);
//         assertEquals("answer", result);
//         assertTrue(intMap.keysUsed().contains(42));
//         assertEquals(1, intMap.keysUsed().size());
//     }

    /**
     * After a removal, get() should return null but still record the key.
     */
    @Test
    void getAfterRemoval() {
        trackingMap.put("temp", "valueTemp");
        trackingMap.remove("temp");
        String result = trackingMap.get("temp");
        assertNull(result);
        assertTrue(trackingMap.keysUsed().contains("temp"));
        assertEquals(1, trackingMap.keysUsed().size());
    }

    /**
     * After a clear, previously existing keys are no longer present but are still recorded.
     */
    @Test
    void getAfterClear() {
        trackingMap.put("alpha", "valueAlpha");
        trackingMap.put("beta", "valueBeta");
        trackingMap.clear();
        String result = trackingMap.get("alpha");
        assertNull(result);
        assertTrue(trackingMap.keysUsed().contains("alpha"));
        assertEquals(1, trackingMap.keysUsed().size());
    }

    /**
     * Repeated calls to get() for the same key must not duplicate entries in {@code keysUsed}.
     */
    @Test
    void getSameKeyMultipleTimesIdempotent() {
        trackingMap.put("repeat", "valueRepeat");
        assertEquals("valueRepeat", trackingMap.get("repeat"));
        assertEquals("valueRepeat", trackingMap.get("repeat"));
        assertTrue(trackingMap.keysUsed().contains("repeat"));
        assertEquals(1, trackingMap.keysUsed().size(), "The key should be recorded only once despite multiple accesses");
    }

    /**
     * Custom key object with proper equals()/hashCode().
     */
//     @Test
//     void getWithCustomObjectKey() {
//         class CustomKey {
// 
//             final String id;
// 
//             CustomKey(String id) {
//                 this.id = id;
//             }
// 
//             @Override
//             public boolean equals(Object o) {
//                 return (o instanceof CustomKey) && Objects.equals(id, ((CustomKey) o).id);
//             }
// 
//             @Override
//             public int hashCode() {
//                 return Objects.hash(id);
//             }
//         }
//         TrackingMap<CustomKey, String> customMap = new TrackingMap<>(new HashMap<>());
//         CustomKey storedKey = new CustomKey("id1");
//         customMap.put(storedKey, "customValue");
//         // New instance with same logical id
//         CustomKey lookupKey = new CustomKey("id1");
//         String result = customMap.get(lookupKey);
//         assertEquals("customValue", result);
//         // The key stored in readKeys is the *instance* passed to get()
//         assertTrue(customMap.keysUsed().contains(lookupKey));
//         assertEquals(1, customMap.keysUsed().size());
//     }

    /**
     * Simulate a corrupted TrackingMap where {@code internalMap} is null.
     * Expect a {@link NullPointerException} before the key is added to {@code readKeys}.
     */
//     @Test
//     void getWithNullInternalMapThrowsNPE() throws Exception {
//         // Use reflection to set the private field to null
//         Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
//         internalMapField.setAccessible(true);
//         internalMapField.set(trackingMap, null);
//         assertThrows(NullPointerException.class, () -> trackingMap.get("anyKey"), "Calling get when internalMap is null must throw NullPointerException");
//     }

    /**
     * Simulate a corrupted TrackingMap where {@code readKeys} is null.
     * Expect a {@link NullPointerException} when trying to add the accessed key.
     */
//     @Test
//     void getWithNullReadKeysThrowsNPE() throws Exception {
//         Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
//         readKeysField.setAccessible(true);
//         readKeysField.set(trackingMap, null);
//         assertThrows(NullPointerException.class, () -> trackingMap.get("anyKey"), "Calling get when readKeys is null must throw NullPointerException");
//     }

    /**
     * Replace {@code readKeys} with an unmodifiable set – adding a key should cause
     * {@link UnsupportedOperationException}.
     */
//     @Test
//     void getWithUnmodifiableReadKeysThrowsUnsupportedOperationException() throws Exception {
//         Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
//         readKeysField.setAccessible(true);
//         Set<String> unmodifiable = Collections.unmodifiableSet(new HashSet<>());
//         readKeysField.set(trackingMap, unmodifiable);
//         assertThrows(UnsupportedOperationException.class, () -> trackingMap.get("anyKey"), "Adding to an unmodifiable readKeys set must throw UnsupportedOperationException");
//     }
}