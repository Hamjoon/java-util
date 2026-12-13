package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DefaultConverterOptions_getCustomOption_Test {

    private DefaultConverterOptions options;

    /**
     * Reflection helper to obtain the private {@code customOptions} field.
     */
    private static Field customOptionsField;

    @BeforeAll
    static void initReflection() throws NoSuchFieldException {
        // The field is private final; we make it accessible once for the whole test class.
        customOptionsField = DefaultConverterOptions.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for every test.
        options = new DefaultConverterOptions();
        // Ensure the internal map is a mutable ConcurrentHashMap.
        Map<String, Object> map = new ConcurrentHashMap<>();
//         customOptionsField.set(options, map);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        options = null;
    }

    /**
     * Utility that puts a key/value pair into the private {@code customOptions} map.
     *
     * @param key   the option name (may be {@code null})
     * @param value the value to store (may be {@code null})
     */
    private void putCustomOption(String key, Object value) throws IllegalAccessException {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) customOptionsField.get(options);
            map.put(key, value);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> existingOptionProvider() {
        return Stream.of(Arguments.of("timeout", 5000, Integer.class), Arguments.of("enabled", true, Boolean.class));
    }

//     @Test
//     void getCustomOption_ReturnsStoredValue_WhenKeyExists() {
//         // given
//         String key = "intKey";
//         Integer expected = 42;
//         // store the value via reflection helper
//         putCustomOption(key, expected);
//         // when
//         Integer actual = options.getCustomOption(key);
//         // then
//         assertEquals(expected, actual, "The retrieved custom option should match the stored value.");
//     }

    @Test
    void getCustomOption_ReturnsNull_WhenKeyDoesNotExist() {
        // given
        String missingKey = "nonExisting";
        // when
        Object result = options.getCustomOption(missingKey);
        // then
        assertNull(result, "A missing custom option should result in null.");
    }

//     @Test
//     void getCustomOption_ThrowsClassCastException_WhenReturnedTypeMismatches() {
//         // given
//         String key = "stringKey";
//         String storedValue = "hello";
//         putCustomOption(key, storedValue);
//         // when / then
//         assertThrows(ClassCastException.class, () -> {
//             // Attempt to retrieve the value as an Integer – should fail
//             Integer wrongType = options.getCustomOption(key);
//         }, "Retrieving a value with an incompatible generic type should throw ClassCastException.");
//     }

    @Test
    void getCustomOption_ReturnsNull_WhenKeyIsNullAndNoEntryPresent() {
        // Act
        Object result = options.getCustomOption(null);
        // Assert
        assertNull(result, "Null key with no mapping should return null");
    }

    @Test
    void getCustomOption_ReturnsValue_WhenRequestedAsSupertype() throws Exception {
        // Arrange
        putCustomOption("maxSize", 100);
        // Act
        Number result = options.getCustomOption("maxSize");
        // Assert
        assertEquals(100, result);
    }

    @Test
    void getCustomOption_ReturnsListInstance_WhenRequestedAsInterface() throws Exception {
        // Arrange
        List<Integer> list = Arrays.asList(1, 2, 3);
        putCustomOption("list", list);
        // Act
        List<?> result = options.getCustomOption("list");
        // Assert
        assertSame(list, result, "The exact List instance should be returned");
    }

    @Test
    void getCustomOption_ReturnsNull_WhenStoredValueIsNull() throws Exception {
        // Arrange
        putCustomOption("nullValue", null);
        // Act
        Object result = options.getCustomOption("nullValue");
        // Assert
        assertNull(result, "Stored null value should be returned as null");
    }

    @Test
    void getCustomOption_ReturnsValue_WhenNullKeyIsPresent() throws Exception {
        // Arrange
        String nullKeyValue = "nullKeyValue";
        putCustomOption(null, nullKeyValue);
        // Act
        Object result = options.getCustomOption(null);
        // Assert
        assertEquals(nullKeyValue, result);
    }

    @Test
    void getCustomOption_ReturnsValue_WhenKeyIsEmptyString() throws Exception {
        // Arrange
        String emptyKeyValue = "emptyKey";
        putCustomOption("", emptyKeyValue);
        // Act
        Object result = options.getCustomOption("");
        // Assert
        assertEquals(emptyKeyValue, result);
    }

    @Test
    void getCustomOption_ReturnsValue_WhenRequestedAsObject() throws Exception {
        // Arrange
        putCustomOption("flag", Boolean.TRUE);
        // Act
        Object result = options.getCustomOption("flag");
        // Assert
        assertTrue(result instanceof Boolean);
        assertEquals(Boolean.TRUE, result);
    }

    @Test
    void getCustomOption_ThrowsNullPointerException_WhenMapIsNull() throws Exception {
        // Simulate a broken instance where the internal map was never created.
        customOptionsField.set(options, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> options.getCustomOption("anyKey"));
    }
}