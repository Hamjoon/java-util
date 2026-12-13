package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalTime;
import java.sql.Time;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalTimeConversions_toDouble_4_STest {

    @Test
    public void testToDouble() {
        // Prepare a known LocalTime instance
        LocalTime lt = LocalTime.of(1, 2, 3, 4_005_006); // 01:02:03.004005006
        double expected = 1 * 3600 + 2 * 60 + 3 + 4_005_006 / 1_000_000_000.0; // 3723.004005006

        // 1) Direct LocalTime conversion (converter not used)
        double resultDirect = LocalTimeConversions.toDouble(lt, null);
        assertEquals("Direct LocalTime conversion failed", expected, resultDirect, 1e-12);

        // 2) java.sql.Time conversion – convert to LocalTime first because the
        //    implementation only accepts LocalTime instances.
        Time sqlTime = Time.valueOf(lt);
        double resultSqlTime = LocalTimeConversions.toDouble(sqlTime.toLocalTime(), null);
        assertEquals("java.sql.Time conversion failed", expected, resultSqlTime, 1e-12);

        // 3) String conversion using a mocked Converter
        Converter mockConverter = mock(Converter.class);
        String timeString = "01:02:03.004005006";
        when(mockConverter.convert(timeString, LocalTime.class)).thenReturn(lt);

        double resultString = LocalTimeConversions.toDouble(timeString, mockConverter);
        assertEquals("String conversion via Converter failed", expected, resultString, 1e-12);
        // Verify that the mock was actually invoked
        verify(mockConverter, times(1)).convert(timeString, LocalTime.class);
    }
}
