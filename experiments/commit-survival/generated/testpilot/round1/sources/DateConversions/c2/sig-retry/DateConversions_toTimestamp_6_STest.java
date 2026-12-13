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
        // 1️⃣ Convert a java.util.Date – the resulting Timestamp must have the same epoch millis.
        Date date = new Date(1_620_000_000_000L);               // 2021‑05‑03T00:00:00Z
        Timestamp tsFromDate = DateConversions.toTimestamp(date, null);
        assertNotNull("Timestamp should not be null when converting a Date", tsFromDate);
        assertEquals("Timestamp millis should match the Date millis",
                date.getTime(), tsFromDate.getTime());

        // 2️⃣ Pass an existing Timestamp – the method should return a Timestamp with the same value.
        //    The implementation creates a new instance, so we compare the value rather than identity.
        Timestamp originalTs = new Timestamp(1_620_001_234_567L);
        Timestamp tsFromTs = DateConversions.toTimestamp(originalTs, null);
        assertNotNull("Result should not be null when a Timestamp is supplied", tsFromTs);
        assertEquals("When a Timestamp is supplied it should have the same epoch millis",
                originalTs.getTime(), tsFromTs.getTime());

        // 3️⃣ Use a mock Converter for a type that DateConversions does not handle directly.
        //    The mock will be asked to convert the object to a Timestamp and should be returned.
        Object customObj = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Timestamp expectedTs = new Timestamp(999L);
        Mockito.when(mockConverter.convert(customObj, Timestamp.class)).thenReturn(expectedTs);

        Timestamp tsFromCustom = DateConversions.toTimestamp(customObj, mockConverter);
        assertSame("Result should be the Timestamp supplied by the mock Converter", expectedTs, tsFromCustom);
        Mockito.verify(mockConverter).convert(customObj, Timestamp.class);
    }
}
