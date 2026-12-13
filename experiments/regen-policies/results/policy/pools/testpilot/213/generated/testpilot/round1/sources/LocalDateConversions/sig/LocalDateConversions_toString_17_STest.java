package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import org.mockito.Mockito;

public class LocalDateConversions_toString_17_STest {

    @Test
    public void testToString() {
        // Normal conversion: LocalDate -> ISO‑8601 string
        LocalDate date = LocalDate.of(2023, 5, 17);
        Converter mockConverter = Mockito.mock(Converter.class);
        String result = LocalDateConversions.toString(date, mockConverter);
        assertEquals("2023-05-17", result);

        // Null input should yield null output
        String nullResult = LocalDateConversions.toString(null, mockConverter);
        assertNull(nullResult);
    }
}
