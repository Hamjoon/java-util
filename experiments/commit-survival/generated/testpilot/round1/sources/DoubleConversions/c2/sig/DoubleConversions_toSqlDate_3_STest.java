package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Date;
import org.mockito.Mockito;

public class DoubleConversions_toSqlDate_3_STest {

    @Test
    public void testToSqlDate() {
        // 0.0 should map to the epoch date (1970‑01‑01)
        Double zero = 0.0;
        Date resultZero = DoubleConversions.toSqlDate(zero, null);
        assertEquals(new Date(0L), resultZero);

        // 86_400_000.0 (milliseconds in one day) should map to 1970‑01‑02
        Double oneDay = 86_400_000.0;
        Date resultOneDay = DoubleConversions.toSqlDate(oneDay, null);
        assertEquals(new Date(86_400_000L), resultOneDay);

        // Ensure a provided Converter is not invoked for a direct Double conversion
        Converter mockConverter = Mockito.mock(Converter.class);
        Double arbitrary = 1_234_567.0;
        Date expected = new Date(1_234_567L);
        Date result = DoubleConversions.toSqlDate(arbitrary, mockConverter);
        assertEquals(expected, result);
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
