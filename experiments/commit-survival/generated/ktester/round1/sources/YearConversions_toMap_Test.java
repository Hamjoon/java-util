package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Year;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.YEAR;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class YearConversions_toMap_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    mockConverter;

    private static Stream<Arguments> boundaryYearProvider() {
        return Stream.of(// year zero
        Arguments.of(0), // negative year
        Arguments.of(-1), // large positive year
        Arguments.of(999_999_999), // large negative year
        Arguments.of(-999_999_999));
    }

    @Test
    void toMap_returnsMapContainingYearValue() {
        // given
        Year year = Year.of(2023);
        // when
        Map<?, ?> result = YearConversions.toMap(year, mockConverter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(YEAR), "Map should contain the YEAR key");
        assertEquals(year.getValue(), result.get(YEAR), "Map value should be the numeric year");
        assertTrue(result instanceof CompactLinkedMap, "Map should be an instance of CompactLinkedMap");
    }

    @Test
    void toMap_invalidFrom_throwsClassCastException() {
        // given
        Object notAYear = Integer.valueOf(2023);
        // when / then
        assertThrows(ClassCastException.class, () -> YearConversions.toMap(notAYear, mockConverter), "Passing a non‑Year object should result in ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Null from parameter – expect NullPointerException.
     * ------------------------------------------------------------- */
    @Test
    void toMap_nullFrom_throwsNullPointerException() {
        // given
        Object nullFrom = null;
        // when / then
        assertThrows(NullPointerException.class, () -> YearConversions.toMap(nullFrom, mockConverter), "Passing a null 'from' should result in NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Boundary Year values – parameterized test covering several
     *  extreme values.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] Year.of({0}) → map value {0}")
    @MethodSource("boundaryYearProvider")
    void toMap_boundaryYears_returnCorrectMap(int yearValue) {
        // given
        Year year = Year.of(yearValue);
        // when
        Map<?, ?> result = YearConversions.toMap(year, mockConverter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(YEAR), "Map should contain the YEAR key");
        assertEquals(yearValue, result.get(YEAR), "Map value should match the supplied year");
        assertTrue(result instanceof CompactLinkedMap, "Map should be an instance of CompactLinkedMap");
    }

    /* -------------------------------------------------------------
     *  Non‑null converter ignored – the supplied Converter should have
     *  no effect on the result.
     * ------------------------------------------------------------- */
    @Test
    void toMap_nonNullConverter_ignored() {
        // given
        Year year = Year.of(2025);
        // Using the already injected mockConverter as a non‑null instance
        Converter nonNullConverter = mockConverter;
        // when
        Map<?, ?> result = YearConversions.toMap(year, nonNullConverter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(YEAR), "Map should contain the YEAR key");
        assertEquals(2025, result.get(YEAR), "Map value should be the integer year");
        assertTrue(result instanceof CompactLinkedMap, "Map should be an instance of CompactLinkedMap");
    }
}
