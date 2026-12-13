package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import java.util.stream.Stream;
import static com.cedarsoftware.util.convert.MapConversions.ZONE;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class TimeZoneConversions_toMap_Test {

    @Mock
    private Converter // not used by the method under test
    mockConverter;

    private static Stream<Arguments> validInputsProvider() {
        return Stream.of(arguments(TimeZone.getTimeZone("UTC"), "UTC"), arguments(TimeZone.getTimeZone("America/New_York"), "America/New_York"));
    }

    private static Stream<Arguments> invalidInputsProvider() {
        return Stream.of(// null argument – NPE during cast
        arguments(null, NullPointerException.class), // non‑TimeZone object – ClassCastException
        arguments("not a timezone", ClassCastException.class));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// Fixed‑offset ID – should be returned unchanged
        arguments(TimeZone.getTimeZone("GMT+02:00"), "GMT+02:00"), // Unknown ID – TimeZone.getTimeZone falls back to GMT
        arguments(TimeZone.getTimeZone("Invalid/Timezone"), "GMT"));
    }

    @Test
    void toMap_returnsMapContainingZoneId() {
        // GIVEN
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        // WHEN
        Map<String, Object> result = TimeZoneConversions.toMap(tz, mockConverter);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.ZONE), "Map should contain the ZONE key");
        assertEquals(tz.getID(), result.get(MapConversions.ZONE), "Value for ZONE key should be the TimeZone ID");
    }

    @Test
    void toMap_withNonTimeZoneObject_throwsClassCastException() {
        // GIVEN
        Object notATimeZone = "not a timezone";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> TimeZoneConversions.toMap(notATimeZone, mockConverter), "Passing a non‑TimeZone object should result in ClassCastException");
    }

    @Test
    void toMap_withNullObject_throwsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimeZoneConversions.toMap(nullObj, mockConverter), "Passing null should result in NullPointerException");
    }

    /* -------------------------------------------------------------
     *  VALID INPUTS
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] TimeZone ID = {1}")
    @MethodSource("validInputsProvider")
    void toMap_validInputs(TimeZone from, String expectedValue) {
        // WHEN
        Map<String, Object> result = TimeZoneConversions.toMap(from, mockConverter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(ZONE), "Map must contain the ZONE key");
        assertEquals(expectedValue, result.get(ZONE), "Map value for ZONE must match the TimeZone ID");
    }

    /* -------------------------------------------------------------
     *  INVALID INPUTS
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from = {0}")
    @MethodSource("invalidInputsProvider")
    void toMap_invalidInputs(Object from, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> TimeZoneConversions.toMap(from, mockConverter), "Expected exception for invalid input");
    }

    /* -------------------------------------------------------------
     *  EDGE CASES
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] TimeZone ID = {1}")
    @MethodSource("edgeCasesProvider")
    void toMap_edgeCases(TimeZone from, String expectedValue) {
        // WHEN
        Map<String, Object> result = TimeZoneConversions.toMap(from, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(expectedValue, result.get(ZONE));
    }

    /* -------------------------------------------------------------
     *  EXCEPTION SCENARIOS – faulty TimeZone implementation
     * ------------------------------------------------------------- */
    @Test
    void toMap_faultyTimeZone_throwsIllegalStateException() {
        // GIVEN – a TimeZone subclass that throws from getID()
        TimeZone faultyTz = new TimeZone() {

            @Override
            public String getID() {
                throw new IllegalStateException("ID not available");
            }

            @Override
            public int getOffset(long date) {
                return 0;
            }

            @Override
            public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
                return 0;
            }

            @Override
            public void setRawOffset(int offsetMillis) {
            }

            @Override
            public int getRawOffset() {
                return 0;
            }

            @Override
            public boolean useDaylightTime() {
                return false;
            }

            @Override
            public boolean inDaylightTime(Date date) {
                return false;
            }

            @Override
            public TimeZone clone() {
                return this;
            }
        };
        // WHEN / THEN – the exception should propagate
        assertThrows(IllegalStateException.class, () -> TimeZoneConversions.toMap(faultyTz, mockConverter), "Faulty TimeZone#getID() should cause IllegalStateException to be thrown");
    }
}
