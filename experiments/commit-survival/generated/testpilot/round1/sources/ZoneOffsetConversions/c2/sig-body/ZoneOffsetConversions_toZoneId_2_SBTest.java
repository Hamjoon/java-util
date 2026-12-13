package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.ZoneId;
import java.time.ZoneOffset;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ZoneOffsetConversions_toZoneId_2_SBTest {

    @Test
    public void testToZoneId() {
        // -----------------------------------------------------------------
        // 1. When the source object is already a ZoneId (ZoneOffset extends ZoneId)
        //    the method should simply return the same instance and must NOT
        //    invoke the supplied Converter.
        // -----------------------------------------------------------------
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 0);
        Converter converterMock1 = mock(Converter.class);

        ZoneId resultFromOffset = ZoneOffsetConversions.toZoneId(offset, converterMock1);
        assertSame("Should return the original ZoneOffset instance", offset, resultFromOffset);
        // No interaction with the converter is expected.
        verifyZeroInteractions(converterMock1);

        // -----------------------------------------------------------------
        // 2. When the source object is NOT a ZoneId the method should delegate
        //    to the Converter, asking it to convert the value to a ZoneId.
        // -----------------------------------------------------------------
        String zoneString = "UTC";
        ZoneId expectedZoneId = ZoneId.of("UTC");
        Converter converterMock2 = mock(Converter.class);
        // Define the behaviour of the mock: convert(String, ZoneId.class) -> expectedZoneId
        when(converterMock2.convert(zoneString, ZoneId.class)).thenReturn(expectedZoneId);

        ZoneId resultFromString = ZoneOffsetConversions.toZoneId(zoneString, converterMock2);
        assertSame("Converter should supply the ZoneId for a non‑ZoneId input", expectedZoneId, resultFromString);
        // Verify that the converter was called exactly once with the correct arguments.
        verify(converterMock2, times(1)).convert(zoneString, ZoneId.class);
        verifyNoMoreInteractions(converterMock2);
    }
}
