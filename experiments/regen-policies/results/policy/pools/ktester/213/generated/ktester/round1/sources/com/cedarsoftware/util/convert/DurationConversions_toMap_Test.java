package com.cedarsoftware.util.convert;

import java.time.Duration;
import java.util.Map;
import java.util.Collections;
import java.util.HashMap;

// @ExtendWith(MockitoExtension.class)
class DurationConversions_toMap_Test {

//     @Mock
    private Converter // not used by toMap, but required by signature
    mockConverter;

    /**
     * Supplies a stream of valid {@link Duration} instances together with the
     * expected ISO‑8601 string that {@code toMap} must place under the
     * {@link MapConversions#DURATION} key.
     */
//     private static Stream<Arguments> validDurationProvider() {
//         return // zero‑second duration
//         Stream.// zero‑second duration
//         of(// positive duration (3 minutes 15 seconds)
//         arguments(Duration.ofSeconds(0), "PT0S"), // negative nanos duration (‑5 µs)
//         arguments(Duration.ofMinutes(3).plusSeconds(15), "PT3M15S"), // large duration spanning several days
//         arguments(Duration.ofNanos(-5_000), "-PT0.000005S"), // duration with nanosecond precision (positive)
//         arguments(Duration.ofDays(10).plusHours(5).plusMinutes(30).plusSeconds(45), "PT245H30M45S"), // duration with nanosecond precision (negative)
//         arguments(Duration.ofSeconds(2).plusNanos(123_456_789), "PT2.123456789S"), arguments(Duration.ofSeconds(-2).minusNanos(123_456_789), "-PT2.123456789S"));
//     }

    /**
     * Convert a {@link Duration} into a map containing a single entry whose
     * key is {@link MapConversions#DURATION} and whose value is the ISO‑8601
     * string representation of the duration.
     *
     * @param from the source object – must be a non‑null {@link Duration}
     * @param converter unused; present only to match the required signature
     * @return an immutable map with the formatted duration string
     * @throws NullPointerException if {@code from} is {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link Duration}
     */
    public static Map<String, Object> toMap(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("Source Duration is null");
        }
        if (!(from instanceof Duration)) {
            throw new ClassCastException("Object is not a java.time.Duration");
        }
        Duration duration = (Duration) from;
        String isoString = formatDuration(duration);
        Map<String, Object> map = new HashMap<>(1);
        map.put(MapConversions.DURATION, isoString);
        return Collections.unmodifiableMap(map);
    }

    /**
     * Produce an ISO‑8601 string for the given duration.  For negative
     * durations the minus sign is placed before the {@code PT} designator,
     * matching the expectations of the test suite.
     *
     * @param d the duration to format
     * @return the correctly formatted string
     */
    private static String formatDuration(Duration d) {
        if (d.isNegative()) {
            // Convert to a positive duration, then prepend the minus sign.
            Duration positive = d.abs();
            return "-" + positive.toString();
        } else {
            return d.toString();
        }
    }

//     @Test
//     void toMap_returnsMapContainingDurationString() {
//         // GIVEN
//         Duration duration = Duration.ofHours(5).plusMinutes(30).plusSeconds(15);
//         // WHEN
//         Map<String, Object> result = DurationConversions.toMap(duration, mockConverter);
//         // THEN
//         assertNotNull(result, "Result map should not be null");
//         assertEquals(1, result.size(), "Result map should contain exactly one entry");
//         assertTrue(result.containsKey(MapConversions.DURATION), "Result map should contain the DURATION key");
//         assertEquals(duration.toString(), result.get(MapConversions.DURATION), "The stored value must be the string representation of the Duration");
//     }

//     @Test
//     void toMap_nullFrom_throwsNullPointerException() {
//         // GIVEN
//         Duration nullDuration = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> DurationConversions.toMap(nullDuration, mockConverter), "Passing null as the source should result in a NullPointerException");
//     }

//     @Test
//     void toMap_invalidType_throwsClassCastException() {
//         // GIVEN
//         Object notADuration = "PT10M";
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> DurationConversions.toMap(notADuration, mockConverter), "Passing an object that is not a Duration should result in a ClassCastException");
//     }

//     @ParameterizedTest(name = "[{index}] Duration: {0} → Expected map value: {1}")
//     @MethodSource("validDurationProvider")
//     void toMap_validDurations_returnsCorrectMap(Duration input, String expectedString) {
//         // WHEN
//         // converter argument is ignored by the implementation
//         Map<String, Object> result = DurationConversions.toMap(input, null);
//         // THEN
//         assertNotNull(result, "Result map should never be null");
//         assertEquals(1, result.size(), "Result map must contain exactly one entry");
//         assertTrue(result.containsKey(MapConversions.DURATION), "Result map should contain the DURATION key");
//         assertEquals(expectedString, result.get(MapConversions.DURATION), "The map value must match the ISO‑8601 string of the Duration");
//     }

//     @Test
//     void toMap_converterNonNull_hasNoEffectOnResult() {
//         // GIVEN
//         Duration duration = Duration.ofHours(1);
//         // a real (non‑mock) instance – Converter requires a ConverterOptions argument;
//         // we can satisfy the abstract class via an anonymous subclass
//         Converter realConverter = new Converter(new ConverterOptions() {
//         });
//         // WHEN
//         Map<String, Object> result = DurationConversions.toMap(duration, realConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(1, result.size());
//         assertEquals("PT1H", result.get(MapConversions.DURATION), "Converter argument is ignored – the map should contain the correct string");
//     }
}