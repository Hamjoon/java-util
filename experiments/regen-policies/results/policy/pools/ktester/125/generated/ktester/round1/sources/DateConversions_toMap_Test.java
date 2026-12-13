package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.util.Date;
import java.util.Map;
import java.time.ZonedDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DateConversions_toMap_Test {

    /**
     * The Converter used for all tests.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default Converter (which internally creates a default ConverterOptions instance).
        // The default Converter picks up the zone from its internal options and will be used in the expected values.
//         this.converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        this.converter = null;
    }

    @Test
    void toMap_returnsMapWithExpectedKeysAndValues() {
        // GIVEN a concrete Date instance – current instant
        Date date = new Date();
        // WHEN the static method is invoked
        Map<String, Object> result = DateConversions.toMap(date, converter);
        // THEN the map contains exactly the four expected entries
        assertEquals(4, result.size(), "Map should contain exactly four entries");
        // Compute the expected ZonedDateTime using the same helper method that the implementation uses
        ZonedDateTime expectedZdt = DateConversions.toZonedDateTime(date, converter);
        // Verify each entry
        assertEquals(expectedZdt.toLocalDate().toString(), result.get(MapConversions.DATE), "DATE entry should be the local date string");
        assertEquals(expectedZdt.toLocalTime().toString(), result.get(MapConversions.TIME), "TIME entry should be the local time string");
        assertEquals(converter.getOptions().getZoneId().toString(), result.get(MapConversions.ZONE), "ZONE entry should reflect the Converter's ZoneId");
        assertEquals(date.getTime(), result.get(MapConversions.EPOCH_MILLIS), "EPOCH_MILLIS entry should be the original date's epoch milliseconds");
    }

    /**
     * The {@code from} argument is a {@link String} instead of a {@link Date}.
     * The cast inside {@code toMap} should fail with {@link ClassCastException}.
     */
    @Test
    void test_toMap_invalidFromType() {
        // GIVEN a non‑Date object
        String invalidFrom = "2023-01-01";
        // WHEN/THEN a ClassCastException is thrown
        assertThrows(ClassCastException.class, () -> DateConversions.toMap(invalidFrom, converter), "Passing a non‑Date should raise ClassCastException");
    }

    /**
     * The {@code from} argument is {@code null}.
     * Accessing methods on the resulting {@code Date} should trigger a {@link NullPointerException}.
     */
    @Test
    void test_toMap_nullFrom() {
        // WHEN/THEN a NullPointerException is thrown
        assertThrows(NullPointerException.class, () -> DateConversions.toMap(null, converter), "Passing null as the source object should raise NullPointerException");
    }

    /**
     * The {@code converter} argument is {@code null}.
     * The implementation dereferences {@code converter.getOptions()}, which should cause a {@link NullPointerException}.
     */
    @Test
    void test_toMap_nullConverter() {
        // GIVEN a valid Date but a null Converter
        Date date = new Date();
        // WHEN/THEN a NullPointerException is thrown
        assertThrows(NullPointerException.class, () -> DateConversions.toMap(date, null), "Passing null as the Converter should raise NullPointerException");
    }

    /**
     * The provided {@link Converter} returns {@code null} from {@code getOptions()}.
     * Subsequent dereferencing of the options object should cause a {@link NullPointerException}.
     */
    @Test
    void test_toMap_converterOptionsNull() {
        // GIVEN a mock Converter whose getOptions() returns null
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN/THEN a NullPointerException is thrown
        assertThrows(NullPointerException.class, () -> DateConversions.toMap(new Date(), mockConverter), "A Converter with null options should raise NullPointerException");
    }

    /**
     * The {@link ConverterOptions} object is non‑null but its {@code getZoneId()}
     * method returns {@code null}. The implementation calls {@code toString()} on the
     * zone ID, which results in a {@link NullPointerException}.
     */
    @Test
    void test_toMap_zoneIdNull() {
        // GIVEN a mock ConverterOptions that returns null for getZoneId()
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(null);
        // AND a mock Converter that returns the above options
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN/THEN a NullPointerException is thrown
        assertThrows(NullPointerException.class, () -> DateConversions.toMap(new Date(), mockConverter), "A Converter whose options return a null ZoneId should raise NullPointerException");
    }
}