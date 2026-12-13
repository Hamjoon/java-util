package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Date;
import java.time.Instant;
import java.util.Date as UtilDate;

/**
 * Tests for {@link StringConversions#toSqlDate(Object, Converter)}.
 */
public class StringConversions_toSqlDate_25_SBTest {

    @Test
    public void testToSqlDate() {
        // -----------------------------------------------------------------
        // Arrange – create a mock Converter that knows how to turn the test
        // objects into java.time.Instant instances.
        // -----------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);

        // 1) Instant input – should be returned unchanged.
        Instant instantInput = Instant.ofEpochMilli(1_234_567_890L);
        Mockito.when(converter.convert(instantInput, Instant.class))
               .thenReturn(instantInput);

        // 2) java.util.Date input – convert to the same epoch millis.
        UtilDate utilDateInput = new UtilDate(9_876_543_210L);
        Mockito.when(converter.convert(utilDateInput, Instant.class))
               .thenReturn(utilDateInput.toInstant());

        // -----------------------------------------------------------------
        // Act – invoke the method under test with the different inputs.
        // -----------------------------------------------------------------
        Date sqlDateFromInstant = StringConversions.toSqlDate(instantInput, converter);
        Date sqlDateFromUtilDate = StringConversions.toSqlDate(utilDateInput, converter);
        Date sqlDateFromNull = StringConversions.toSqlDate(null, converter);

        // -----------------------------------------------------------------
        // Assert – verify the results are as expected.
        // -----------------------------------------------------------------
        // 1) Instant → java.sql.Date
        assertNotNull("Result for Instant should not be null", sqlDateFromInstant);
        assertEquals("Epoch millis should match the original Instant",
                     instantInput.toEpochMilli(),
                     sqlDateFromInstant.getTime());

        // 2) java.util.Date → java.sql.Date
        assertNotNull("Result for java.util.Date should not be null", sqlDateFromUtilDate);
        assertEquals("Epoch millis should match the original java.util.Date",
                     utilDateInput.getTime(),
                     sqlDateFromUtilDate.getTime());

        // 3) null input → null output
        assertNull("Result for null input should be null", sqlDateFromNull);
    }
}
