package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DefaultConverterOptions_getCustomOption_Test {

    private DefaultConverterOptions options;

    @BeforeEach
    void setupBeforeEach() {
        // The class under test has a no‑arg constructor that initializes its
        // internal maps, so we can safely create a fresh instance for each test.
        options = new DefaultConverterOptions();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup is necessary.
        options = null;
    }

    /**
     * Replaces the private {@code customOptions} field of {@code options}
     * with the supplied map using reflection.
     */
    private void injectCustomOptions(Map<String, Object> map) throws Exception {
        Field f = DefaultConverterOptions.class.getDeclaredField("customOptions");
        f.setAccessible(true);
        f.set(options, map);
    }

    private static Stream<Arguments> existingKeyProvider() {
        return Stream.of(Arguments.of("answer", 42, Integer.class, "The map contains an entry with key \"answer\" and Integer value 42."), Arguments.of("greeting", "hello", String.class, "The map contains a String value for key \"greeting\"."));
    }

    @Test
    @DisplayName("getCustomOption returns null when the option has not been set")
    void getCustomOption_ReturnsNull_WhenOptionMissing() {
        // Given: a freshly created DefaultConverterOptions with no custom options
        // (setup is performed in @BeforeEach)
        // When: we request a custom option that does not exist
        String missingKey = "nonExistentOption";
        Object result = options.getCustomOption(missingKey);
        // Then: the result should be null
        assertNull(result, "Expected null for a missing custom option");
    }

    @Test
    @DisplayName("getCustomOption preserves generic type without throwing ClassCastException")
    void getCustomOption_GenericsWorkWithoutException() {
        // Given: a key that is not present (the method will return null)
        String key = "anyKey";
        // When / Then: requesting the option with different generic types should
        // simply return null and not cause a ClassCastException.
        Integer intResult = options.getCustomOption(key);
        String strResult = options.getCustomOption(key);
        Boolean boolResult = options.getCustomOption(key);
        assertAll(() -> assertNull(intResult, "Expected null when requesting Integer"), () -> assertNull(strResult, "Expected null when requesting String"), () -> assertNull(boolResult, "Expected null when requesting Boolean"));
    }

    @ParameterizedTest(name = "[{index}] key={0}, expected={2}")
    @MethodSource("existingKeyProvider")
    @DisplayName("Existing key returns the stored value (generic cast works)")
    void getCustomOption_ReturnsStoredValue(String key, Object storedValue, Class<?> expectedType, String description) throws Exception {
        // Arrange: inject a map containing the desired entry
        Map<String, Object> map = new ConcurrentHashMap<>();
        map.put(key, storedValue);
        injectCustomOptions(map);
        // Act: retrieve the value using the generic method
        Object result = options.getCustomOption(key);
        // Assert: the returned object matches the stored one and is of the expected type
        assertAll(() -> assertNotNull(result, "Result should not be null"), () -> assertEquals(storedValue, result, "Returned value should equal the stored value"), () -> assertTrue(expectedType.isInstance(result), () -> "Returned value should be an instance of " + expectedType.getSimpleName()));
    }

    @Test
    @DisplayName("Missing key returns null (explicit test)")
    void getCustomOption_MissingKeyReturnsNull() {
        // No entry is added to the map.
        String key = "unknown";
        Object result = options.getCustomOption(key);
        assertNull(result, "Expected null for a key that is not present");
    }

    @Test
    @DisplayName("Null key throws NullPointerException")
    void getCustomOption_NullKey_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> options.getCustomOption(null), "ConcurrentHashMap.get(null) should throw NullPointerException");
    }

    @Test
    @DisplayName("Type mismatch causes ClassCastException")
    void getCustomOption_TypeMismatch_ThrowsClassCastException() throws Exception {
        // Arrange: store an Integer under key "answer"
        Map<String, Object> map = new ConcurrentHashMap<>();
        map.put("answer", 42);
        injectCustomOptions(map);
        // Act & Assert: requesting it as a String should fail at runtime
        assertThrows(ClassCastException.class, () -> {
            // The unchecked cast inside getCustomOption will attempt to cast Integer to String
            String result = options.getCustomOption("answer");
            // The line above should already throw; the next line is just to silence compiler warnings.
            System.out.println(result);
        }, "Requesting an Integer as a String should throw ClassCastException");
    }

    @Test
    @DisplayName("Subclass value can be retrieved as its superclass")
    void getCustomOption_SubclassToSuperclassCastWorks() throws Exception {
        // Arrange: store an ArrayList<String> under key "list"
        List<String> original = new ArrayList<>(Arrays.asList("a", "b"));
        Map<String, Object> map = new ConcurrentHashMap<>();
        map.put("list", original);
        injectCustomOptions(map);
        // Act: request the value as a List (superclass of ArrayList)
        List<?> retrieved = options.getCustomOption("list");
        // Assert: the same instance is returned and the contents match
        assertAll(() -> assertNotNull(retrieved, "Retrieved list should not be null"), () -> assertSame(original, retrieved, "The retrieved list should be the same instance stored"), () -> assertEquals(original, retrieved, "The retrieved list should contain the same elements"));
    }

    @Test
    @DisplayName("Empty map returns null for any key")
    void getCustomOption_EmptyMapReturnsNull() {
        // The options instance already contains an empty map (created by the constructor)
        String anyKey = "anyKey";
        Object result = options.getCustomOption(anyKey);
        assertNull(result, "Expected null when the internal map is empty");
    }

    @Test
    @DisplayName("Null internal map throws NullPointerException")
    void getCustomOption_NullInternalMap_ThrowsNPE() throws Exception {
        // Arrange: replace the internal map with null via reflection
        injectCustomOptions(null);
        // Act & Assert: any call to getCustomOption should now throw NPE
        assertThrows(NullPointerException.class, () -> options.getCustomOption("anyKey"), "Calling getCustomOption when internal map is null should throw NullPointerException");
    }
}