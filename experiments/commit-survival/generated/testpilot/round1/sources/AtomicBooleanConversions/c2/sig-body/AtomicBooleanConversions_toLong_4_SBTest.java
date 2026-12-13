package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toLong_4_SBTest {

    @Test
    public void testToLong() {
        // Arrange: create a mock Converter (not used by the method) and two AtomicBooleans
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        // Act: invoke the method under test for both values
        Long resultTrue = AtomicBooleanConversions.toLong(trueAtomic, mockConverter);
        Long resultFalse = AtomicBooleanConversions.toLong(falseAtomic, mockConverter);

        // Assert: verify that the conversion yields the expected Long constants
        assertEquals(Long.valueOf(1L), resultTrue);
        assertEquals(Long.valueOf(0L), resultFalse);
    }
}
