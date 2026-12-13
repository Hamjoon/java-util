package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Year;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.YEAR;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.LinkedHashMap;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class YearConversions_toMap_Test {

    /**
     * Shared {@link Converter} instance – the conversion logic does not use it for {@code toMap}.
     */
    private static Converter sharedConverter;

    /**
     * Holds data for the valid‑conversion parameterized test.
     */
    static final class ValidCase {

        final Year from;

        final Converter converter;

        final int expectedValue;

        ValidCase(Year from, Converter converter, int expectedValue) {
            this.from = from;
            this.converter = converter;
            this.expectedValue = expectedValue;
        }

        @Override
        public String toString() {
            return "ValidCase{year=" + from + ", expected=" + expectedValue + '}';
        }
    }

    /**
     * Holds data for the map‑characteristics test.
     */
    static final class MapCharacteristicsCase {

        final Year from;

        // may be null – not used by the method
        final Converter converter;

        MapCharacteristicsCase(Year from, Converter converter) {
            this.from = from;
            this.converter = converter;
        }
    }

    /**
     * Holds data for the test ensuring the converter is not used.
     */
    static final class ConverterNotUsedCase {

        final Year from;

        final Converter maliciousConverter;

        ConverterNotUsedCase(Year from, Converter maliciousConverter) {
            this.from = from;
            this.maliciousConverter = maliciousConverter;
        }
    }

    /**
     * Holds data for the null‑source test.
     */
    static final class NullSourceCase {

        final Converter converter;

        NullSourceCase(Converter converter) {
            this.converter = converter;
        }
    }

    /**
     * Holds data for the incompatible‑type test.
     */
    static final class IncompatibleTypeCase {

        final Object from;

        final Converter converter;

        IncompatibleTypeCase(Object from, Converter converter) {
            this.from = from;
            this.converter = converter;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter is not used by the method under test, so a mock is sufficient.
        sharedConverter = mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedConverter = null;
    }

    static Stream<ValidCase> validConversionProvider() {
        // 1) normal year with a real Converter
        // 2) normal year with a null Converter
        // 3) boundary years (0, -1, large positive, large negative)
        return Stream.of(new ValidCase(Year.of(2023), sharedConverter, 2023), new ValidCase(Year.of(1999), null, 1999), new ValidCase(Year.of(0), null, 0), new ValidCase(Year.of(-1), sharedConverter, -1), new ValidCase(Year.of(999_999_999), null, 999_999_999), new ValidCase(Year.of(-999_999_999), sharedConverter, -999_999_999));
    }

    static Stream<MapCharacteristicsCase> mapCharacteristicsProvider() {
        return Stream.of(new MapCharacteristicsCase(Year.of(2025), null));
    }

    static Stream<ConverterNotUsedCase> converterNotUsedProvider() {
        // Create a mock Converter that throws on any interaction.
        Converter throwingMock = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
        return Stream.of(new ConverterNotUsedCase(Year.of(2010), throwingMock));
    }

    static Stream<NullSourceCase> nullSourceProvider() {
        return Stream.of(new NullSourceCase(sharedConverter), new NullSourceCase(null));
    }

    static Stream<IncompatibleTypeCase> incompatibleTypeProvider() {
        return Stream.of(new IncompatibleTypeCase("2020", sharedConverter), new IncompatibleTypeCase(12345, null));
    }

    @Test
    void toMap_givenYear_returnsMapWithYearKeyAndValue() {
        // GIVEN
        Year year = Year.of(2023);
        // WHEN
        Map<?, ?> result = YearConversions.toMap(year, sharedConverter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertTrue(result instanceof Map, "Result must be a Map");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(YEAR), "Map must contain the YEAR key");
        assertEquals(2023, result.get(YEAR), "Map value for YEAR must match the Year value");
    }

    @Test
    void toMap_givenNullSource_throwsNullPointerException() {
        // GIVEN
        Year nullYear = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> YearConversions.toMap(nullYear, sharedConverter), "Calling toMap with a null source should throw NullPointerException");
    }

    @Test
    void toMap_givenIncompatibleType_throwsClassCastException() {
        // GIVEN
        String notAYear = "2023";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> YearConversions.toMap(notAYear, sharedConverter), "Calling toMap with a non‑Year object should throw ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] toMap({0}) → map[year={2}]")
    @MethodSource("validConversionProvider")
    void toMap_validYears_returnsCorrectMap(ValidCase tc) {
        // WHEN
        Map<?, ?> result = YearConversions.toMap(tc.from, tc.converter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map must contain exactly one entry");
        assertTrue(result.containsKey(YEAR), "Map must contain the YEAR key");
        assertEquals(tc.expectedValue, result.get(YEAR), () -> "Map value for YEAR should be " + tc.expectedValue);
    }

    @ParameterizedTest
    @MethodSource("mapCharacteristicsProvider")
    void toMap_mapCharacteristics_areAsExpected(MapCharacteristicsCase tc) {
        // WHEN
        Map<?, ?> result = YearConversions.toMap(tc.from, tc.converter);
        // THEN – size & implementation
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result instanceof LinkedHashMap, "Implementation must be LinkedHashMap");
        // THEN – key type
        Object key = result.keySet().iterator().next();
        assertTrue(key instanceof String, "Map key must be a String");
        assertEquals(YEAR, key, "Map key must be the YEAR constant");
        // THEN – value type
        Object value = result.values().iterator().next();
        assertTrue(value instanceof Integer, "Map value must be an Integer");
        assertEquals(tc.from.getValue(), value, "Map value must equal Year.getValue()");
    }

    @ParameterizedTest
    @MethodSource("converterNotUsedProvider")
    void toMap_converterIsNotInvoked_evenIfItThrows(ConverterNotUsedCase tc) {
        // WHEN – no exception should be propagated from the mock
        Map<?, ?> result = YearConversions.toMap(tc.from, tc.maliciousConverter);
        // THEN – normal map assertions
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(tc.from.getValue(), result.get(YEAR));
    }

    @ParameterizedTest
    @MethodSource("nullSourceProvider")
    void toMap_nullSource_throwsNullPointerException(NullSourceCase tc) {
        assertThrows(NullPointerException.class, () -> YearConversions.toMap(null, tc.converter), "Passing null as the source should throw NullPointerException");
    }

    @ParameterizedTest
    @MethodSource("incompatibleTypeProvider")
    void toMap_incompatibleType_throwsClassCastException(IncompatibleTypeCase tc) {
        assertThrows(ClassCastException.class, () -> YearConversions.toMap(tc.from, tc.converter), "Providing a non‑Year object should result in ClassCastException");
    }
}
