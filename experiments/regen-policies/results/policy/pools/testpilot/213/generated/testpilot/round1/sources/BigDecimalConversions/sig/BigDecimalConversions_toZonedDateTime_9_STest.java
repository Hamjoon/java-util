package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import org.mockito.Mockito;

public class BigDecimalConversions_toZonedDateTime_9_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a ZonedDateTime instance and a mock Converter (not used for this path)
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("UTC")).withNano(0);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion method
        ZonedDateTime result = BigDecimalConversions.toZonedDateTime(now, mockConverter);

        // Assert: the method should return the same instance when the input is already a ZonedDateTime
        assertSame("When the source object is a ZonedDateTime, the same instance should be returned",
                   now, result);
    }
}
