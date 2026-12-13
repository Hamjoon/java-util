package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.time.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Converter_identity_Test {

    /**
     * Converter instance required by the {@code identity} method (the method does not use it).
     */
    private Converter converter;

    /**
     * Simple POJO used for one of the identity tests.
     */
    private static final class Dummy {

        private final String value;

        Dummy(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Dummy && Objects.equals(value, ((Dummy) o).value);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(value);
        }
    }

    /**
     * Another custom POJO used in the JSON test cases.
     */
    private static final class Person {

        private final String name;

        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions has a default implementation; an anonymous subclass is sufficient.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference for GC; not strictly required but mirrors typical cleanup pattern.
        converter = null;
    }

    static Stream<Arguments> primitiveWrapperProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(42), true, "Verify that identity returns the same Integer instance when a non‑null Converter is supplied."), Arguments.of(Boolean.TRUE, true, "Verify that identity returns the same Boolean instance."), Arguments.of(Double.valueOf(3.14), false, "Identity should ignore a null Converter and still return the original Double value."));
    }

    static Stream<Arguments> stringAndCharSequenceProvider() {
        return Stream.of(Arguments.of("Hello, World!", true, "Identity should return the same String instance."), Arguments.of(new StringBuilder("builder"), true, "Identity works for any CharSequence implementation, returning the same object."));
    }

    static Stream<Arguments> nullValuesProvider() {
        return Stream.of(Arguments.of(null, true, "When the source value is null, identity must return null regardless of the Converter."), Arguments.of(null, false, "Both parameters null – identity should still return null."));
    }

    static Stream<Arguments> customObjectsProvider() {
        return Stream.of(Arguments.of(new Person("Alice", 30), true, "Identity must return the exact custom object instance passed in."), Arguments.of(new Person(null, 0), false, "Even with a null Converter, the custom object (including edge field values) is returned unchanged."));
    }

    static Stream<Arguments> collectionsProvider() {
        return Stream.of(Arguments.of(Arrays.asList(1, 2, 3), true, "Identity should return the same List instance."), Arguments.of(new HashSet<>(List.of("a", "b")), true, "Identity works for Set implementations, preserving the original instance."), Arguments.of(Collections.emptyMap(), false, "Identity returns the same empty Map instance even when the Converter argument is null."));
    }

    static Stream<Arguments> arraysAndBuffersProvider() {
        return Stream.of(Arguments.of(new int[] { 1, 2, 3 }, true, "Identity must return the same primitive array reference."), Arguments.of(ByteBuffer.wrap(new byte[] { 0x0A, 0x0B }), true, "Identity works for NIO buffers, returning the exact same buffer object."));
    }

    static Stream<Arguments> temporalTypesProvider() {
        return Stream.of(Arguments.of(LocalDate.now(), true, "Identity returns the same LocalDate instance."), Arguments.of(ZonedDateTime.now(ZoneId.of("UTC")), false, "Identity works for ZonedDateTime regardless of Converter being null."));
    }

    static Stream<Arguments> specialTypesProvider() throws MalformedURLException {
        return Stream.of(Arguments.of(UUID.randomUUID(), true, "Identity returns the same UUID instance."), Arguments.of(URI.create("https://example.com"), true, "Identity returns the same URI instance."), Arguments.of(new URL("http://localhost"), false, "Identity works for URL objects even when Converter is null."));
    }

    static Stream<Arguments> atomicTypesProvider() {
        return Stream.of(Arguments.of(new AtomicInteger(123), true, "Identity must return the exact AtomicInteger instance; the internal value is unchanged."), Arguments.of(new AtomicBoolean(true), false, "Even when the Converter argument is null, the same AtomicBoolean reference is returned."));
    }

    static Stream<Arguments> enumTypesProvider() {
        return Stream.of(Arguments.of(DayOfWeek.MONDAY, true, "Identity should return the same enum constant instance."), Arguments.of(Month.DECEMBER, false, "Enum constants are singletons; identity must not create a new instance."));
    }

    static Stream<Arguments> patternAndLocaleProvider() {
        return Stream.of(Arguments.of(Pattern.compile("\\d{3}-\\d{2}-\\d{4}"), true, "Compiled Pattern objects should be returned unchanged."), Arguments.of(Locale.FRANCE, false, "Locale constants are immutable; identity must return the same reference."));
    }

    static Stream<Arguments> temporalAdvancedProvider() {
        return Stream.of(Arguments.of(OffsetDateTime.now(), true, "Identity returns the same OffsetDateTime instance, even though the value changes over time."), Arguments.of(Duration.ofHours(5).plusMinutes(30), false, "Duration objects are immutable; identity must not create a new instance."), Arguments.of(Year.of(2023), true, "Identity should return the same Year object."));
    }

    static Stream<Arguments> concurrentCollectionsProvider() {
        return Stream.of(Arguments.of(new ConcurrentHashMap<String, Integer>() {

            {
                put("a", 1);
                put("b", 2);
            }
        }, true, "Identity must return the exact ConcurrentHashMap instance with its entries intact."), Arguments.of(Collections.synchronizedMap(new HashMap<>()), false, "Even for synchronized wrappers, identity returns the same map reference."));
    }

    static Stream<Arguments> immutableCollectionsProvider() {
        return Stream.of(Arguments.of(Collections.unmodifiableList(List.of("x", "y")), true, "Identity must preserve the unmodifiable list wrapper."), Arguments.of(Set.of(1, 2, 3), false, "Identity returns the same immutable Set instance."));
    }

    static Stream<Arguments> multiDimensionalArraysProvider() {
        return Stream.of(Arguments.of(new String[][] { { "a", "b" }, { "c", "d" } }, true, "Identity must return the same reference for a two‑dimensional array."), Arguments.of(new int[0][], false, "Even an empty multi‑dimensional primitive array should be returned unchanged."));
    }

    static Stream<Arguments> readOnlyByteBufferProvider() {
        return Stream.of(Arguments.of(ByteBuffer.wrap(new byte[] { 0x01, 0x02, 0x03 }).asReadOnlyBuffer(), true, "Identity must return the same read‑only ByteBuffer instance."));
    }

    static Stream<Arguments> charBufferAndStringBufferProvider() {
        return Stream.of(Arguments.of(CharBuffer.wrap("charbuf"), false, "Identity should return the same CharBuffer reference, even when the converter is null."), Arguments.of(new StringBuffer("mutable"), true, "StringBuffer is mutable; identity must not create a copy."));
    }

    static Stream<Arguments> currencyAndTimeZoneProvider() {
        return Stream.of(Arguments.of(Currency.getInstance("USD"), true, "Identity must return the same Currency instance."), Arguments.of(TimeZone.getTimeZone("GMT+2"), false, "Identity should return the same TimeZone object regardless of the converter being null."));
    }

    @Test
    void identityReturnsSameStringInstance() {
        String original = "test-string";
        String result = Converter.identity(original, converter);
        Assertions.assertSame(original, result, "identity should return the exact same String instance");
    }

    @Test
    void identityReturnsSameIntegerInstance() {
        Integer original = 42;
        Integer result = Converter.identity(original, converter);
        Assertions.assertSame(original, result, "identity should return the exact same Integer instance");
    }

    @Test
    void identityReturnsSameCustomObjectInstance() {
        Dummy original = new Dummy("payload");
        Dummy result = Converter.identity(original, converter);
        Assertions.assertSame(original, result, "identity should return the exact same custom object instance");
    }

    @Test
    void identityReturnsNullWhenInputIsNull() {
        Object result = Converter.identity(null, converter);
        Assertions.assertNull(result, "identity should return null when the source argument is null");
    }

    @Test
    void identityIgnoresConverterParameter() {
        String original = "ignore-converter";
        // Create a second Converter with a different (still default) options instance.
        ConverterOptions otherOptions = new ConverterOptions() {
        };
        Converter otherConverter = new Converter(otherOptions);
        String result1 = Converter.identity(original, converter);
        String result2 = Converter.identity(original, otherConverter);
        Assertions.assertSame(original, result1, "First call should return the original instance");
        Assertions.assertSame(original, result2, "Second call (different Converter) should also return the original instance");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("primitiveWrapperProvider")
    void primitiveWrapperTypes(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("stringAndCharSequenceProvider")
    void stringAndCharSequenceTypes(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nullValuesProvider")
    void nullValues(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertNull(result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("customObjectsProvider")
    void customObjects(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("collectionsProvider")
    void collections(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("arraysAndBuffersProvider")
    void arraysAndBuffers(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("temporalTypesProvider")
    void temporalTypes(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("specialTypesProvider")
    void specialTypes(Object from, boolean useConverter, String description) throws MalformedURLException {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("atomicTypesProvider")
    void atomicTypes(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("enumTypesProvider")
    void enumTypes(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("patternAndLocaleProvider")
    void patternAndLocale(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("temporalAdvancedProvider")
    void temporalAdvancedTypes(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("concurrentCollectionsProvider")
    void concurrentCollections(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("immutableCollectionsProvider")
    void immutableCollections(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("multiDimensionalArraysProvider")
    void multiDimensionalArrays(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("readOnlyByteBufferProvider")
    void readOnlyByteBuffer(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("charBufferAndStringBufferProvider")
    void charBufferAndStringBuffer(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("currencyAndTimeZoneProvider")
    void currencyAndTimeZone(Object from, boolean useConverter, String description) {
        Converter conv = useConverter ? converter : null;
        Object result = Converter.identity(from, conv);
        Assertions.assertSame(from, result, description);
    }
}