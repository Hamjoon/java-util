package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toTimestamp(Object, Converter)}.
 */
public class NumberConversions_toTimestamp_31_SBTest {

    @Test
    public void testToTimestamp() {
        // 1. Long value → Timestamp
        Long longMillis = 1622548800123L;
        Timestamp tsFromLong = NumberConversions.toTimestamp(longMillis, null);
        assertEquals(longMillis.longValue(), tsFromLong.getTime());

        // 2. Integer value → Timestamp (converted to long)
        Integer intVal = 12345;
        Timestamp tsFromInt = NumberConversions.toTimestamp(intVal, null);
        assertEquals(intVal.longValue(), tsFromInt.getTime());

        // 3. Numeric String → Timestamp (using a mocked Converter)
        String numericString = "1622548800123";
        Converter stringConverter = Mockito.mock(Converter.class);
        Mockito.when(stringConverter.convert(numericString, Long.class))
               .thenReturn(Long.parseLong(numericString));
        Timestamp tsFromString = NumberConversions.toTimestamp(numericString, stringConverter);
        assertEquals(Long.parseLong(numericString), tsFromString.getTime());
        Mockito.verify(stringConverter).convert(numericString, Long.class);

        // 4. java.util.Date → Timestamp
        Date date = new Date(1622548800123L);
        Timestamp tsFromDate = NumberConversions.toTimestamp(date, null);
        assertEquals(date.getTime(), tsFromDate.getTime());

        // 5. java.sql.Timestamp (already a Timestamp) → same instance values
        Timestamp originalTs = new Timestamp(1622548800123L);
        Timestamp tsFromTimestamp = NumberConversions.toTimestamp(originalTs, null);
        assertEquals(originalTs, tsFromTimestamp);
        assertEquals(originalTs.getTime(), tsFromTimestamp.getTime());

        // 6. Custom object with a mocked Converter
        Object customObj = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the converter to return a specific long value when asked to convert the custom object to Long
        Mockito.when(mockConverter.convert(customObj, Long.class)).thenReturn(9876543210L);

        Timestamp tsFromCustom = NumberConversions.toTimestamp(customObj, mockConverter);
        assertEquals(9876543210L, tsFromCustom.getTime());

        // Verify that the converter was actually invoked for the custom object
        Mockito.verify(mockConverter).convert(customObj, Long.class);
    }
}
