package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class MapConversions_toYear_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * The {@link Converter} implementation used for most tests – an identity converter.
     */
//     private static final Converter IDENTITY_CONVERTER = IdentityConverter.INSTANCE;

    /**
     * Simple holder for a single test scenario.
     */
    private static final class TestScenario {

        final String description;

        final Object from;

        // non‑null when the test expects a successful conversion
        final Year expectedYear;

        // non‑null when the test expects an exception
        final Class<? extends Throwable> exception;

        TestScenario(String description, Object from, Year expectedYear) {
            this.description = description;
            this.from = from;
            this.expectedYear = expectedYear;
            this.exception = null;
        }

        TestScenario(String description, Object from, Class<? extends Throwable> exception) {
            this.description = description;
            this.from = from;
            this.expectedYear = null;
            this.exception = exception;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we create an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    /**
     * All *valid* conversion scenarios – should return a {@link Year}.
     */
    private static Stream<Arguments> validScenarios() {
        return Stream.of(new TestScenario("Map contains integer value for key \"year\"", mapOf("year", 2023), Year.of(2023)), new TestScenario("Map contains string representation of a year", mapOf("year", "2024"), Year.of(2024)), new TestScenario("Map already holds a Year instance", mapOf("year", Year.of(2025)), Year.of(2025)), new TestScenario("Input is already a Year instance", Year.of(2027), Year.of(2027)), new TestScenario("String representing a year supplied directly", "2028", Year.of(2028)), new TestScenario("Map contains a Long value for key \"year\"", mapOf("year", 2029L), Year.of(2029)), new TestScenario("Map contains a Short value for key \"year\"", mapOf("year", (short) 2030), Year.of(2030)), new TestScenario("Map contains a BigInteger value for key \"year\"", mapOf("year", new BigInteger("2031")), Year.of(2031)), new TestScenario("Map contains a BigDecimal value for key \"year\"", mapOf("year", new BigDecimal("2032")), Year.of(2032)), new TestScenario("Map contains a LocalDate instance", mapOf("year", LocalDate.of(2033, 5, 10)), Year.of(2033)), new TestScenario("Map contains a YearMonth instance", mapOf("year", YearMonth.of(2034, 7)), Year.of(2034)), new TestScenario("Map contains a java.util.Date representing 2035‑01‑01", mapOf("year", new Date(135, 0, 1)), Year.of(2035)), new TestScenario("String with surrounding whitespace", mapOf("year", " 2036 "), Year.of(2036)), new TestScenario("String with a leading plus sign", mapOf("year", "+2037"), Year.of(2037)), new TestScenario("Negative year within allowed range", mapOf("year", -1), Year.of(-1)), new TestScenario("Year zero (1 BC) is valid", mapOf("year", 0), Year.of(0)), new TestScenario("Map contains extra unrelated keys", mapOf("year", 2029, "month", 5), Year.of(2029)), new TestScenario("CompactLinkedMap with a valid \"year\" entry", new CompactLinkedMap<>(Map.of("year", 2038)), Year.of(2038))).map(Arguments::of);
    }

    /**
     * Scenarios that must result in an exception.
     */
    private static Stream<Arguments> exceptionScenarios() {
        return Stream.of(new TestScenario("Map contains a null value for \"year\"", mapOf("year", null), NullPointerException.class), new TestScenario("Map does not contain the required \"year\" key", mapOf("someOtherKey", 2026), IllegalArgumentException.class), new TestScenario("Map contains an unsupported object type for \"year\"", mapOf("year", new Object()), IllegalArgumentException.class), new TestScenario("Integer.MAX_VALUE exceeds the Year range", mapOf("year", Integer.MAX_VALUE), DateTimeException.class), new TestScenario("Double value cannot be directly converted to Year", mapOf("year", 2039.0), IllegalArgumentException.class), new TestScenario("Boolean value is not a valid representation of a year", mapOf("year", true), IllegalArgumentException.class), new TestScenario("Non‑numeric string cannot be parsed as a year", mapOf("year", "abcd"), DateTimeParseException.class), new TestScenario("Empty string for the \"year\" key", mapOf("year", ""), DateTimeParseException.class), new TestScenario("Whitespace‑only string for \"year\"", mapOf("year", "   "), DateTimeParseException.class), new TestScenario("String with mixed sign characters", mapOf("year", "+-2020"), DateTimeParseException.class), new TestScenario("BigDecimal with a fractional part", mapOf("year", new BigDecimal("2032.5")), IllegalArgumentException.class), new TestScenario("Long value exceeds Year.MAX_VALUE", mapOf("year", 3_000_000_000L), DateTimeException.class), new TestScenario("BigInteger larger than the maximum supported year", mapOf("year", new BigInteger("1000000000")), DateTimeException.class), new TestScenario("LocalDateTime with a year outside the valid range", mapOf("year", LocalDateTime.of(1_000_000_000, 1, 1, 0, 0)), DateTimeException.class), new TestScenario("ZonedDateTime with an out‑of‑range year", mapOf("year", ZonedDateTime.of(1_000_000_000, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"))), DateTimeException.class), new TestScenario("Calendar instance is not a supported source", mapOf("year", Calendar.getInstance()), IllegalArgumentException.class), new TestScenario("StringBuilder is not a recognized string source", mapOf("year", new StringBuilder("2025")), IllegalArgumentException.class), new TestScenario("Collection rather than scalar for \"year\"", mapOf("year", List.of(2026)), IllegalArgumentException.class), new TestScenario("Source object is a plain Integer", 2027, IllegalArgumentException.class), new TestScenario("Null source object", null, NullPointerException.class), new TestScenario("Null converter argument", mapOf("year", 2030), NullPointerException.class)).map(Arguments::of);
    }

    @Test
    void toYear_givenMapWithIntegerYear_returnsCorrectYear() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.YEAR, 2023);
        // WHEN
        Year result = MapConversions.toYear(map, converter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(2023, result.getValue(), "Year value should match the map entry");
    }

    @Test
    void toYear_givenMapWithStringYear_returnsCorrectYear() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.YEAR, "1999");
        // WHEN
        Year result = MapConversions.toYear(map, converter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(1999, result.getValue(), "String should be converted to Year");
    }

    @Test
    void toYear_givenNullInput_returnsNull() {
        // GIVEN
        Object input = null;
        // WHEN
        Year result = MapConversions.toYear(input, converter);
        // THEN
        assertNull(result, "Null input should produce a null result");
    }

    @Test
    void toYear_givenMapWithoutYearKey_returnsNull() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("someOtherKey", 2020);
        // WHEN
        Year result = MapConversions.toYear(map, converter);
        // THEN
        assertNull(result, "Map without the 'year' key should result in null");
    }

    @Test
    void toYear_givenMapWithInvalidYearType_throwsException() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.YEAR, new Object());
        // WHEN / THEN
        assertThrows(RuntimeException.class, () -> MapConversions.toYear(map, converter), "Conversion of an unsupported type should throw a RuntimeException");
    }

    /**
     * Small utility to create a mutable {@link HashMap} from var‑args.
     */
    @SafeVarargs
    private static Map<String, Object> mapOf(Object... keysAndValues) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            map.put((String) keysAndValues[i], keysAndValues[i + 1]);
        }
        return map;
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validScenarios")
    void toYear_validScenarios(TestScenario scenario) {
        // WHEN
        Year result = MapConversions.toYear(scenario.from, converter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(scenario.expectedYear, result, () -> "Expected Year " + scenario.expectedYear + " but got " + result);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("exceptionScenarios")
    void toYear_exceptionScenarios(TestScenario scenario) {
        // WHEN / THEN
        if (scenario.from == null && scenario.exception == NullPointerException.class) {
            // Null source – the method itself will NPE before any internal logic runs.
            assertThrows(scenario.exception, () -> MapConversions.toYear(null, converter), scenario.description);
        } else if (scenario.exception == NullPointerException.class && scenario.from != null) {
            // Null converter argument.
            assertThrows(scenario.exception, () -> MapConversions.toYear(scenario.from, null), scenario.description);
        } else {
            assertThrows(scenario.exception, () -> MapConversions.toYear(scenario.from, converter), scenario.description);
        }
    }
}