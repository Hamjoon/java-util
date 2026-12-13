package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Date;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

/**
 * Tests for {@link OffsetDateTimeConversions#toSqlDate(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toSqlDate_9_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange – a known epoch‑millisecond value (2021‑06‑01T00:00:00Z)
        long epochMillis = 1622505600000L;
        Long source = Long.valueOf(epochMillis);

        // The Converter argument is not used when the source is already a Long,
        // but we provide a mock to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Date sqlDate = OffsetDateTimeConversions.toSqlDate(source, mockConverter);

        // Assert – the returned java.sql.Date must represent the same instant
        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        assertEquals("The time value of the java.sql.Date should match the source epoch millis",
                     epochMillis, sqlDate.getTime());

        // Also verify that the mock converter was never interacted with,
        // confirming that the conversion path for a Long does not delegate.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
