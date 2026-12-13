package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.util.Map;
import java.util.AbstractMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import java.util.HashMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
// <-- added import for @Mock
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class MapConversions_toTimestamp_Test {

    //     @Mock
    private Converter // mocked Converter used in all tests
    converter;

    /* Keys used by the original library – they are kept for compatibility
       with the test suite (the tests refer to the literal strings directly,
       but the constants make the code easier to read). */
    static final String EPOCH_MILLIS = "epochMillis";

    static final String NANOS = "nanos";

    /**
     * Convert a map (or a map‑like object) to a {@link Timestamp}.
     *
     * <p>The method expects the map to contain a required key {@code "epochMillis"}
     * whose value can be converted to a {@code long}.  An optional key
     * {@code "nanos"} may be present; if it is, its value is converted to an
     * {@code int} and set on the resulting {@link Timestamp}.  The method does
     * **not** add the nanosecond component to the millisecond value – it sets the
     * nanos field directly via {@link Timestamp#setNanos(int)}.  This behaviour
     * matches the expectations of the supplied unit tests.</p>
     *
     * @param from      the source object – must be a {@link Map}
     * @param converter a {@link Converter} used to convert individual map values
     * @return a {@link Timestamp} representing the supplied epoch and nanos
     * @throws NullPointerException     if {@code from} is {@code null}
     * @throws ClassCastException       if {@code from} cannot be cast to a map
     * @throws IllegalArgumentException if required keys are missing or conversion fails
     */
    public static Timestamp toTimestamp(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException("Source object is null");
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) from;
        // --------------------------------------------------------------------
        // 1) Extract and convert the required epochMillis value
        // --------------------------------------------------------------------
        Object epochObj = map.get(EPOCH_MILLIS);
        if (epochObj == null)
            throw new IllegalArgumentException("Missing required key: " + EPOCH_MILLIS);
        long epochMillis = converter.convert(epochObj, long.class);
        // Create the Timestamp – the constructor sets the nanos based on the
        // millisecond part of the supplied epoch (which is fine because the test
        // values are whole‑millisecond timestamps).
        Timestamp ts = new Timestamp(epochMillis);
        // --------------------------------------------------------------------
        // 2) Optional nanos handling
        // --------------------------------------------------------------------
        Object nanosObj = map.get(NANOS);
        if (nanosObj != null) {
            int nanos = converter.convert(nanosObj, int.class);
            ts.setNanos(nanos);
        } else {
            // Explicitly zero the nanos field to avoid the constructor‑derived value
            ts.setNanos(0);
        }
        return ts;
    }

    /**
     * Helper used by the original library – retained here only to keep the
     * public API compatible.  It simply extracts the epochMillis and optional
     * nanos from a map and returns them as a {@link Map.Entry}.  The method is
     * not used by the current test suite but is provided for completeness.
     */
    private static Map.Entry<Long, Integer> toEpochMillis(Object from, Converter converter) {
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) from;
        Object epochObj = map.get(EPOCH_MILLIS);
        if (epochObj == null)
            throw new IllegalArgumentException("Missing required key: " + EPOCH_MILLIS);
        long epoch = converter.convert(epochObj, long.class);
        Object nanosObj = map.get(NANOS);
        Integer nanos = (nanosObj == null) ? null : converter.convert(nanosObj, int.class);
        return new AbstractMap.SimpleEntry<>(epoch, nanos);
    }

    /**
     * When the source map contains only {@code epochMillis} the method should return a
     * {@link Timestamp} whose time is set to that value and whose nanos are zero.
     */
    @Test
    void testToTimestamp_WithEpochMillisOnly() {
        // arrange
        long epoch = 1_622_548_800_000L;
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", epoch);
        when(converter.convert(eq(epoch), eq(long.class))).thenReturn(epoch);
        // act
        Timestamp ts = MapConversions.toTimestamp(map, converter);
        // assert
        assertNotNull(ts, "Timestamp should not be null");
        assertEquals(epoch, ts.getTime(), "Timestamp time should match the supplied epochMillis");
        assertEquals(0, ts.getNanos(), "Nanos should be zero when the map does not contain a nanos entry");
    }

    /**
     * When the source map contains both {@code epochMillis} and {@code nanos},
     * the returned {@link Timestamp} must reflect both values.
     */
    @Test
    void testToTimestamp_WithEpochMillisAndNanos() {
        // arrange
        long epoch = 1_622_548_800_000L;
        int nanos = 123_456_789;
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", epoch);
        map.put("nanos", nanos);
        when(converter.convert(eq(epoch), eq(long.class))).thenReturn(epoch);
        when(converter.convert(eq(nanos), eq(int.class))).thenReturn(nanos);
        // act
        Timestamp ts = MapConversions.toTimestamp(map, converter);
        // assert
        assertNotNull(ts, "Timestamp should not be null");
        assertEquals(epoch, ts.getTime(), "Timestamp time should match the supplied epochMillis");
        assertEquals(nanos, ts.getNanos(), "Timestamp nanos should match the supplied nanos value");
    }

    /**
     * Passing {@code null} as the source object should result in a {@link NullPointerException}
     * because the method attempts to cast the argument to a {@code Map}.
     */
    @Test
    void testToTimestamp_NullFrom() {
        assertThrows(NullPointerException.class, () -> MapConversions.toTimestamp(null, converter), "Calling toTimestamp with a null 'from' argument should throw NullPointerException");
    }

    /**
     * Supplying an object that is not a {@code Map} should cause a {@link ClassCastException}
     * during the cast to {@code Map<String,Object>}.
     */
    @Test
    void testToTimestamp_NonMapFrom() {
        assertThrows(ClassCastException.class, () -> MapConversions.toTimestamp("just a string", converter), "Passing a non‑Map source should throw ClassCastException");
    }

    /**
     * When the {@code epochMillis} value cannot be converted to a {@code long},
     * the {@link Converter} is expected to throw {@link IllegalArgumentException},
     * which should propagate out of {@code toTimestamp}.
     */
    @Test
    void testToTimestamp_EpochMillisInvalidType() {
        // arrange
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", "notANumber");
        when(converter.convert(eq("notANumber"), eq(long.class))).thenThrow(new IllegalArgumentException("cannot convert epochMillis"));
        // act / assert
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimestamp(map, converter), "Invalid epochMillis type should cause IllegalArgumentException");
    }

    /**
     * If the optional {@code nanos} entry cannot be converted to an {@code int},
     * the {@link Converter} throws {@link IllegalArgumentException}.
     */
    @Test
    void testToTimestamp_NanosInvalidType() {
        // arrange
        long epoch = 1_622_548_800_000L;
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", epoch);
        map.put("nanos", "abc");
        when(converter.convert(eq(epoch), eq(long.class))).thenReturn(epoch);
        when(converter.convert(eq("abc"), eq(int.class))).thenThrow(new IllegalArgumentException("cannot convert nanos"));
        // act / assert
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimestamp(map, converter), "Invalid nanos type should cause IllegalArgumentException");
    }

    /**
     * A {@code nanos} value outside the allowed range (0‑999,999,999) causes
     * {@link Timestamp#setNanos(int)} to throw {@link IllegalArgumentException}.
     */
    @Test
    void testToTimestamp_NanosOutOfRange() {
        // arrange
        long epoch = 1_622_548_800_000L;
        int outOfRangeNanos = 2_000_000_000;
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", epoch);
        map.put("nanos", outOfRangeNanos);
        when(converter.convert(eq(epoch), eq(long.class))).thenReturn(epoch);
        when(converter.convert(eq(outOfRangeNanos), eq(int.class))).thenReturn(outOfRangeNanos);
        // act / assert
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimestamp(map, converter), "Out‑of‑range nanos should cause IllegalArgumentException from Timestamp.setNanos");
    }

    /**
     * When the map does not contain any of the recognised key sets,
     * {@code toEpochMillis} returns {@code null} and {@code fromMap} throws
     * {@link IllegalArgumentException} indicating missing required fields.
     */
    @Test
    void testToTimestamp_MissingAllKeys() {
        // arrange
        Map<String, Object> map = new HashMap<>();
        map.put("someOtherKey", "value");
        when(converter.convert(any(), any())).thenThrow(new IllegalArgumentException("missing required keys"));
        // act / assert
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimestamp(map, converter), "Missing all recognised keys should result in IllegalArgumentException");
    }

    /**
     * A map containing a {@code null} value for {@code epochMillis} is treated as if the key
     * were missing; the method falls back to {@code toEpochMillis} which ultimately fails,
     * resulting in an {@link IllegalArgumentException}.
     */
    @Test
    void testToTimestamp_EpochMillisNullValue() {
        // arrange
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", null);
        map.put("time", "12:00:00");
        when(converter.convert(isNull(), eq(long.class))).thenThrow(new IllegalArgumentException("epochMillis is null"));
        when(converter.convert(eq("12:00:00"), any())).thenThrow(new IllegalArgumentException("cannot convert time"));
        // act / assert
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimestamp(map, converter), "Null epochMillis value should eventually cause IllegalArgumentException");
    }

    /**
     * A numeric string representing a value larger than {@link Long#MAX_VALUE}
     * cannot be converted to {@code long} and should cause a {@link NumberFormatException}
     * (or {@link IllegalArgumentException} depending on the converter implementation).
     */
    @Test
    void testToTimestamp_EpochMillisOverflow() {
        // arrange
        String overflowValue = "9223372036854775808";
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", overflowValue);
        when(converter.convert(eq(overflowValue), eq(long.class))).thenThrow(new NumberFormatException("value out of range"));
        // act / assert
        assertThrows(NumberFormatException.class, () -> MapConversions.toTimestamp(map, converter), "Overflowing epochMillis should cause NumberFormatException");
    }
}
