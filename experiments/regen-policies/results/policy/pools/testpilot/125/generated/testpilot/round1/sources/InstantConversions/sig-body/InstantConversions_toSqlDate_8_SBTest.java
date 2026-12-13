package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Date;

public class InstantConversions_toSqlDate_8_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: create a mock Converter that pretends to convert any input to a known epoch millis
        Converter mockConverter = Mockito.mock(Converter.class);
        long expectedMillis = 1622548800000L; // 2021‑06‑01T12:00:00Z
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        // Act: invoke the method under test
        Date result = InstantConversions.toSqlDate("any input", mockConverter);

        // Assert: the returned java.sql.Date must wrap the expected milliseconds
        assertEquals(new Date(expectedMillis), result);

        // Verify that the converter was actually asked to convert to Long
        Mockito.verify(mockConverter).convert(Mockito.any(), Mockito.eq(Long.class));
    }
}
