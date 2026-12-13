package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import java.sql.Timestamp;

class MapConversions_toStringBuilder_Test {

    private static Converter converter;

    /**
     * Converter that always throws a ConversionException – used to test exception propagation.
     */
//     static class ThrowingConverter extends Converter {

        ThrowingConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public <T> T convert(Object source, Class<T> target) {
//             throw new ConversionException("forced failure");
//         }
    }

    /**
     * Simple POJO with public fields.
     */
    static class Person {

        public String firstName;

        public String lastName;

        public int age;

        Person(String firstName, String lastName, int age) {
            this.firstName = firstName;
            this.lastName = lastName;
            this.age = age;
        }
    }

    /**
     * POJO exposing data via getters only.
     */
    static class Book {

        private final String title;

        private final String author;

        private final int pages;

        Book(String title, String author, int pages) {
            this.title = title;
            this.author = author;
            this.pages = pages;
        }

        public String getTitle() {
            return title;
        }

        public String getAuthor() {
            return author;
        }

        public int getPages() {
            return pages;
        }
    }

    /**
     * POJO whose getter throws a RuntimeException – used to test reflection‑error handling.
     */
    static class BadGetterPojo {

        public String getProblem() {
            throw new NullPointerException("simulated getter failure");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter constructor accepts a ConverterOptions argument; passing null works for default behaviour.
        converter = new Converter(null);
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Provides a stream of successful conversion cases.
     * Each argument consists of:
     * <ul>
     *   <li>the source object</li>
     *   <li>the expected substring that must appear in the resulting StringBuilder</li>
     * </ul>
     */
    private static Stream<Arguments> successfulCases() {
        return Stream.of(// Primitive wrappers
        Arguments.of(Integer.valueOf(42), "42"), Arguments.of(Boolean.TRUE, "true"), Arguments.of(Double.valueOf(3.14), "3.14"), // Common Java types
        Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426655440000"), "123e4567-e89b-12d3-a456-426655440000"), Arguments.of(URI.create("https://example.com/path?query=1"), "https://example.com/path?query=1"), Arguments.of(new URL("https://example.org"), "https://example.org"), Arguments.of(LocalDate.of(2023, 5, 17), "2023-05-17"), Arguments.of(LocalDateTime.of(2023, 5, 17, 13, 45, 30), "2023-05-17T13:45:30"), // Collections & arrays
        Arguments.of(Collections.emptyMap(), "{}"), Arguments.of(Map.of("a", 1, "b", 2), "a=1"), Arguments.of(List.of(1, 2, 3), "[1, 2, 3]"), Arguments.of(new int[] { 4, 5, 6 }, "[4, 5, 6]"), // Atomic types
        Arguments.of(new AtomicInteger(7), "7"), Arguments.of(new AtomicBoolean(true), "true"), // CharSequence types
        Arguments.of("Hello, World!", "Hello, World!"), Arguments.of(new StringBuilder("SB"), "SB"), Arguments.of(new StringBuffer("BUF"), "BUF"), // Date & time
        Arguments.of(new Date(0L), "1970-01-01"), Arguments.of(LocalTime.of(14, 30, 15, 123_000_000), "14:30:15.123"), Arguments.of(MonthDay.of(12, 25), "--12-25"), Arguments.of(YearMonth.of(2022, 11), "2022-11"), Arguments.of(Year.of(1999), "1999"), Arguments.of(Period.of(2, 3, 4), "P2Y3M4D"), Arguments.of(Duration.ofSeconds(3661, 500_000_000), "PT1H1M1.5S"), Arguments.of(Instant.ofEpochSecond(1609459200L), "2021-01-01T00:00:00Z"), Arguments.of(ZonedDateTime.of(2023, 3, 10, 9, 15, 0, 0, ZoneId.of("Europe/Paris")), "Europe/Paris"), Arguments.of(OffsetDateTime.of(2023, 3, 10, 9, 15, 0, 0, ZoneOffset.ofHoursMinutes(2, 30)), "+02:30"), Arguments.of(OffsetTime.of(11, 45, 30, 0, ZoneOffset.ofHours(5)), "+05:00"), Arguments.of(ZoneId.of("America/New_York"), "America/New_York"), Arguments.of(ZoneOffset.ofHours(-4), "-04:00"), Arguments.of(TimeZone.getTimeZone("UTC"), "UTC"), Arguments.of(new Timestamp(1625097600000L), "2021-07-01"), // Big numbers
        Arguments.of(new BigDecimal("1234567890.123456789"), "1234567890.123456789"), Arguments.of(new BigInteger("98765432109876543210"), "98765432109876543210"), // Enum
        Arguments.of(DayOfWeek.MONDAY, "MONDAY"), // POJOs
        Arguments.of(new Person("John", "Doe", 30), "firstName=John"), Arguments.of(new Book("Effective Java", "Joshua Bloch", 416), "title=Effective Java"));
    }

    @Test
    void testToStringBuilderFromMap() {
        // GIVEN a map that contains the typical "value" key used by MapConversions
        Map<String, Object> source = new HashMap<>();
        source.put("value", "Hello World!");
        // WHEN converting the map to a StringBuilder
        StringBuilder sb = MapConversions.toStringBuilder(source, converter);
        // THEN the result is a non‑null StringBuilder containing the expected string
        assertNotNull(sb, "StringBuilder should not be null for a valid map input");
        assertEquals("Hello World!", sb.toString(), "StringBuilder content should match the 'value' entry from the source map");
    }

    @Test
    void testToStringBuilderFromNull() {
        // GIVEN a null source object
        Object source = null;
        // WHEN converting the null to a StringBuilder
        StringBuilder sb = MapConversions.toStringBuilder(source, converter);
        // THEN the result should be null (MapConversions treats null as no conversion)
        assertNull(sb, "StringBuilder should be null when the source object is null");
    }

    @ParameterizedTest(name = "[{index}] toStringBuilder({0}) contains \"{1}\"")
    @MethodSource("successfulCases")
    void testToStringBuilder_Success(Object source, String expectedSubstring) {
        // WHEN
        StringBuilder sb = MapConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(sb, "Resulting StringBuilder must not be null");
        String result = sb.toString();
        assertTrue(result.contains(expectedSubstring), () -> "Result \"" + result + "\" should contain expected substring \"" + expectedSubstring + "\"");
    }

    @Test
    void testToStringBuilder_NullSource_ReturnsNull() {
        // GIVEN a null source
        Object source = null;
        // WHEN
        StringBuilder sb = MapConversions.toStringBuilder(source, converter);
        // THEN
        assertNull(sb, "StringBuilder should be null when the source object is null");
    }

    @Test
    void testToStringBuilder_NullConverter_ThrowsNPE() {
        // GIVEN a non‑null source but a null converter
        Object source = Integer.valueOf(1);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toStringBuilder(source, null), "A null Converter argument should cause NullPointerException");
    }

