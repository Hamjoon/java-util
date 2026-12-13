package com.cedarsoftware.util.convert;

// for the ZONE_OFFSET constant
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneOffset;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static com.cedarsoftware.util.convert.MapConversions.ZONE_OFFSET;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ZoneOffsetConversions_toMap_Test {

    /**
     * A mock {@link Converter} – the implementation under test does not invoke any method on it.
     */
    @Mock
    Converter mockConverter;

    /**
     * Provides the extreme and typical ZoneOffset values required by the JSON test cases.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> boundaryOffsetProvider() {
        return Stream.of(// Maximum positive offset (+18:00)
        org.junit.jupiter.params.provider.Arguments.of(ZoneOffset.ofHours(18), "+18:00"), // Maximum negative offset (-18:00)
        org.junit.jupiter.params.provider.Arguments.of(ZoneOffset.ofHoursMinutes(-18, 0), "-18:00"), // UTC (Z)
        org.junit.jupiter.params.provider.Arguments.of(ZoneOffset.UTC, "Z"), // A regular positive offset used in the “Valid ZoneOffset conversions” group (+02:00)
        org.junit.jupiter.params.provider.Arguments.of(ZoneOffset.ofHours(2), "+02:00"));
    }

    @Test
    void toMap_withPositiveOffset_returnsCorrectMap() {
        // given
        // "+05:30"
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30);
        // when
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, mockConverter);
        // then
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(ZONE_OFFSET), "Map must contain the ZONE_OFFSET key");
        assertEquals(offset.getId(), result.get(ZONE_OFFSET), "Map value must be the ZoneOffset ID");
    }

    @Test
    void toMap_withUtcOffset_returnsZ() {
        // given
        // "Z"
        ZoneOffset utc = ZoneOffset.UTC;
        // when
        Map<String, Object> result = ZoneOffsetConversions.toMap(utc, mockConverter);
        // then
        assertEquals("Z", result.get(ZONE_OFFSET), "UTC offset should be represented by literal \"Z\"");
    }

    @Test
    void toMap_withNullSource_throwsNullPointerException() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ZoneOffsetConversions.toMap(nullSource, mockConverter), "Calling toMap with a null source should throw NPE");
    }

    @Test
    void toMap_withInvalidSource_throwsClassCastException() {
        // given
        Object notAZoneOffset = "not a ZoneOffset";
        // when / then
        assertThrows(ClassCastException.class, () -> ZoneOffsetConversions.toMap(notAZoneOffset, mockConverter), "Calling toMap with a non‑ZoneOffset source should throw ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for boundary and typical offsets
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} → expected=\"{1}\"")
    @MethodSource("boundaryOffsetProvider")
    void toMap_boundaryOffsets_areConvertedCorrectly(ZoneOffset input, String expectedId) {
        // when
        Map<String, Object> result = ZoneOffsetConversions.toMap(input, mockConverter);
        // then
        assertNotNull(result, "Result map must not be null");
        assertEquals(1, result.size(), "Result map must contain exactly one entry");
        assertEquals(expectedId, result.get(ZONE_OFFSET), () -> "Expected ZoneOffset ID \"" + expectedId + "\" for input " + input);
    }

    /* --------------------------------------------------------------
     *  Explicit test that the Converter argument can be null (it is unused)
     * -------------------------------------------------------------- */
    @Test
    void toMap_withNullConverter_stillWorks() {
        // given
        // "+03:45"
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(3, 45);
        // when
        // converter is null
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);
        // then
        assertEquals(offset.getId(), result.get(ZONE_OFFSET), "Method must ignore the Converter argument and still return correct map");
    }
}
