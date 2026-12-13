package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.OffsetTime;
import java.time.ZoneOffset;

public class OffsetTimeConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter (not used by the method under test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – null input should return null
        assertNull(OffsetTimeConversions.toString(null, mockConverter));

        // Act – convert a known OffsetTime instance
        OffsetTime offsetTime = OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(1));
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);

        // Assert – the string representation must match ISO‑8601 format without fraction
        assertEquals("10:15:30+01:00", result);

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
