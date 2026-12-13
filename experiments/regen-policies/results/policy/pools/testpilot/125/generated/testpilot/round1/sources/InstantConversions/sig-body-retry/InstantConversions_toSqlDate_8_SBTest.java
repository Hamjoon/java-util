package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Date;
import java.time.Instant;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

public class InstantConversions_toSqlDate_8_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: create a mock Converter that pretends to convert any input to a known Instant
        Converter mockConverter = Mockito.mock(Converter.class);
        long expectedMillis = 1622548800000L; // 2021‑06‑01T12:00:00Z
        Instant expectedInstant = Instant.ofEpochMilli(expectedMillis);
        Mockito.when(mockConverter.convert(any(), eq(Instant.class)))
               .thenReturn(expectedInstant);

        // Act: invoke the method under test
        Date result = InstantConversions.toSqlDate("any input", mockConverter);

        // Assert: the returned java.sql.Date must wrap the expected milliseconds
        assertEquals(new Date(expectedMillis), result);

        // Verify that the converter was actually asked to convert to Instant
        Mockito.verify(mockConverter).convert(any(), eq(Instant.class));
    }
}
