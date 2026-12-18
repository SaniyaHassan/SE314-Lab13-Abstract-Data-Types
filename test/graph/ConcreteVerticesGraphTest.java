/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteVerticesGraph, as
 * well as tests for that particular implementation.
 *
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    /*
     * Provide a ConcreteVerticesGraph for tests in GraphInstanceTest.
     */
    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    /*
     * Testing ConcreteVerticesGraph...
     */

    // Testing strategy for ConcreteVerticesGraph.toString()
    //   empty graph, vertices but no edges, vertices and edges
    //   the output must not depend on the order things were added in
    //   vertices() must not let a client reach into the rep

    @Test
    public void testToStringEmptyGraph() {
        assertEquals("vertices [], edges []", new ConcreteVerticesGraph().toString());
    }

    @Test
    public void testToStringVerticesOnly() {
        Graph<String> graph = new ConcreteVerticesGraph();
        graph.add("b");
        graph.add("a");
        assertEquals("vertices [a, b], edges []", graph.toString());
    }

    @Test
    public void testToStringVerticesAndEdges() {
        Graph<String> graph = new ConcreteVerticesGraph();
        graph.set("b", "c", 2);
        graph.set("a", "b", 3);
        assertEquals("vertices [a, b, c], edges [a -> b (3), b -> c (2)]",
                graph.toString());
    }

    @Test
    public void testToStringMatchesTheOtherImplementation() {
        Graph<String> vertices = new ConcreteVerticesGraph();
        Graph<String> edges = new ConcreteEdgesGraph();
        for (Graph<String> graph : java.util.Arrays.asList(vertices, edges)) {
            graph.set("a", "b", 3);
            graph.set("b", "c", 2);
            graph.add("d");
        }
        assertEquals("expected both implementations to print the same graph",
                edges.toString(), vertices.toString());
    }

    @Test
    public void testVerticesIsNotTheRep() {
        Graph<String> graph = new ConcreteVerticesGraph();
        graph.add("a");
        assertThrows(UnsupportedOperationException.class,
                () -> graph.vertices().add("b"));
        assertEquals("expected the graph to be unchanged",
                "vertices [a], edges []", graph.toString());
    }

    /*
     * Testing Vertex...
     */

    // Testing strategy for Vertex
    //   the constructor: a valid label, a null label
    //   getLabel(): read back what was built
    //   getTargets(): no edges, one edge, several; the map handed back must
    //     not be a way into the rep
    //   setTarget(): new edge, existing edge, weight zero on an existing edge,
    //     weight zero on a missing edge, negative weight, null target
    //   toString(): no edges, some edges

    @Test
    public void testVertexObservers() {
        Vertex vertex = new Vertex("a");
        assertEquals("a", vertex.getLabel());
        assertEquals("expected a new vertex to have no edges leaving it",
                Collections.emptyMap(), vertex.getTargets());
    }

    @Test
    public void testVertexRejectsNullLabel() {
        assertThrows(IllegalArgumentException.class, () -> new Vertex(null));
    }

    @Test
    public void testVertexSetTarget() {
        Vertex vertex = new Vertex("a");
        assertEquals("expected zero for a new edge", 0, vertex.setTarget("b", 3));
        assertEquals("expected the previous weight back", 3, vertex.setTarget("b", 7));
        Map<String, Integer> expected = new HashMap<>();
        expected.put("b", 7);
        assertEquals(expected, vertex.getTargets());
    }

    @Test
    public void testVertexSetTargetWeightZero() {
        Vertex vertex = new Vertex("a");
        vertex.setTarget("b", 3);
        assertEquals("expected the previous weight back", 3, vertex.setTarget("b", 0));
        assertEquals("expected the edge to be gone",
                Collections.emptyMap(), vertex.getTargets());
        assertEquals("expected zero when there was no edge", 0, vertex.setTarget("c", 0));
    }

    @Test
    public void testVertexSetTargetRejectsBadArguments() {
        Vertex vertex = new Vertex("a");
        assertThrows(IllegalArgumentException.class, () -> vertex.setTarget(null, 3));
        assertThrows(IllegalArgumentException.class, () -> vertex.setTarget("b", -1));
    }

    @Test
    public void testVertexTargetsIsNotTheRep() {
        Vertex vertex = new Vertex("a");
        vertex.setTarget("b", 3);
        assertThrows(UnsupportedOperationException.class,
                () -> vertex.getTargets().put("c", 4));
        assertEquals("expected the vertex to be unchanged",
                Collections.singletonMap("b", 3), vertex.getTargets());
    }

    @Test
    public void testVertexToString() {
        Vertex vertex = new Vertex("a");
        assertEquals("a", vertex.toString());
        vertex.setTarget("c", 2);
        vertex.setTarget("b", 3);
        assertEquals("a -> {b=3, c=2}", vertex.toString());
    }

}
