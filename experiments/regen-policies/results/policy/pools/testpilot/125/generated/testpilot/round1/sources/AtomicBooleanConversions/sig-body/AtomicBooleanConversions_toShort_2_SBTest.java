package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toShort_2_SBTest {

    @Test
    public void testToShort() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        // Act
        Short trueResult = AtomicBooleanConversions.toShort(trueAtomic, mockConverter);
        Short falseResult = AtomicBooleanConversions.toShort(falseAtomic, mockConverter);

        // Assert
        assertEquals(Short.valueOf((short) 1), trueResult);
        assertEquals(Short.valueOf((short) 0), falseResult);
    }
}
