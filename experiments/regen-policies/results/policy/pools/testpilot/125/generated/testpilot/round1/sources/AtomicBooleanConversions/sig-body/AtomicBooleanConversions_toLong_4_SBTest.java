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
        // Arrange: create a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert true and false AtomicBoolean values
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        Long trueResult = AtomicBooleanConversions.toLong(trueAtomic, mockConverter);
        Long falseResult = AtomicBooleanConversions.toLong(falseAtomic, mockConverter);

        // Assert: verify correct Long values are returned
        assertEquals(Long.valueOf(1L), trueResult);
        assertEquals(Long.valueOf(0L), falseResult);
    }
}
