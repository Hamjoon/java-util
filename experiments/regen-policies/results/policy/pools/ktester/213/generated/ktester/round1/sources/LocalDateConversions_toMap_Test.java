package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toMap_Test {

    @Mock
    private Converter // Converter is not used by toMap, but we provide a mock
    mockConverter;

    @AfterEach
    void teardownAfterEach() {
        // Verify that the mock was not interacted with during the test
        verifyNoInteractions(mockConverter);
    }

    /**
     * Supplies a stream of invalid inputs for the parameterized test above.
     */
    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(Arguments.of("2023-05-01", "String instead of LocalDate"), Arguments.of(Integer.valueOf(5), "Integer instead of LocalDate"));
    }

    @Test
    void toMap_convertsLocalDateToMapWithStringValue() {
        // GIVEN
        LocalDate date = LocalDate.of(2023, 5, 17);
        // WHEN
        Map<String, Object> result = LocalDateConversions.toMap(date, mockConverter);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertEquals(date.toString(), result.get(MapConversions.LOCAL_DATE), "Map value should be the ISO‑8601 string representation of the LocalDate");
    }

    /**
     * Null input – the method should throw a NullPointerException when 'from' is null.
     */
    @Test
    void toMap_nullFrom_throwsNullPointerException() {
        // GIVEN
        Object nullFrom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toMap(nullFrom, mockConverter), "Passing null as 'from' should result in NullPointerException");
    }

    /**
     * Invalid type cases – passing a value that is not a {@link LocalDate}
     * must result in a {@link ClassCastException}.
     *
     * @param invalidValue the value of wrong type to be passed to {@code toMap}
     * @param description  description of the test case (used for display only)
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("invalidTypeProvider")
    void toMap_invalidType_throwsClassCastException(Object invalidValue, String description) {
        // GIVEN: invalidValue is supplied as the 'from' argument
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toMap(invalidValue, mockConverter), "Expected ClassCastException for invalid input: " + description);
    }
}
