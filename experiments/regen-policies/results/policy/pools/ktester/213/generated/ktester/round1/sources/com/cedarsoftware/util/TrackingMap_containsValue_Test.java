import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TrackingMap_containsValue_Test {

//     private TrackingMap<String, String> trackingMap;

    private Map<String, String> backingMap;

    /**
     * Helper class used to test ClassCastException propagation.
     */
    class IncompatibleObject {
    }

    /**
     * Simple POJO whose equality is based on the {@code state} field.
     */
    private static final class CustomObject {

        private final String state;

        CustomObject(String state) {
            this.state = state;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomObject))
                return false;
            CustomObject that = (CustomObject) o;
            return Objects.equals(state, that.state);
        }

        @Override
        public int hashCode() {
            return Objects.hash(state);
        }

        @Override
        public String toString() {
            return "CustomObject{state='" + state + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a plain HashMap as the underlying map – it satisfies the constructor contract
        backingMap = new HashMap<>();
//         trackingMap = new TrackingMap<>(backingMap);
        // Populate with deterministic data for the default tests
        trackingMap.put("first", "value1");
        trackingMap.put("second", "value2");
    }

    @AfterEach
    void teardownAfterEach() {
        trackingMap = null;
        backingMap = null;
    }

//     private static Stream<Arguments> emptyMapScenarios() {
//         // Arrange: make the map truly empty
//         trackingMap.clear();
//         // Act & Assert
//         assertEquals(expected, trackingMap.containsValue(value), "Empty map should return " + expected + " for value: " + value);
//     }

//     private static Stream<Arguments> nonEmptyMapScenarios() {
//         // Arrange: start from a clean map and populate according to the case
//         trackingMap.clear();
//         switch(description) {
//             case "single entry present":
//                 trackingMap.put("key1", "value1");
//                 break;
//             case "single entry missing":
//                 trackingMap.put("key1", "value1");
//                 break;
//             case "null value entry":
//                 trackingMap.put("key1", null);
//                 break;
//             case "duplicate values":
//                 trackingMap.put("k1", "shared");
//                 trackingMap.put("k2", "shared");
//                 break;
//             case "remove then check":
//                 trackingMap.put("key1", "toBeRemoved");
//                 trackingMap.remove("key1");
//                 break;
//             case "putAll from external map":
//                 Map<String, Object> external = new HashMap<>();
//                 external.put("extKey", "fromPutAll");
//                 // raw type cast is safe for the test purpose
//                 trackingMap.putAll((Map) external);
//                 break;
//             case "custom object equality":
//                 CustomObject obj = new CustomObject("A");
//                 trackingMap.put("cKey", obj);
//                 break;
//             default:
//                 // No additional setup required
//                 break;
//         }
//         // Act
//         boolean actual = trackingMap.containsValue(value);
//         // Assert
//         assertEquals(expected, actual, description);
//     }