    @Test
    void testToStringBuilder_UnsupportedSource_ThrowsIllegalArgumentException() {
        // GIVEN an object of a type that has no conversion rule (Thread)
        Thread source = new Thread();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toStringBuilder(source, converter), "Unsupported source type should trigger IllegalArgumentException");
    }

    @Test
    void testToStringBuilder_MapWithNonStringKey_ThrowsClassCastException() {
        // GIVEN a map whose key is not a String
        Map<Integer, String> source = Map.of(123, "value");
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> MapConversions.toStringBuilder(source, converter), "Non‑String map keys should cause ClassCastException");
    }

    @Test
    void testToStringBuilder_UnsupportedPrimitiveArray_ThrowsIllegalArgumentException() {
        // GIVEN a boolean primitive array (unsupported)
        boolean[] source = new boolean[] { true, false };
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toStringBuilder(source, converter), "Unsupported primitive array should trigger IllegalArgumentException");
    }

//     @Test
//     void testToStringBuilder_ConverterThrowsConversionException() {
//         // GIVEN a source and a converter that always throws
//         ThrowingConverter badConverter = new ThrowingConverter();
//         // WHEN / THEN
//         assertThrows(ConversionException.class, () -> MapConversions.toStringBuilder("any", badConverter), "ConversionException from the Converter must propagate");
//     }

    @Test
    void testToStringBuilder_BadGetterPojo_PropagatesRuntimeException() {
        // GIVEN a POJO whose getter throws a RuntimeException
        BadGetterPojo source = new BadGetterPojo();
        // WHEN / THEN
        assertThrows(RuntimeException.class, () -> MapConversions.toStringBuilder(source, converter), "RuntimeException from a getter should be surfaced");
    }
}