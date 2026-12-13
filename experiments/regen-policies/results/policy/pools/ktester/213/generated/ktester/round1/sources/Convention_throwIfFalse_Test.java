package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.assertj.core.api.Assertions.*;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Convention_throwIfFalse_Test {

    /**
     * Supplies the test matrix for {@code throwIfFalse}.
     */
    private static Stream<Arguments> throwIfFalseProvider() {
        return Stream.of(// logic = true → no exception, regardless of message
        Arguments.of(true, "any message", null, null), Arguments.of(true, null, null, null), Arguments.of(true, "", null, null), // logic = false → IllegalArgumentException with the supplied message (may be null or empty)
        Arguments.of(false, "Invalid argument", IllegalArgumentException.class, "Invalid argument"), Arguments.of(false, null, IllegalArgumentException.class, null), Arguments.of(false, "", IllegalArgumentException.class, ""));
    }

    @Test
    void testThrowIfFalse_whenFalse() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfFalse(false, "foo")).satisfies(ex -> assertThat(ex.getMessage()).contains("foo"));
    }

    @Test
    void testThrowIfFalse_whenTrue() {
        assertThatNoException().isThrownBy(() -> Convention.throwIfFalse(true, "foo"));
    }

    /**
     * Parameterized test covering all scenarios for {@link Convention#throwIfFalse(boolean, String)}.
     *
     * <p>The test data mirrors the JSON test cases supplied in the task description.</p>
     */
    @ParameterizedTest(name = "[{index}] logic={0}, message={1}")
    @MethodSource("throwIfFalseProvider")
    void testThrowIfFalse(boolean logic, String message, Class<? extends Throwable> expectedException, String expectedMessage) {
        if (expectedException == null) {
            // Expect normal execution – no exception at all.
            assertThatNoException().isThrownBy(() -> Convention.throwIfFalse(logic, message));
        } else {
            // Expect an IllegalArgumentException with the appropriate message (may be null).
            assertThatExceptionOfType(expectedException).isThrownBy(() -> Convention.throwIfFalse(logic, message)).satisfies(ex -> {
                if (expectedMessage == null) {
                    assertThat(ex.getMessage()).isNull();
                } else {
                    assertThat(ex.getMessage()).isEqualTo(expectedMessage);
                }
            });
        }
    }

    @Test
    void testThrowIfClassNotFound_existingClass_defaultLoader() {
        // The class java.lang.String is always loadable with the system class loader.
        assertThatNoException().isThrownBy(() -> Convention.throwIfClassNotFound("java.lang.String", null));
    }

    @Test
    void testThrowIfClassNotFound_nonExistentClass_defaultLoader() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("com.cedarsoftware.util.NonExistentClass", null));
    }

    @Test
    void testThrowIfClassNotFound_nullClassName() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(null, null));
    }

    @Test
    void testThrowIfClassNotFound_classCannotBeLoaded_byCustomLoader() {
        // Custom loader that deliberately fails to load any class.
        ClassLoader failingLoader = new ClassLoader() {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new ClassNotFoundException("cannot load " + name);
            }
        };
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("java.util.ArrayList", failingLoader));
    }

    @Test
    void testThrowIfKeyExists_keyNotPresent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        assertThatNoException().isThrownBy(() -> Convention.throwIfKeyExists(map, "three", "key already present"));
    }

    @Test
    void testThrowIfKeyExists_keyPresent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(map, "two", "duplicate key")).satisfies(ex -> assertThat(ex.getMessage()).contains("duplicate key"));
    }

    @Test
    void testThrowIfKeyExists_nullMap() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(null, "any", "map is null")).satisfies(ex -> assertThat(ex.getMessage()).contains("map is null"));
    }

    @Test
    void testThrowIfKeyExists_nullKeyPresentInMap() {
        Map<String, Integer> map = new HashMap<>();
        // map contains a null key
        map.put(null, null);
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(map, null, "null key already present")).satisfies(ex -> assertThat(ex.getMessage()).contains("null key already present"));
    }

    @Test
    void testThrowIfKeyExists_nullKeyNotPresent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        assertThatNoException().isThrownBy(() -> Convention.throwIfKeyExists(map, null, "null key not present"));
    }

    @Test
    void testThrowIfNull_nonNullValue() {
        Object obj = new Object();
        assertThatNoException().isThrownBy(() -> Convention.throwIfNull(obj, "value must not be null"));
    }

    @Test
    void testThrowIfNull_nullValueWithMessage() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNull(null, "value is required")).satisfies(ex -> assertThat(ex.getMessage()).contains("value is required"));
    }

    @Test
    void testThrowIfNull_nullValueNullMessage() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNull(null, null)).satisfies(ex -> assertThat(ex.getMessage()).isNull());
    }

    @Test
    void testThrowIfNullOrEmpty_nonEmptyString() {
        assertThatNoException().isThrownBy(() -> Convention.throwIfNullOrEmpty("non‑empty", "must not be empty"));
    }

    @Test
    void testThrowIfNullOrEmpty_nullString() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNullOrEmpty(null, "value cannot be null")).satisfies(ex -> assertThat(ex.getMessage()).contains("value cannot be null"));
    }

    @Test
    void testThrowIfNullOrEmpty_emptyString() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNullOrEmpty("", "value cannot be empty")).satisfies(ex -> assertThat(ex.getMessage()).contains("value cannot be empty"));
    }

    @Test
    void testThrowIfNullOrEmpty_nullStringNullMessage() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNullOrEmpty(null, null)).satisfies(ex -> assertThat(ex.getMessage()).isNull());
    }

    @Test
    void testThrowIfNullOrEmpty_emptyStringNullMessage() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNullOrEmpty("", null)).satisfies(ex -> assertThat(ex.getMessage()).isNull());
    }
}
