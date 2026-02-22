package search;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.Stack;

import subway.SubwayMap;
import subway.Station;
import search.SearchProblem;

import java.util.PriorityQueue;

/**
 * This code is adapted from search.py in the AIMA Python implementation, which
 * is published with the license below:
 * 
 * The MIT License (MIT)
 * 
 * Copyright (c) 2016 aima-python contributors
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 * 
 * 
 **/

public class Search {
	/* DO NOT MODIFY THE HEADERS OF ANY OF THESE FUNCTIONS */

	// Uninformed Search algorithms

	public static Node breadthFirstSearch(Problem problem) {
		Node startNode = new Node(problem.getInitial());

		if (problem.goalTest(startNode.getState())) {
			return startNode;
		}

		Queue<Node> frontier = new LinkedList<>();
		frontier.add(startNode);

		HashSet<State> explored = new HashSet<>();
		explored.add(startNode.getState());

		int nodesVisited = 0;

		while (!frontier.isEmpty()) {
			Node current = frontier.poll(); // removes from front of queue
			nodesVisited++;

			for (Node child : current.expand(problem)) {
				if (problem.goalTest(child.getState())) {
					System.out.printf("Total cost: " + child, "\nNodes visited: " + nodesVisited);
					return child;
				}

				if (!explored.contains(child.getState())) {
					explored.add(child.getState());
					frontier.add(child);
				}
			}
		}

		System.out.println("No solution found.");
		return null;
	}

	public static Node depthFirstSearch(SearchProblem problem) {
		// YOUR CODE HERE
		Stack<Node> frontier = new Stack<>();
		Set<Object> explored = new HashSet<>();
		int nodesVisited = 0;

		// push the first node to the frontier
		frontier.push(new Node(problem.getInitial()));

		while (!frontier.isEmpty()) {
			// pop the node from the frontier and increment number of nodes visited
			Node node = frontier.pop();
			nodesVisited++;

			// return the node if it contains the goal state
			if (problem.goalTest(node.getState())) {
				// node.setNodesVisited(nodesVisited); // Optional: add this method to Node for
				// reporting
				return node;
			}

			// add the node's state to the explored set
			explored.add(node.getState());

			for (Node child : node.expand(problem)) {
				if (!explored.contains(child.getState()) && !frontier.contains(child)) {
					frontier.push(child);
				}
			}
		}
		return null; // No solution found
	}

	public static Node uniformCostSearch(SearchProblem problem) {
		// YOUR CODE HERE

		System.out.println(problem.initial);
		Node root = new Node(problem.getInitial());
		List<State> explored = new ArrayList<>();
		PriorityQueue<Node> priorityQueue = new PriorityQueue<>((a, b) -> Double.compare(a.getPathCost(), b.getPathCost()));
		priorityQueue.add(root);

		while (!priorityQueue.isEmpty()) {
			Node current = priorityQueue.poll();

			if (problem.goalTest(current.getState())) {
				System.out.println("Goal was reached!");
				return current;
			}

			explored.add(current.getState());

			for (Node child : current.expand(problem)) {
				if (!explored.contains(child.getState())) {
					priorityQueue.add(child);
				}
			}
		}
		return null;

	}

	// Informed (Heuristic) Search

	public static Node aStarSearch(SearchProblem problem) {
		// YOUR CODE HERE
		return null;
	}

	// Main
	public static void main(String[] args) {
		// Replace this code with code that runs the program specified by
		// the command arguments

		String city = args[0].toLowerCase();
		String algorithm = args[1].toLowerCase();
		
		try {
			if (city.equals("boston") || city.equals("london")) {
				SubwayMap map;
				if (city.equals("boston")) {
					map = SubwayMap.buildBostonMap();
				} else {
					map = SubwayMap.buildLondonMap();
				}
				String startName = args[2];
				String goalName = args[3];

				Station startStation = map.getStationByName(startName);
				Station goalStation = map.getStationByName(goalName);

				if (startStation == null) {
					System.out.println("Station not found: " + startName);
					return;
				}
				if (goalStation == null) {
					System.out.println("Station not found: " + goalName);
					return;
				}

				State start = new State(startName);
				State goal  = new State(goalName);

				SearchProblem problem = new SearchProblem(map, start, goal);

				Node solution = null;
				if (algorithm.equals("dfs")) {
					solution = depthFirstSearch(problem);
				} else if (algorithm.equals("bfs")) {
					solution = breadthFirstSearch(problem);
				} else if (algorithm.equals("ucs")) {
					solution = uniformCostSearch(problem);
				} else if (algorithm.equals("astar")) {
					solution = aStarSearch(problem);
				} else {
					System.out.println("Unknown algorithm: " + algorithm);
					return;
				}
				if (solution != null) {
					List<Node> path = solution.path();
					System.out.println("Path: " + path);
					System.out.println("Total cost: " + solution.getPathCost());
					System.out.println("Nodes visited: " + solution.nodelist);
				} else {
					System.out.println("No solution found.");
				}
			}
		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}
}
