package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.util.AbstractList;

public class ClassUtilities_isClassFinal_6_STest {

    @Test
    public void testIsClassFinal() {
        // Known final class from the JDK
        assertTrue("String should be reported as final", ClassUtilities.isClassFinal(String.class));

        // Known non‑final concrete class
        assertFalse("ArrayList should be reported as non‑final", ClassUtilities.isClassFinal(ArrayList.class));

        // Interface (cannot be final)
        assertFalse("List (interface) should be reported as non‑final", ClassUtilities.isClassFinal(List.class));

        // Abstract class (cannot be final)
        assertFalse("AbstractList should be reported as non‑final", ClassUtilities.isClassFinal(AbstractList.class));

        // Custom final inner class
        assertTrue("FinalInner should be reported as final", ClassUtilities.isClassFinal(FinalInner.class));

        // Custom non‑final inner class
        assertFalse("NonFinalInner should be reported as non‑final", ClassUtilities.isClassFinal(NonFinalInner.class));
    }

    // Helper types for additional verification
    private static final class FinalInner { }
    private static class NonFinalInner { }
}
