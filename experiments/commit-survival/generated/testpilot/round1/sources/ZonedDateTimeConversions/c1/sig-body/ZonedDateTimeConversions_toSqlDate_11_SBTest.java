package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Date;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ZonedDateTimeConversions_toSqlDate_11_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange – a known epoch‑millis value and a mock Converter that returns it for any input
        long epochMillis = 1622505600000L; // 2021‑06‑01T00:00:00Z
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenReturn(epochMillis);

        // Act – invoke the method under test
        Date result = ZonedDateTimeConversions.toSqlDate("any input", converter);

        // Assert – the returned java.sql.Date must wrap the same epoch‑millis value
        assertEquals(new Date(epochMillis), result);
    }
}
