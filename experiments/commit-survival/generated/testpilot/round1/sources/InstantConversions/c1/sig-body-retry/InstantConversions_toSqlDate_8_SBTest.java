package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Date;
import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toSqlDate(Object, Converter)}.
 */
public class InstantConversions_toSqlDate_8_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange – a mock Converter that pretends to convert any input to a known Instant.
        Converter mockConverter = Mockito.mock(Converter.class);
        final long expectedMillis = 1_622_548_800_000L; // 2021‑06‑01T00:00:00Z
        Instant expectedInstant = Instant.ofEpochMilli(expectedMillis);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Instant.class)))
               .thenReturn(expectedInstant);

        // Act – invoke the method under test.
        Date sqlDate = InstantConversions.toSqlDate("ignored input", mockConverter);

        // Assert – the returned java.sql.Date must wrap the expected milliseconds.
        assertNotNull("Resulting Date should not be null", sqlDate);
        assertEquals("SQL Date should represent the expected epoch millis",
                     new Date(expectedMillis), sqlDate);

        // Verify that the converter was actually asked to convert the original argument to Instant.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq("ignored input"), Mockito.eq(Instant.class));
    }
}
