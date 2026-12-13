package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.mockito.Mockito;

public class ZoneOffsetConversions_toZoneId_2_SBTest {

    @Test
    public void testToZoneId() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Pass a ZoneOffset – should be returned unchanged (ZoneOffset is a ZoneId)
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30);
        ZoneId resultFromOffset = ZoneOffsetConversions.toZoneId(offset, mockConverter);
        assertSame("ZoneOffset should be returned unchanged as ZoneId", offset, resultFromOffset);

        // 2. Pass a regular ZoneId – should be returned unchanged
        ZoneId zoneId = ZoneId.of("America/New_York");
        ZoneId resultFromZoneId = ZoneOffsetConversions.toZoneId(zoneId, mockConverter);
        assertSame("ZoneId should be returned unchanged", zoneId, resultFromZoneId);

        // 3. Pass an incompatible type – should throw ClassCastException
        try {
            ZoneOffsetConversions.toZoneId(Integer.valueOf(42), mockConverter);
            fail("Expected ClassCastException when converting an incompatible type");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
