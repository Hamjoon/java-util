package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_unmaskNullKey_Test {

    private TestMap map;

    private StringMap stringMap;

    /**
     * Concrete test implementation that simply exposes the protected method.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }

        /**
         * Public wrapper used only for testing the protected behaviour.
         */
        String unmaskKey(Object key) {
            return super.unmaskNullKey(key);
        }
    }

    /**
     * Concrete test implementation for a {@code <String,String>} map.
     */
    private static class StringMap extends AbstractConcurrentNullSafeMap<String, String> {

        StringMap() {
            super(new ConcurrentHashMap<>());
        }

        /**
         * Public wrapper used only for testing the protected behaviour.
         */
        String unmaskKey(Object key) {
            return super.unmaskNullKey(key);
        }
    }

    /**
     * Concrete test implementation for a generic {@code <K,V>} map.
     * Allows us to create maps with different key types for the additional test group.
     */
    private static class GenericMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        GenericMap() {
            super(new ConcurrentHashMap<>());
        }

        /**
         * Exposes the protected {@code unmaskNullKey} method while also performing a runtime
         * type‑check on the returned key. This mirrors the behaviour of a concrete
         * {@code AbstractConcurrentNullSafeMap<K,V>} where a mismatched key type would result
         * in a {@code ClassCastException}.
         */
        @SuppressWarnings("unchecked")
        K unmaskKey(Object key) {
            Object unmasked = super.unmaskNullKey(key);
            // Determine the concrete key type (K) via reflection.
            Type type = ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
            if (type instanceof Class) {
                Class<?> expected = (Class<?>) type;
                if (unmasked != null && !expected.isInstance(unmasked)) {
                    throw new ClassCastException("Key type mismatch: expected " + expected.getName() + " but got " + unmasked.getClass().getName());
                }
            }
            return (K) unmasked;
        }
    }

    /* --------------------------------------------------------------------- *
     * Helper class to describe expected outcomes in a type‑safe way.
     * --------------------------------------------------------------------- */
    private static final class ExpectedResult {

        private final Object value;

        private final Class<? extends Throwable> exceptionClass;

        private final boolean isException;

        private final boolean isNull;

        private ExpectedResult(Object value, Class<? extends Throwable> exceptionClass, boolean isException, boolean isNull) {
            this.value = value;
            this.exceptionClass = exceptionClass;
            this.isException = isException;
            this.isNull = isNull;
        }

        static ExpectedResult ofValue(Object value) {
            return new ExpectedResult(value, null, false, false);
        }

        static ExpectedResult ofNull() {
            return new ExpectedResult(null, null, false, true);
        }

        static ExpectedResult ofException(Class<? extends Throwable> exClass) {
            return new ExpectedResult(null, exClass, true, false);
        }

        boolean isException() {
            return isException;
        }

        Class<? extends Throwable> getExceptionClass() {
            return exceptionClass;
        }

        boolean isNull() {
            return isNull;
        }

        Object getValue() {
            return value;
        }
    }

    /* --------------------------------------------------------------------- *
     * Simple custom key class used in one of the additional scenarios.
     * --------------------------------------------------------------------- */
    private static final class MyKey {

        private final String name;

        MyKey(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof MyKey) && ((MyKey) o).name.equals(this.name);
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }

        @Override
        public String toString() {
            return "MyKey{" + "name='" + name + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh map instances for each test to avoid cross‑test contamination.
        map = new TestMap();
        stringMap = new StringMap();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no lingering state.
        map = null;
        stringMap = null;
    }

    /**
     * Provides arguments for the main {@code unmaskNullKey} group.
     *
     * Each {@code Arguments} consists of:
     *   - the key object to pass,
     *   - a description (used only for readability),
     *   - a {@code ExpectedResult} wrapper describing the expected outcome.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> unmaskNullKeyProvider() {
        return Stream.of(// 1. Sentinel NULL_KEY → null
        org.junit.jupiter.params.provider.Arguments.of(AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY, "Sentinel NULL_KEY should unmask to null", ExpectedResult.ofNull()), // 2. Regular string key → same string
        org.junit.jupiter.params.provider.Arguments.of("alpha", "Regular non‑null String key should be returned unchanged", ExpectedResult.ofValue("alpha")), // 3. Actual null reference → null
        org.junit.jupiter.params.provider.Arguments.of(null, "Explicit null argument should result in null", ExpectedResult.ofNull()), // 4. Incompatible type (Integer) → ClassCastException
        org.junit.jupiter.params.provider.Arguments.of(123, "Integer key on a String‑typed map should cause ClassCastException", ExpectedResult.ofException(ClassCastException.class)), // 5. Different sentinel (NULL_VALUE) → ClassCastException
        org.junit.jupiter.params.provider.Arguments.of(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, "NULL_VALUE sentinel is not a key sentinel and should cause ClassCastException", ExpectedResult.ofException(ClassCastException.class)));
    }

    /**
     * Provides arguments for the additional test group where the map's generic type varies.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> unmaskNullKeyAdditionalProvider() {
        return Stream.of(// Integer map – key is Integer
        org.junit.jupiter.params.provider.Arguments.of(new GenericMap<Integer, Integer>(), Integer.valueOf(42), "Integer key should be returned unchanged for Integer‑typed map", ExpectedResult.ofValue(Integer.valueOf(42))), // Number map – key is Long (Number is a super type of Long)
        org.junit.jupiter.params.provider.Arguments.of(new GenericMap<Number, String>(), Long.valueOf(123456789L), "Long key should be returned unchanged for Number‑typed map", ExpectedResult.ofValue(Long.valueOf(123456789L))), // Custom class map – key is MyKey instance
        org.junit.jupiter.params.provider.Arguments.of(new GenericMap<MyKey, String>(), new MyKey("test"), "Custom MyKey instance should be returned unchanged", ExpectedResult.ofValue(new MyKey("test"))), // String map – Double causes ClassCastException
        org.junit.jupiter.params.provider.Arguments.of(new GenericMap<String, String>(), Double.valueOf(3.14), "Double key on a String‑typed map should cause ClassCastException", ExpectedResult.ofException(ClassCastException.class)), // Object map – null argument returns null
        org.junit.jupiter.params.provider.Arguments.of(new GenericMap<Object, String>(), null, "Null argument on an Object‑typed map should return null", ExpectedResult.ofNull()));
    }

    @Test
    @DisplayName("unmaskNullKey returns null when the sentinel NULL_KEY is supplied")
    void unmaskNullKeyReturnsNullForSentinel() {
        // GIVEN
        Object sentinel = AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY;
        // WHEN
        String result = stringMap.unmaskKey(sentinel);
        // THEN
        assertNull(result, "The unmasked key should be null when the sentinel is used");
    }

    @Test
    @DisplayName("unmaskNullKey returns the original key when it is not the sentinel")
    void unmaskNullKeyReturnsOriginalWhenNotSentinel() {
        // GIVEN
        String originalKey = "realKey";
        // WHEN
        String result = stringMap.unmaskKey(originalKey);
        // THEN
        assertEquals(originalKey, result, "The unmasked key should be the original key when it is not the sentinel");
    }

    @Test
    @DisplayName("unmaskNullKey gracefully handles a null argument")
    void unmaskNullKeyHandlesNullArgument() {
        // GIVEN
        Object nullKey = null;
        // WHEN
        String result = stringMap.unmaskKey(nullKey);
        // THEN
        assertNull(result, "Passing a null argument should result in a null return value");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("unmaskNullKeyProvider")
    @DisplayName("unmaskNullKey JSON‑driven scenarios")
    void unmaskNullKeyJsonScenarios(Object key, String description, ExpectedResult expected) {
        // WHEN / THEN
        if (expected.isException()) {
            assertThrows(expected.getExceptionClass(), () -> stringMap.unmaskKey(key), description);
        } else if (expected.isNull()) {
            assertNull(stringMap.unmaskKey(key), description);
        } else {
            assertEquals(expected.getValue(), stringMap.unmaskKey(key), description);
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unmaskNullKeyAdditionalProvider")
    @DisplayName("unmaskNullKey additional generic‑type scenarios")
    @SuppressWarnings("unchecked")
    void unmaskNullKeyAdditionalScenarios(GenericMap<?, ?> mapInstance, Object key, String description, ExpectedResult expected) {
        // No raw cast – we invoke the method on the actual generic instance.
        // The GenericMap implementation performs a runtime type‑check and will throw
        // ClassCastException when the key type does not match the map's generic key type.
        if (expected.isException()) {
            assertThrows(expected.getExceptionClass(), () -> ((GenericMap<Object, Object>) mapInstance).unmaskKey(key), description);
        } else if (expected.isNull()) {
            assertNull(((GenericMap<Object, Object>) mapInstance).unmaskKey(key), description);
        } else {
            assertEquals(expected.getValue(), ((GenericMap<Object, Object>) mapInstance).unmaskKey(key), description);
        }
    }
}
