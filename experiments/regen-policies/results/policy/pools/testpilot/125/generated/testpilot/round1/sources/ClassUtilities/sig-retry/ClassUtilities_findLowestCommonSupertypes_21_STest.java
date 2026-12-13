package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.AbstractList;
import java.io.Serializable;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.Assert.assertEquals;

public class ClassUtilities_findLowestCommonSupertypes_21_STest {

    @Test
    public void testFindLowestCommonSupertypes() {
        // Same class – the result should be the class itself
        Set<Class<?>> same = ClassUtilities.findLowestCommonSupertypes(String.class, String.class);
        assertEquals(1, same.size());
        assertThat(same, containsInAnyOrder(String.class));

        // One class is a direct super‑type of the other – result should be that super‑type
        Set<Class<?>> superType = ClassUtilities.findLowestCommonSupertypes(List.class, ArrayList.class);
        assertEquals(1, superType.size());
        assertThat(superType, containsInAnyOrder(List.class));

        // Two unrelated concrete classes – only Object is common
        Set<Class<?>> unrelated = ClassUtilities.findLowestCommonSupertypes(String.class, Integer.class);
        assertEquals(1, unrelated.size());
        assertThat(unrelated, containsInAnyOrder(Object.class));

        // Two classes that share both a concrete class and interfaces as lowest common supertypes
        Set<Class<?>> listImpls = ClassUtilities.findLowestCommonSupertypes(ArrayList.class, LinkedList.class);
        // Both extend AbstractList and implement Cloneable and Serializable; these are the minimal common supertypes
        assertEquals(3, listImpls.size());
        assertThat(listImpls, containsInAnyOrder(AbstractList.class, Cloneable.class, Serializable.class));
    }
}
