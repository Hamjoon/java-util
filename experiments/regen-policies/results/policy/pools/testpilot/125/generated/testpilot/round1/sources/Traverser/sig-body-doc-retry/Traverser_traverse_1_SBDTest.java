package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class Traverser_traverse_1_SBDTest {

    /** Simple POJO used for the traversal test. */
    public static class Foo {
        public Bar bar;
        public String name;
    }

    /** Simple POJO used for the traversal test. */
    public static class Bar {
        public int id;
    }

    @Test
    public void testTraverse() {
        // Build a small object graph: Foo -> Bar, plus a String field that we will skip.
        Foo foo = new Foo();
        foo.name = "skipMe";
        foo.bar = new Bar();
        foo.bar.id = 123;

        // Define the set of classes to skip – we skip String so the 'name' field should not be visited.
        Set<Class<?>> classesToSkip = new HashSet<>();
        classesToSkip.add(String.class);

        // Collect the objects that the visitor sees.
        List<Object> visitedObjects = new ArrayList<>();
        Visitor visitor = visitedObjects::add;

        // Perform the traversal using the overload that accepts a Visitor and an array of classes to skip.
        Traverser.traverse(foo, classesToSkip.toArray(new Class<?>[0]), visitor);

        // Verify that the root Foo and its Bar child were visited, but the String field was not.
        assertEquals("Exactly two objects (Foo and Bar) should have been visited", 2, visitedObjects.size());
        assertTrue("Foo instance should be visited", visitedObjects.contains(foo));
        assertTrue("Bar instance should be visited", visitedObjects.contains(foo.bar));
        assertFalse("String field should be skipped", visitedObjects.contains(foo.name));

        // Verify that a null visitor results in the documented IllegalArgumentException.
        try {
            Traverser.traverse(foo, (Class<?>[]) null, (Visitor) null);
            fail("Expected IllegalArgumentException when visitor is null");
        } catch (IllegalArgumentException e) {
            assertEquals("visitor cannot be null", e.getMessage());
        }
    }
}
