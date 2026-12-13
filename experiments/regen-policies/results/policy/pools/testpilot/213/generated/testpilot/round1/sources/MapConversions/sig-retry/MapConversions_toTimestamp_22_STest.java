package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Date;

import static org.junit.Assert.*;

public class MapConversions_toTimestamp_22_STest {

    @Test
    public void testToTimestamp() {
        // Create a mock Converter that will be used for all calls.
        // For the cases where we do not explicitly stub a conversion,
        // Mockito will return null, which is acceptable because the
        // MapConversions implementation only calls the converter when it
        // cannot handle the source type itself.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should return null (no converter needed)
        // Pass the mock converter to avoid a NPE inside MapConversions.
        assertNull("Null source should produce null Timestamp",
                MapConversions.toTimestamp(null, mockConverter));

        // 2. java.util.Date should be converted to a Timestamp with the same epoch milliseconds
        long epochMillis = 1609459200123L; // 2021‑01‑01 00:00:00.123 UTC
        Date date = new Date(epochMillis);
        Timestamp tsFromDate = MapConversions.toTimestamp(date, mockConverter);
        assertNotNull("Timestamp from Date must not be null", tsFromDate);
        assertEquals("Timestamp should preserve the Date's epoch milliseconds",
                epochMillis, tsFromDate.getTime());

        // 3. Non‑directly supported type (e.g., String) should be delegated to the supplied Converter
        String stringInput = "2022-02-02 10:20:30.400";
        Timestamp expectedTimestamp = new Timestamp(1643793630400L); // corresponds to the above string
        Mockito.when(mockConverter.convert(stringInput, Timestamp.class)).thenReturn(expectedTimestamp);

        Timestamp tsFromString = MapConversions.toTimestamp(stringInput, mockConverter);
        assertNotNull("Timestamp from String must not be null", tsFromString);
        assertEquals("Timestamp returned by mock converter must be used",
                expectedTimestamp, tsFromString);

        // Verify that the mock converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(stringInput, Timestamp.class);
    }
}
