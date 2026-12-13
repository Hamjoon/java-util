package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class DefaultConverterOptions_getCustomOption_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private DefaultConverterOptions options;

    /**
     * Simple POJO used for the custom‑object test case.
     */
    static class MyPojo {

        int id;

        String name;

        MyPojo(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof MyPojo))
                return false;
            MyPojo myPojo = (MyPojo) o;
            return id == myPojo.id && Objects.equals(name, myPojo.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name);
        }

        @Override
        public String toString() {
            return "MyPojo{id=" + id + ", name='" + name + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The class provides a public no‑arg constructor that initialises the internal map.
        options = new DefaultConverterOptions();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        options = null;
    }

    private static Stream<Arguments> additionalCases() {
        return Stream.of(Arguments.of("boolOption", true, Boolean.class), Arguments.of("listOption", Arrays.asList("alpha", "beta"), List.class), Arguments.of("customOption", new MyPojo(1, "test"), MyPojo.class), Arguments.of("numberOption", 10, Number.class), Arguments.of("", "emptyKeyValue", String.class), Arguments.of("   ", "whitespaceKey", String.class));
    }

    /**
     * Helper that inserts a custom option into the {@code DefaultConverterOptions}
     * instance via reflection. This replaces the missing {@code setCustomOption}
     * method in the production class.
     */
    private void setOption(String key, Object value) {
        try {
            Field f = DefaultConverterOptions.class.getDeclaredField("customOptions");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) f.get(options);
            if (map == null) {
                map = new ConcurrentHashMap<>();
                f.set(options, map);
            }
            map.put(key, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verify that a value stored via the public API can be retrieved with the same key.
     */
    @Test
    void getCustomOption_ReturnsStoredStringValue() {
        // given
        String key = "myString";
        String expected = "Hello, World!";
        // store using reflection‑based helper
        setOption(key, expected);
        // when
        String actual = options.getCustomOption(key);
        // then
        assertEquals(expected, actual, "The retrieved value should match the stored value.");
    }

    /**
     * Verify that a value of a different type (e.g., Integer) can be retrieved correctly.
     */
    @Test
    void getCustomOption_ReturnsStoredIntegerValue() {
        // given
        String key = "myInt";
        Integer expected = 42;
        setOption(key, expected);
        // when
        Integer actual = options.getCustomOption(key);
        // then
        assertEquals(expected, actual, "The retrieved integer should match the stored integer.");
    }

    /**
     * Verify that requesting a non‑existent key yields {@code null}.
     */
    @Test
    void getCustomOption_ReturnsNullWhenKeyIsAbsent() {
        // given
        String missingKey = "doesNotExist";
        // when
        Object result = options.getCustomOption(missingKey);
        // then
        assertNull(result, "A missing key should result in a null return value.");
    }

    @Test
    void getCustomOption_IntegerValue_CastWorks() {
        setOption("intOption", 42);
        Integer actual = options.getCustomOption("intOption");
        assertEquals(42, actual);
    }

    @Test
    void getCustomOption_MissingKey_ReturnsNull() {
        Object result = options.getCustomOption("missingOption");
        assertNull(result);
    }

    @Test
    void getCustomOption_NullKey_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> options.getCustomOption(null), "ConcurrentHashMap does not permit null keys; a NullPointerException is expected.");
    }

    @Test
    void getCustomOption_WrongGenericType_ThrowsClassCastException() {
        setOption("stringOption", "I am a String");
        assertThrows(ClassCastException.class, () -> {
            // The generic type is inferred from the target variable (Integer)
            Integer ignored = options.getCustomOption("stringOption");
        }, "Requesting Integer when a String is stored should trigger ClassCastException.");
    }

    @Test
    void getCustomOption_BooleanValue_ReturnsTrue() {
        setOption("boolOption", true);
        Boolean actual = options.getCustomOption("boolOption");
        assertTrue(actual);
    }

    @Test
    void getCustomOption_ListValue_ReturnsCorrectList() {
        List<String> expected = Arrays.asList("alpha", "beta");
        setOption("listOption", expected);
        @SuppressWarnings("unchecked")
        List<String> actual = options.getCustomOption("listOption");
        assertEquals(expected, actual);
    }

    @Test
    void getCustomOption_CustomPojo_ReturnsExactInstance() {
        MyPojo expected = new MyPojo(1, "test");
        setOption("customOption", expected);
        MyPojo actual = options.getCustomOption("customOption");
        assertSame(expected, actual, "The retrieved POJO should be the exact stored instance.");
        assertEquals(expected, actual, "Equality check should also succeed.");
    }

    @Test
    void getCustomOption_IntegerAsNumber_ReturnsAsNumber() {
        // Integer stored
        setOption("numberOption", 10);
        // request as Number
        Number actual = options.getCustomOption("numberOption");
        assertEquals(10, actual.intValue());
        assertTrue(actual instanceof Integer);
    }

    @Test
    void getCustomOption_DoubleRequestedAsInteger_ThrowsClassCastException() {
        setOption("doubleOption", 3.14);
        assertThrows(ClassCastException.class, () -> {
            Integer ignored = options.getCustomOption("doubleOption");
        }, "Requesting Integer when a Double is stored should trigger ClassCastException.");
    }

    @Test
    void getCustomOption_EmptyStringKey_ReturnsValue() {
        setOption("", "emptyKeyValue");
        String actual = options.getCustomOption("");
        assertEquals("emptyKeyValue", actual);
    }

    @Test
    void getCustomOption_WhitespaceKey_ReturnsValue() {
        String key = "   ";
        setOption(key, "whitespaceKey");
        String actual = options.getCustomOption(key);
        assertEquals("whitespaceKey", actual);
    }

    @Test
    void getCustomOption_InternalMapIsNull_ThrowsNullPointerException() throws Exception {
        // Use reflection to set the private 'customOptions' field to null.
        Field field = DefaultConverterOptions.class.getDeclaredField("customOptions");
        field.setAccessible(true);
        field.set(options, null);
        assertThrows(NullPointerException.class, () -> options.getCustomOption("anyKey"), "When internal map is null, a NullPointerException should be thrown.");
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'' expects {2}")
    @MethodSource("additionalCases")
    void getCustomOption_AdditionalParameterized(String key, Object storedValue, Class<?> expectedClass) {
        setOption(key, storedValue);
        Object retrieved = options.getCustomOption(key);
        assertNotNull(retrieved, "Retrieved value should not be null");
        assertTrue(expectedClass.isInstance(retrieved), () -> "Expected instance of " + expectedClass.getSimpleName() + " but got " + retrieved.getClass().getSimpleName());
        assertEquals(storedValue, retrieved);
    }
}