//     private static Stream<Arguments> boundaryScenarios() {
//         // Ensure map is empty for these boundary checks
//         trackingMap.clear();
//         assertEquals(expected, trackingMap.containsValue(value), "Boundary test failed for value: " + value);
//     }

    @Test
    void containsValueReturnsTrueWhenValueExists() {
        assertTrue(trackingMap.containsValue("value1"), "containsValue should return true for a value that is present in the map");
    }

    @Test
    void containsValueReturnsFalseWhenValueDoesNotExist() {
        assertFalse(trackingMap.containsValue("non‑existent"), "containsValue should return false for a value that is not present in the map");
    }

    @Test
    void containsValueDoesNotCountAsKeyUsage() {
        // Act: call containsValue – this should *not* mark any key as used
        boolean result = trackingMap.containsValue("value1");
        assertTrue(result, "Pre‑condition: value must be found");
        // Expunge unused entries; because no key was accessed via get/containsKey,
        // both entries should be removed.
        trackingMap.expungeUnused();
        assertEquals(0, trackingMap.size(), "After expungeUnused, the map should be empty because containsValue does not count as usage");
        assertTrue(trackingMap.isEmpty(), "Map should report empty after expungeUnused");
        assertTrue(trackingMap.keysUsed().isEmpty(), "keysUsed collection must remain empty after a containsValue call");
    }

    @ParameterizedTest(name = "{index}: value={0} → expected={1}")
    @MethodSource("emptyMapScenarios")
    void emptyMapScenarios(Object value, boolean expected) {
        // Arrange: make the map truly empty
        trackingMap.clear();
        // Act & Assert
        assertEquals(expected, trackingMap.containsValue(value), (("Empty map should return " + expected) + " for value: ") + value);
    }

    @ParameterizedTest(name = "{index}: description={2}")
    @MethodSource("nonEmptyMapScenarios")
    void nonEmptyMapScenarios(Object value, boolean expected, String description) {
        // Arrange: start from a clean map and populate according to the case
        trackingMap.clear();
        // case‑specific setup
        switch(description) {
            case "single entry present":
                trackingMap.put("key1", "value1");
                break;
            case "single entry missing":
                trackingMap.put("key1", "value1");
                break;
            case "null value entry":
                trackingMap.put("key1", null);
                break;
            case "duplicate values":
                trackingMap.put("k1", "shared");
                trackingMap.put("k2", "shared");
                break;
            case "remove then check":
                trackingMap.put("key1", "toBeRemoved");
                trackingMap.remove("key1");
                break;
            case "putAll from external map":
                Map<String, Object> external = new HashMap<>();
                external.put("extKey", "fromPutAll");
                trackingMap.putAll(external);
                break;
            case "custom object equality":
                CustomObject obj = new CustomObject("A");
                trackingMap.put("cKey", obj);
                break;
            default:
                // No additional setup required
                break;
        }
        // Act
        boolean actual = trackingMap.containsValue(value);
        // Assert
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: value={0} → expected={1}")
    @MethodSource("boundaryScenarios")
    void boundaryScenarios(Object value, boolean expected) {
        // Ensure map is empty for these boundary checks
        trackingMap.clear();
        assertEquals(expected, trackingMap.containsValue(value), "Boundary test failed for value: " + value);
    }

//     @Test
//     void containsValueThrowsWhenInternalMapIsNull() throws Exception {
//         // Use reflection to set the private final field to null
//         Field field = TrackingMap.class.getDeclaredField("internalMap");
//         field.setAccessible(true);
//         field.set(trackingMap, null);
//         assertThrows(NullPointerException.class, () -> trackingMap.containsValue("anyValue"), "When internalMap is null a NullPointerException should be thrown");
//     }

    @Test
    void containsValuePropagatesUnsupportedOperationException() {
        @SuppressWarnings("unchecked")
        Map<String, Object> mockMap = mock(Map.class);
        when(mockMap.containsValue(any())).thenThrow(new UnsupportedOperationException("not supported"));
        trackingMap.setWrappedMap(mockMap);
        assertThrows(UnsupportedOperationException.class, () -> trackingMap.containsValue("unsupported"), "UnsupportedOperationException must be propagated");
    }

    @Test
    void containsValuePropagatesIllegalStateException() {
        @SuppressWarnings("unchecked")
        Map<String, Object> mockMap = mock(Map.class);
        when(mockMap.containsValue(any())).thenThrow(new IllegalStateException("illegal state"));
        trackingMap.setWrappedMap(mockMap);
        assertThrows(IllegalStateException.class, () -> trackingMap.containsValue(123), "IllegalStateException must be propagated unchanged");
    }

    @Test
    void containsValuePropagatesClassCastException() {
        @SuppressWarnings("unchecked")
        Map<String, Object> mockMap = mock(Map.class);
        when(mockMap.containsValue(any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            // Simulate a cast to String – will fail for IncompatibleObject
            String s = (String) arg;
            return false;
        });
        trackingMap.setWrappedMap(mockMap);
        // Use the outer IncompatibleObject class
        assertThrows(ClassCastException.class, () -> trackingMap.containsValue(new IncompatibleObject()), "ClassCastException must be allowed to bubble up");
    }
}