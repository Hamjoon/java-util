package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import org.junit.Test;

import static org.junit.Assert.*;

public class GraphComparator_getJavaDeltaProcessor_3_SDTest {

    /** Simple POJO used for the delta test */
    public static class Person {
        public String name;
        public int age;

        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testGetJavaDeltaProcessor() {
        // Arrange – create two different objects
        Person source = new Person("Alice", 30);
        Person target = new Person("Bob", 35);

        // Act – compute the delta between them
        GraphComparator comparator = new GraphComparator();
        Delta delta = comparator.compare(source, target);

        // Verify that a delta was produced
        assertNotNull("Delta must not be null", delta);
        assertFalse("Delta should contain at least one command", delta.getCommands().isEmpty());

        // Get the Java delta processor and apply the delta to the source object
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("Processor must not be null", processor);
        processor.applyDelta(source, delta);

        // Assert – the source object has been updated to match the target
        assertEquals("Name should be updated by the processor", target.name, source.name);
        assertEquals("Age should be updated by the processor", target.age, source.age);
    }
}
