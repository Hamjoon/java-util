package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_identity_Test {

    /**
     * Shared {@link Converter} instance used for the tests.
     */
    private static Converter converter;

    class Dummy {

        final int value;

        Dummy(int value) {
            this.value = value;
        }
    }

    /**
     * Simple custom POJO used in the “reference types” group.
     */
    static final class CustomPojo {

        final String text;

        final int number;

        CustomPojo(String text, int number) {
            this.text = text;
            this.number = number;
        }
    }

    /**
     * POJO that overrides {@link #equals(Object)} – identity must still return the same instance.
     */
    static final class EqualsOverridePojo {

        final String value;

        EqualsOverridePojo(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof EqualsOverridePojo))
                return false;
            EqualsOverridePojo that = (EqualsOverridePojo) o;
            return Objects.equals(value, that.value);
        }

        @Override
        public int hashCode() {
            return Objects.hash(value);
        }
    }

    /**
     * Create a minimal {@link ConverterOptions} implementation and a {@link Converter} before any test runs.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is an interface; we provide only the methods required by the constructor.
        ConverterOptions options = new ConverterOptions() {

            @Override
            public <T> T getCustomOption(String name) {
                return null;
            }
        };
        converter = new Converter(options);
    }

    static Stream<Arguments> primitiveWrapperProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(42)), Arguments.of(Boolean.TRUE));
    }

    static Stream<Arguments> otherPrimitiveWrapperProvider() {
        return Stream.of(Arguments.of(Long.valueOf(42L)), Arguments.of(Float.valueOf(3.14f)), Arguments.of(Character.valueOf('c')), Arguments.of(Byte.valueOf((byte) 7)), Arguments.of(Short.valueOf((short) 10)));
    }

    static Stream<Arguments> referenceTypesProvider() {
        return Stream.of(Arguments.of("Hello, World!"), Arguments.of(new ArrayList<>(Arrays.asList(1, 2, 3))), Arguments.of(new CustomPojo("test", 123)));
    }

    static Stream<Arguments> immutableValueTypesProvider() {
        return Stream.of(Arguments.of(BigDecimal.valueOf(12345.6789)), Arguments.of(BigInteger.valueOf(9876543210L)), Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426614174000")), Arguments.of(LocalDate.of(2023, 5, 17)), Arguments.of(Instant.parse("2023-01-01T00:00:00Z")));
    }

    static Stream<Arguments> arrayTypesProvider() {
        return Stream.of(Arguments.of(new int[] { 1, 2, 3 }), Arguments.of(new String[] { "a", "b", "c" }));
    }

    static Stream<Arguments> collectionTypesProvider() {
        // HashSet with explicit mutable instance
        HashSet<Integer> hashSet = new HashSet<>(Set.of(1, 2, 3));
        // Unmodifiable List
        List<String> unmodifiable = Collections.unmodifiableList(Arrays.asList("x", "y"));
        // ConcurrentHashMap with two entries
        ConcurrentHashMap<String, String> concurrentMap = new ConcurrentHashMap<>();
        concurrentMap.put("k1", "v1");
        concurrentMap.put("k2", "v2");
        return Stream.of(Arguments.of(hashSet), Arguments.of(unmodifiable), Arguments.of(concurrentMap));
    }

    static Stream<Arguments> atomicTypesProvider() {
        return Stream.of(Arguments.of(new AtomicInteger(5)), Arguments.of(new AtomicLong(123456789L)));
    }

    static Stream<Arguments> nullConverterProvider() {
        return Stream.of(Arguments.of(LocalTime.of(12, 34, 56)), // 2021‑10‑01T00:00:00Z
        Arguments.of(new Date(1633024800000L)));
    }

    @Test
    void identityReturnsSameStringInstance() {
        String original = "sample string";
        String result = Converter.identity(original, converter);
        assertSame(original, result, "The identity method should return the exact same String instance");
    }

    @Test
    void identityReturnsSameIntegerInstance() {
        Integer original = Integer.valueOf(42);
        Integer result = Converter.identity(original, converter);
        assertSame(original, result, "The identity method should return the exact same Integer instance");
    }

    @Test
    void identityReturnsSameCustomObjectInstance() {
        class Dummy {

            final int value;

            Dummy(int value) {
                this.value = value;
            }
        }
        Dummy original = new Dummy(7);
        Dummy result = Converter.identity(original, converter);
        assertSame(original, result, "The identity method should return the exact same custom object instance");
    }

    @Test
    void identityReturnsNullWhenInputIsNull() {
        Object result = Converter.identity(null, converter);
        assertNull(result, "The identity method should return null when the source argument is null");
    }

    @Test
    void identityIgnoresConverterParameterWhenNull() {
        String original = "ignore converter";
        // Pass a null Converter – the method must still return the original value.
        String result = Converter.identity(original, null);
        assertSame(original, result, "The identity method must ignore a null Converter argument");
    }

    @Test
    void identityWorksWithCollections() {
        java.util.List<String> original = java.util.List.of("a", "b", "c");
        java.util.List<String> result = Converter.identity(original, converter);
        assertSame(original, result, "The identity method should return the same collection instance");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("primitiveWrapperProvider")
    void identityReturnsSamePrimitiveWrapper(Object from) {
        Object result = Converter.identity(from, converter);
        assertSame(from, result, "Identity must return the exact same wrapper instance");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("otherPrimitiveWrapperProvider")
    void identityReturnsSameOtherPrimitiveWrapper(Object from) {
        Object result = Converter.identity(from, converter);
        assertSame(from, result, "Identity must return the exact same wrapper instance");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("referenceTypesProvider")
    void identityReturnsSameReferenceType(Object from) {
        Object result = Converter.identity(from, converter);
        assertSame(from, result, "Identity must return the exact same reference type instance");
    }

    @Test
    void identityIgnoresConverterWhenNull() {
        String original = "ignore converter";
        String result = Converter.identity(original, null);
        assertSame(original, result, "Identity must ignore a null Converter argument and return the original");
    }

    @Test
    void identityReturnsNullWhenBothParametersAreNull() {
        Object result = Converter.identity(null, null);
        assertNull(result, "Identity should return null when both arguments are null");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("immutableValueTypesProvider")
    void identityReturnsSameImmutableValue(Object from) {
        Object result = Converter.identity(from, converter);
        assertSame(from, result, "Identity must return the exact same immutable instance");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("arrayTypesProvider")
    void identityReturnsSameArray(Object from) {
        Object result = Converter.identity(from, converter);
        assertSame(from, result, "Identity must return the exact same array instance");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("collectionTypesProvider")
    void identityReturnsSameCollection(Object from) {
        Object result = Converter.identity(from, converter);
        assertSame(from, result, "Identity must return the exact same collection instance");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("atomicTypesProvider")
    void identityReturnsSameAtomic(Object from) {
        Object result = Converter.identity(from, converter);
        assertSame(from, result, "Identity must return the exact same atomic instance");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("nullConverterProvider")
    void identityWorksWhenConverterIsNull(Object from) {
        Object result = Converter.identity(from, null);
        assertSame(from, result, "Identity must return the original object even when the Converter argument is null");
    }

    // --------------------------------------------------------------------- //
    @Test
    void identityReturnsSameEqualsOverridePojo() {
        EqualsOverridePojo original = new EqualsOverridePojo("test");
        EqualsOverridePojo result = Converter.identity(original, converter);
        assertSame(original, result, "Even if equals() is overridden, identity must return the same instance");
    }
}