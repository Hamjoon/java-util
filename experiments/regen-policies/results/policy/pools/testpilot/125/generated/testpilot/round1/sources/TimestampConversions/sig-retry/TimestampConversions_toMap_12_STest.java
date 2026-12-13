package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.ZoneId;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class TimestampConversions_toMap_12_STest {

    @Test
    public void testToMap() {
        // Arrange – create a deterministic Timestamp
        long epochMillis = 1_600_000_000_000L;          // 2020‑09‑13T12:26:40Z
        int nanos = 123_456_789;                       // extra nanoseconds within the second
        Timestamp ts = new Timestamp(epochMillis);
        ts.setNanos(nanos);

        // Mock a Converter that returns a non‑null ConverterOptions (required by the
        // implementation of TimestampConversions.toMap). The options only need a valid
        // ZoneId – we use UTC for determinism.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act – invoke the conversion
        Map<String, Object> result = TimestampConversions.toMap(ts, mockConverter);

        // Assert – the result must be a map (CompactMap is the expected implementation)
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Resulting map should be an instance of CompactMap",
                result instanceof CompactMap);

        // The map must contain the expected keys with the correct values
        assertThat("Map should contain the timestamp's epoch milliseconds",
                result, hasEntry(equalTo("time"), (Object) ts.getTime()));
        assertThat("Map should contain the timestamp's nanosecond component",
                result, hasEntry(equalTo("nanos"), (Object) ts.getNanos()));

        // No unexpected keys – allow for possible extra metadata (e.g., "class") but
        // ensure at least the two required entries are present.
        assertThat("Map must contain at least the required entries",
                result.keySet(), hasItems("time", "nanos"));
    }
}
