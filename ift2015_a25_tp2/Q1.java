package ift2015_a25_tp2;

import java.util.*;

public class Q1 {

  public static void main(String[] args) {
    // example input
    int[] books = { 2, 1, 3, 4, 3 }; // book requested by each participant
    // 1 2 3 4 5
    int[] distribution = { 1, 3, 3, 2, 4 }; // book distribution order
    int n = books.length;

    int anger = 0; // our initial total anger
    Queue<Integer> queue = new LinkedList<>();// handle serving with a queue
    List<Integer> served = new ArrayList<>(); // our result
    boolean[] track = new boolean[n]; // keeps track of people we already served

    // init our queue
    for (int b : distribution) {
      queue.add(b);
    }

    // while the queue is not empty, serve
    while (!queue.isEmpty()) {
      int current = queue.poll(); // first book available
      for (int i = 0; i < n; i++) {
        if (track[i]) // if we already served that person skip.
          continue;
        if (current == books[i]) { // serve person
          served.add(i + 1);
          track[i] = true; // keep track that we served
          break;
        }
        anger++; // if we had to skip a person anger increases
      }
    }

    for (int i : served) {
      System.out.print(i + " ");
    }
    System.out.print("\nanger: " + anger);
  }
}
