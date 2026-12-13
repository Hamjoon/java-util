package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link LocalDateConversions#toTimestamp(Object, Converter)}.
 */
public class LocalDateConversions_toTimestamp_8_STest {

    @Test
    public void testToTimestamp() {
        // --------------------------------------------------------------------
        // Arrange – a mock Converter that simply returns the supplied value
        // --------------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        // The conversion library may call convertIfNecessary(Object, Class) – return the source unchanged.
        Mockito.when(converter.convertIfNecessary(Mockito.any(), Mockito.any(Class.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // --------------------------------------------------------------------
        // 1. Convert a LocalDateTime to Timestamp
        // --------------------------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 14, 15, 9, 26, 123_000_000); // 123 ms
        long expectedMillis = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        Timestamp tsFromLdt = LocalDateConversions.toTimestamp(ldt, converter);
        assertNotNull("Timestamp from LocalDateTime should not be null", tsFromLdt);
        assertEquals("Timestamp from LocalDateTime has wrong epoch millis", expectedMillis, tsFromLdt.getTime());

        // --------------------------------------------------------------------
        // 2. Convert a java.util.Date to Timestamp
        // --------------------------------------------------------------------
        Date utilDate = new Date(1_600_000_000_000L); // a fixed epoch ms value
        Timestamp tsFromDate = LocalDateConversions.toTimestamp(utilDate, converter);
        assertNotNull("Timestamp from java.util.Date should not be null", tsFromDate);
        assertEquals("Timestamp from java.util.Date has wrong epoch millis", utilDate.getTime(), tsFromDate.getTime());

        // --------------------------------------------------------------------
        // 3. Pass an existing java.sql.Timestamp – should be returned unchanged (or equal)
        // --------------------------------------------------------------------
        Timestamp originalTs = new Timestamp(2_000_000_000_000L);
        Timestamp tsFromTimestamp = LocalDateConversions.toTimestamp(originalTs, converter);
        assertNotNull("Resulting Timestamp should not be null", tsFromTimestamp);
        // The conversion may return the same instance or an equal one; we check equality of time.
        assertEquals("Timestamp from Timestamp has wrong epoch millis", originalTs.getTime(), tsFromTimestamp.getTime());
        // If the implementation returns the same object, this will also succeed.
        // (We do not assert identity because the contract does not guarantee it.)
    }
}
