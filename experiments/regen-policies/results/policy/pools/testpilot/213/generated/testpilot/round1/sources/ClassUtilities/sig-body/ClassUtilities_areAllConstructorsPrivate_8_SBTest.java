package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_areAllConstructorsPrivate_8_SBTest {

    // Class with only private constructors
    private static class PrivateCtor {
        private PrivateCtor() {}
        private PrivateCtor(int x) {}
    }

    // Class with a public constructor
    private static class PublicCtor {
        public PublicCtor() {}
    }

    @Test
    public void testAreAllConstructorsPrivate() {
        // Should be true because every declared constructor is private
        assertTrue("All constructors should be private", 
                   ClassUtilities.areAllConstructorsPrivate(PrivateCtor.class));

        // Should be false because there is a public constructor
        assertFalse("Not all constructors are private", 
                    ClassUtilities.areAllConstructorsPrivate(PublicCtor.class));
    }
}
