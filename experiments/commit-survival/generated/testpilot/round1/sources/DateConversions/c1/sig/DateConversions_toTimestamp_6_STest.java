package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toTimestamp(Object, Converter)}.
 */
public class DateConversions_toTimestamp_6_STest {

    @Test
    public void testToTimestamp() {
        // 1. Convert a java.util.Date – the resulting Timestamp should have the same epoch millis.
        Date date = new Date(1_620_000_000_000L); // 2021‑05‑03T00:00:00Z
        Timestamp tsFromDate = DateConversions.toTimestamp(date, null);
        assertNotNull("Timestamp should not be null when converting a Date", tsFromDate);
        assertEquals("Timestamp millis should match Date millis", date.getTime(), tsFromDate.getTime());

        // 2. Pass an existing Timestamp – the method should return the same instance.
        Timestamp originalTs = new Timestamp(1_620_001_234_567L);
        Timestamp tsFromTs = DateConversions.toTimestamp(originalTs, null);
        assertSame("When a Timestamp is supplied it should be returned unchanged", originalTs, tsFromTs);

        // 3. Use a mock Converter for a type that DateConversions does not handle directly.
        Object customObj = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Timestamp expectedTs = new Timestamp(999L);
        // The mock is expected to be called with the custom object and the target class Timestamp.
        Mockito.when(mockConverter.convert(customObj, Timestamp.class)).thenReturn(expectedTs);

        Timestamp tsFromCustom = DateConversions.toTimestamp(customObj, mockConverter);
        assertSame("Result should be the Timestamp returned by the mock Converter", expectedTs, tsFromCustom);
        Mockito.verify(mockConverter).convert(customObj, Timestamp.class);
    }
}
