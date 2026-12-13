package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toZoneId_Test {

    private Converter converter;

    /**
     * A simple, reusable Converter instance for the parameterized tests.
     */
    private static final Converter DEFAULT_CONVERTER = new Converter(new ConverterOptions() {
    });

    @BeforeEach
    void setupBeforeEach() {
        // A real Converter instance (using an anonymous ConverterOptions implementation).
        converter = new Converter(new ConverterOptions() {
        });
    }

    private static Stream<Arguments> directAndSimpleConversionProvider() {
        return Stream.of(// already a ZoneId – should be returned unchanged
        Arguments.of("Source is already a ZoneId", ZoneId.of("America/New_York"), DEFAULT_CONVERTER, null, ZoneId.of("America/New_York")), // String representation – should be parsed
        Arguments.of("String representation of a zone ID", "Europe/Paris", DEFAULT_CONVERTER, null, ZoneId.of("Europe/Paris")), // null source – should return null
        Arguments.of("Null source", null, DEFAULT_CONVERTER, null, null), // unsupported type (Integer) – should throw IllegalArgumentException
        Arguments.of("Unsupported Integer source", 12345, DEFAULT_CONVERTER, IllegalArgumentException.class, null));
    }

    private static Stream<Arguments> mapBasedConversionProvider() {
        // Helper maps
        Map<String, Object> mapZoneString = Collections.singletonMap("zone", "Asia/Tokyo");
        Map<String, Object> mapIdString = Collections.singletonMap("id", "Europe/London");
        Map<String, Object> mapValueZoneId = Collections.singletonMap("value", ZoneId.of("America/Los_Angeles"));
        Map<String, Object> mapVZoneId = Collections.singletonMap("_v", ZoneId.of("UTC"));
        Map<String, Object> mapMultiple = new HashMap<>() {

            {
                put("zone", "Asia/Tokyo");
                put("id", "Europe/London");
                put("value", ZoneId.of("America/Los_Angeles"));
            }
        };
        Map<String, Object> mapNullValue = Collections.singletonMap("zone", null);
        Map<String, Object> mapEmpty = new HashMap<>();
        Map<String, Object> mapUnsupported = Collections.singletonMap("zone", 12345);
        Map<String, Object> mapTimeZone = Collections.singletonMap("zone", TimeZone.getTimeZone("America/Los_Angeles"));
        Map<String, Object> mapZoneOffset = Collections.singletonMap("id", ZoneOffset.ofHours(2));
        Map<String, Object> mapZonedDateTime = Collections.singletonMap("value", ZonedDateTime.of(2022, 10, 5, 14, 0, 0, 0, ZoneId.of("Europe/Rome")));
        Map<String, Object> mapBadString = Collections.singletonMap("zone", "Bad/ZoneName");
        Map<String, Object> mapNested = Collections.singletonMap("zone", Collections.singletonMap("id", "Europe/Paris"));
        return Stream.of(Arguments.of("Map with key \"zone\" (string)", mapZoneString, DEFAULT_CONVERTER, null, ZoneId.of("Asia/Tokyo")), Arguments.of("Map with key \"id\" (string)", mapIdString, DEFAULT_CONVERTER, null, ZoneId.of("Europe/London")), Arguments.of("Map with key \"value\" (ZoneId)", mapValueZoneId, DEFAULT_CONVERTER, null, ZoneId.of("America/Los_Angeles")), Arguments.of("Map with key \"_v\" (ZoneId)", mapVZoneId, DEFAULT_CONVERTER, null, ZoneId.of("UTC")), Arguments.of("Map with multiple recognised keys – priority order", mapMultiple, DEFAULT_CONVERTER, null, ZoneId.of("Asia/Tokyo")), Arguments.of("Map with recognised key mapping to null", mapNullValue, DEFAULT_CONVERTER, null, null), Arguments.of("Empty map – should throw IllegalArgumentException", mapEmpty, DEFAULT_CONVERTER, IllegalArgumentException.class, null), Arguments.of("Map with unsupported value type (Integer)", mapUnsupported, DEFAULT_CONVERTER, IllegalArgumentException.class, null), Arguments.of("Map with TimeZone value", mapTimeZone, DEFAULT_CONVERTER, null, ZoneId.of("America/Los_Angeles")), Arguments.of("Map with ZoneOffset value", mapZoneOffset, DEFAULT_CONVERTER, null, ZoneOffset.ofHours(2)), Arguments.of("Map with ZonedDateTime value", mapZonedDateTime, DEFAULT_CONVERTER, null, ZoneId.of("Europe/Rome")), Arguments.of("Map with malformed zone string – DateTimeException", mapBadString, DEFAULT_CONVERTER, DateTimeException.class, null), Arguments.of("Map with nested map value – IllegalArgumentException", mapNested, DEFAULT_CONVERTER, IllegalArgumentException.class, null));
    }

    @Test
    void shouldReturnSameInstanceWhenSourceIsAlreadyZoneId() {
        ZoneId source = ZoneId.of("UTC");
        ZoneId result = MapConversions.toZoneId(source, converter);
        assertSame(source, result, "When the source is already a ZoneId it should be returned unchanged");
    }

    @Test
    void shouldConvertMapWithKeyZone() {
        Map<String, Object> map = new HashMap<>();
        map.put("zone", "America/Los_Angeles");
        ZoneId result = MapConversions.toZoneId(map, converter);
        assertEquals(ZoneId.of("America/Los_Angeles"), result);
    }

    @Test
    void shouldConvertMapWithKeyValue() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "Europe/Paris");
        ZoneId result = MapConversions.toZoneId(map, converter);
        assertEquals(ZoneId.of("Europe/Paris"), result);
    }

    @Test
    void shouldConvertMapWithKeyV() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "Asia/Tokyo");
        ZoneId result = MapConversions.toZoneId(map, converter);
        assertEquals(ZoneId.of("Asia/Tokyo"), result);
    }

    @Test
    void shouldConvertMapWithKeyId() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", "UTC");
        ZoneId result = MapConversions.toZoneId(map, converter);
        assertEquals(ZoneId.of("UTC"), result);
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        ZoneId result = MapConversions.toZoneId(null, converter);
        assertNull(result, "Null source should result in null ZoneId");
    }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("directAndSimpleConversionProvider")
