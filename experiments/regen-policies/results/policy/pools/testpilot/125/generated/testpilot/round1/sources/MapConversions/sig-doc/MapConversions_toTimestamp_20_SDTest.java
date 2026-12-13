package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link MapConversions#toTimestamp(Object, Converter)}.
 */
public class MapConversions_toTimestamp_20_SDTest {

    @Test
    public void testToTimestamp() {
        // Build a map that contains a date, a time without nanosecond resolution,
        // and a separate "nanos" entry. The expected result is that the nanos value
        // is added to the millisecond part derived from the time string.
        Map<String, Object> map = new CompactMap<>();
        map.put("date", "2023-01-02");               // yyyy‑MM‑dd
        map.put("time", "03:04:05.006");            // HH:mm:ss.SSS (no nanos)
        map.put("nanos", 123_456_789);              // extra nanoseconds to be added

        // A dummy Converter that simply returns the supplied argument unchanged.
        // This is sufficient because MapConversions performs the necessary parsing
        // itself for the simple String values we provide.
        Converter dummyConverter = Mockito.mock(Converter.class);
        Mockito.when(dummyConverter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Perform the conversion.
        Timestamp actual = MapConversions.toTimestamp(map, dummyConverter);

        // Expected timestamp: 2023‑01‑02 03:04:05.129456789
        //   - The ".006" from the time string gives 6 ms = 6 000 000 ns.
        //   - Adding the "nanos" value (123 456 789 ns) yields 129 456 789 ns,
        //     i.e. 129 ms and 456 789 ns.
        Timestamp expected = Timestamp.valueOf("2023-01-02 03:04:05.129456789");

        // Verify the whole Timestamp matches (date, time, nanos).
        assertEquals("Timestamp value does not match expected", expected, actual);

        // Additionally verify the nanosecond component explicitly.
        assertThat("Nanosecond component is incorrect", actual.getNanos(), is(129_456_789));
    }
}
