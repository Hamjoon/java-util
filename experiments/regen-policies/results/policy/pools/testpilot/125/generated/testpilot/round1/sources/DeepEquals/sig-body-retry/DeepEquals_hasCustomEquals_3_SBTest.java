package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomEquals_3_SBTest {

    @Test
    public void testHasCustomEquals() {
        // Class that does NOT override equals()
        class NoEquals {
        }

        // Class that DOES override equals()
        class WithEquals {
            @Override
            public boolean equals(Object obj) {
                return this == obj;
            }
        }

        // Interface (no own equals implementation)
        interface MyInterface {
        }

        // Concrete class implementing the interface but not overriding equals()
        class Impl implements MyInterface {
        }

        // Verify that a plain class without an equals override returns false
        assertFalse("NoEquals should not have a custom equals",
                DeepEquals.hasCustomEquals(NoEquals.class));

        // Verify that a class with an equals override returns true
        assertTrue("WithEquals should have a custom equals",
                DeepEquals.hasCustomEquals(WithEquals.class));

        // Verify that a concrete class implementing an interface (which inherits Object.equals) returns false
        assertFalse("Impl should not have a custom equals",
                DeepEquals.hasCustomEquals(Impl.class));

        // Verify that passing null throws NullPointerException
        try {
            DeepEquals.hasCustomEquals(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