//     void directAndSimpleConversions(String description, Object from, Converter conv, Class<?> expectedException, ZoneId expectedZone) {
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> MapConversions.toZoneId(from, conv));
//         } else {
//             ZoneId result = MapConversions.toZoneId(from, conv);
//             assertEquals(expectedZone, result);
//         }
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("mapBasedConversionProvider")
//     void mapBasedConversions(String description, Map<String, Object> map, Converter conv, Class<?> expectedException, ZoneId expectedZone) {
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> MapConversions.toZoneId(map, conv));
//         } else {
//             ZoneId result = MapConversions.toZoneId(map, conv);
//             assertEquals(expectedZone, result);
//         }
//     }

    @Test
    void conversionFromTimeZone() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        ZoneId result = MapConversions.toZoneId(tz, converter);
        assertEquals(ZoneId.of("America/New_York"), result);
    }

    @Test
    void conversionFromZoneOffset() {
        ZoneOffset offset = ZoneOffset.ofHours(-5);
        ZoneId result = MapConversions.toZoneId(offset, converter);
        assertSame(offset, result, "ZoneOffset extends ZoneId and should be returned unchanged");
    }

    @Test
    void conversionFromZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 3, 15, 12, 30, 0, 0, ZoneId.of("Europe/Berlin"));
        ZoneId result = MapConversions.toZoneId(zdt, converter);
        assertEquals(ZoneId.of("Europe/Berlin"), result);
    }

    @Test
    void invalidStringThrowsDateTimeException() {
        assertThrows(DateTimeException.class, () -> MapConversions.toZoneId("Invalid/Zone", converter), "Unrecognised zone string should cause a DateTimeException");
    }

    @Test
    void nullConverterWithValidSourceThrowsNPE() {
        ZoneId src = ZoneId.of("Europe/Paris");
        assertThrows(NullPointerException.class, () -> MapConversions.toZoneId(src, null), "Null Converter should cause NPE even when source is valid");
    }

    @Test
    void nullConverterWithMapSourceThrowsNPE() {
        Map<String, Object> map = Collections.singletonMap("zone", "Asia/Tokyo");
        assertThrows(NullPointerException.class, () -> MapConversions.toZoneId(map, null), "Null Converter should cause NPE for map source");
    }

    @Test
    void unsupportedBooleanThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toZoneId(true, converter), "Boolean source should trigger IllegalArgumentException");
    }

    @Test
    void unsupportedCharSequenceThrowsIllegalArgumentException() {
        StringBuilder sb = new StringBuilder("Europe/London");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toZoneId(sb, converter), "StringBuilder (non‑String CharSequence) should trigger IllegalArgumentException");
    }
}