package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Date;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalDateTimeConversions_toDate_13_SBTest {

    @Test
    public void testToDate() {
        // Arrange: mock a Converter that pretends to convert any input to a known epoch‑millis value
        Converter converter = Mockito.mock(Converter.class);
        final long expectedMillis = 1622505600000L; // 2021‑06‑01T00:00:00Z
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        Object dummyInput = new Object();

        // Act: invoke the method under test
        Date result = LocalDateTimeConversions.toDate(dummyInput, converter);

        // Assert: the returned Date should wrap the stubbed epoch‑millis value
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should represent the mocked epoch milliseconds",
                     expectedMillis, result.getTime());

        // Verify that the converter was asked to convert the original object to Long
        Mockito.verify(converter).convert(dummyInput, Long.class);
    }
}
