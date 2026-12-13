package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class DoubleConversions_toTimestamp_10_STest {

    @Test
    public void testToTimestamp() {
        // 1️⃣  Double → Timestamp (the double is interpreted as seconds, not milliseconds)
        // 1622548800.123 seconds = 2021‑06‑01 00:00:00.123 UTC
        Double doubleSeconds = 1_622_548_800.123; // seconds
        Timestamp tsFromDouble = DoubleConversions.toTimestamp(doubleSeconds, null);
        assertNotNull(tsFromDouble);
        long expectedMillis = (long) (doubleSeconds * 1_000L);
        assertEquals("The double value should be interpreted as seconds and converted to milliseconds",
                expectedMillis, tsFromDouble.getTime());

        // 2️⃣  Timestamp → Timestamp (should return the same instance)
        Timestamp original = new Timestamp(1_622_548_800_123L);
        Timestamp tsFromTimestamp = DoubleConversions.toTimestamp(original, null);
        assertSame("When the source is already a Timestamp the same instance must be returned",
                original, tsFromTimestamp);

        // 3️⃣  String → Timestamp via Converter (mocked)
        String dateString = "2021-06-01 00:00:00.123";
        Timestamp expected = new Timestamp(1_622_548_800_123L);
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(dateString, Timestamp.class)).thenReturn(expected);

        Timestamp tsFromString = DoubleConversions.toTimestamp(dateString, mockConverter);
        assertNotNull(tsFromString);
        assertSame("Converter should be used for unknown source types", expected, tsFromString);
        verify(mockConverter, times(1)).convert(dateString, Timestamp.class);
    }
}
