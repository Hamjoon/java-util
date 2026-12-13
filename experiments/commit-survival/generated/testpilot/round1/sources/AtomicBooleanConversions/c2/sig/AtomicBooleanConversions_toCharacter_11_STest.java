package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toCharacter_11_STest {

    @Test
    public void testToCharacter() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        // Act
        Character resultTrueAtomic = AtomicBooleanConversions.toCharacter(trueAtomic, mockConverter);
        Character resultFalseAtomic = AtomicBooleanConversions.toCharacter(falseAtomic, mockConverter);
        Character resultTrueBoolean = AtomicBooleanConversions.toCharacter(Boolean.TRUE, mockConverter);
        Character resultFalseBoolean = AtomicBooleanConversions.toCharacter(Boolean.FALSE, mockConverter);
        Character resultNull = AtomicBooleanConversions.toCharacter(null, mockConverter);

        // Assert
        assertEquals(Character.valueOf('T'), resultTrueAtomic);
        assertEquals(Character.valueOf('F'), resultFalseAtomic);
        assertEquals(Character.valueOf('T'), resultTrueBoolean);
        assertEquals(Character.valueOf('F'), resultFalseBoolean);
        assertNull(resultNull);
    }
}
