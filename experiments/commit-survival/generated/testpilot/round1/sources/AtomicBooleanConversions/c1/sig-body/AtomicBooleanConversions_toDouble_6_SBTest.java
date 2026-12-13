package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;
import com.cedarsoftware.util.convert.Converter; // Assuming this is the correct fully‑qualified name

public class AtomicBooleanConversions_toDouble_6_SBTest {

    @Test
    public void testToDouble() {
        // Arrange
        AtomicBoolean trueFlag = new AtomicBoolean(true);
        AtomicBoolean falseFlag = new AtomicBoolean(false);
        // The Converter argument is not used by the implementation, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Double resultTrue = AtomicBooleanConversions.toDouble(trueFlag, mockConverter);
        Double resultFalse = AtomicBooleanConversions.toDouble(falseFlag, mockConverter);

        // Assert
        assertNotNull("Result for true should not be null", resultTrue);
        assertNotNull("Result for false should not be null", resultFalse);
        assertEquals("True AtomicBoolean should convert to Double 1.0", Double.valueOf(1.0), resultTrue);
        assertEquals("False AtomicBoolean should convert to Double 0.0", Double.valueOf(0.0), resultFalse);

        // Additional Hamcrest style assertions (optional but demonstrate usage)
        assertThat("True conversion matches expected", resultTrue, Matchers.is(1.0));
        assertThat("False conversion matches expected", resultFalse, Matchers.is(0.0));
    }
}
