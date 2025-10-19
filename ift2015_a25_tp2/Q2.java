package ift2015_a25_tp2;

import java.util.*;

public class Q2 {

  // Node class represents one employee in the hierarchy
  class Node {
    String name;
    Node boss = null;
    int level;
    List<Node> reports = new ArrayList<>(); // employee's direct reports

    Node(String name, int level) {
      this.name = name;
      this.level = level;
    }
  }

  Node root = null; // top-most boss
  Map<String, Node> nameToNode = new HashMap<>(); // maps employee names to nodes for quick look-up

  // 1. Add an employee to the hierarchy
  public void addEmployee(String name, int level, String bossName) {

    // init our employee
    Node emp = new Node(name, level);
    // check if their boss name already exists
    Node boss = nameToNode.get(bossName);

    // update our look-up
    nameToNode.put(name, emp);

    // set to root if lvl 1
    // else handle boss interactions
    // if root already exist, ignore operation
    if (level == 1 && root == null) {
      root = emp;
    } else if (boss != null) {
      emp.boss = boss;
      // add this employee to the subordinates of the boss
      boss.reports.add(emp);
    }

  }

  // helper function to print tabs
  private void printTab(int count) {
    for (int i = 1; i < count; i++) {
      System.out.print("|   ");
    }
  }

  // 2. Print chart recursively
  public void printChart(Node root) {

    // base case
    if (root.reports.isEmpty()) {
      printTab(root.level - 1);
      System.out.println("|-- " + root.name);
      return;
    }

    // special case where the root is being printed
    if (root.level == 1) {
      System.out.println(root.name);
    } else { // otherwise print the formatted name
      System.out.println("|-- " + root.name);
    }
    // call function on each subordinate
    for (Node tmp : root.reports) {
      printChart(tmp);
    }

  }

  // 3. Move employee under new boss
  // throws RuntimeException
  public void move(String employee, String boss) {
    // geting our nodes from names
    Node _employee = nameToNode.get(employee);
    Node _boss = nameToNode.get(boss);

    // error checking
    if (_employee == null) {
      throw new RuntimeException("Err: cannot move \"" + employee + "\" employee does not exist.");
    }
    if (_boss == null) {
      throw new RuntimeException("Err: cannot move \"" + employee + "\" boss does not exist.");
    }
    if (_employee == _boss) {
      throw new RuntimeException("Err: cannot move \"" + employee + "\" under themselves");
    }

    // cleanup
    Node tmp_boss = _employee.boss;
    if (tmp_boss != null) {
      tmp_boss.reports.remove(_employee);
    }

    // move logic
    _employee.boss = _boss;
    _employee.level = _boss.level + 1; // one level under their boss
    _boss.reports.add(_employee); // update their boss's reports

  }

  // 4. Remove employee and reassign reports to a new boss
  public void remove(String employee, String boss) {
    // geting our nodes from names
    Node _employee = nameToNode.get(employee);
    Node _boss = nameToNode.get(boss);

    // error checking
    if (_employee == null) {
      throw new RuntimeException("Err: cannot remove \"" + employee + "\" employee does not exist.");
    }
    if (_boss == null) {
      throw new RuntimeException("Err: cannot remove \"" + employee + "\" boss does not exist.");
    }
    if (_employee == _boss) {
      throw new RuntimeException("Err: cannot remove \"" + employee + "\" and reassign to themselves");
    }

    // cleanup
    Node tmp_boss = _employee.boss;
    if (tmp_boss != null) {
      tmp_boss.reports.remove(_employee);
    }

    // move logic
    _employee.boss = _boss;
    for (Node tmp : _employee.reports) {
      tmp.level = _boss.level + 1;
      tmp.boss = _boss;
      _boss.reports.add(tmp); // update their boss's reports
    }

  }

  // 5. Print chain of supervisors
  public void printAllBoss(String employee) {
    Node _employee = nameToNode.get(employee);

    if (_employee == null) {
      throw new RuntimeException("Err: cannot remove \"" + employee + "\" employee does not exist.");
    }

    Node tmp = _employee;
    while (tmp != null) {
      if (tmp.boss == null) {
        System.out.print(tmp.name);
      } else {
        System.out.print(tmp.name + " -> ");
      }
      tmp = tmp.boss;
    }

  }

  // 6. Print all levels using queue
  public void printLevelsQueue(Node root) {
    // null check
    if (root == null) {
      return;
    }

    // init our result list and our queue
    List<List<String>> res = new ArrayList<>();
    Queue<Node> q = new LinkedList<>();

    q.add(root);

    // start BFS
    while (!q.isEmpty()) {

      int len = q.size();

      // temp list to keep track of names on this level
      List<String> tmp = new ArrayList<>();
      for (int i = 0; i < len; i++) {

        // "serve" first person
        Node curr = q.poll();
        tmp.add(curr.name);

        // update queue
        for (Node n : curr.reports) {
          q.add(n);
        }
      }
      // add a copy of tmp
      res.add(new ArrayList<>(tmp));
      tmp.clear();
    }

    // print out our results
    int count = 1;
    System.out.println();
    for (List<String> tmp : res) {
      System.out.print(count + ": " + tmp.toString() + "\n");
      count++;
    }
  }

  // 7. Get lowest common boss
  public String lowestCommonBoss(String e1, String e2) {

    String res = "";

    // geting our nodes from names
    Node _e1 = nameToNode.get(e1);
    Node _e2 = nameToNode.get(e2);

    // error checking
    if (_e1 == null) {
      throw new RuntimeException("Err: cannot find lowest common boss since " + e1 + " does not exist.");
    }
    if (_e2 == null) {
      throw new RuntimeException("Err: cannot find lowest common boss since " + e2 + " does not exist.");
    }
    if (_e1 == _e2) {
      // error checking in case we're the root
      return (_e1.boss.name == null) ? _e1.name : _e1.boss.name;
    }

    Node tmp1 = _e1;

    Node tmp2 = _e2;

    // make sure we both start on the same level
    if (tmp1.level > tmp2.level) {
      while (tmp1.level > tmp2.level) {
        tmp1 = tmp1.boss;
      }
    } else if (tmp2.level > tmp1.level) {
      while (tmp2.level > tmp1.level) {
        tmp2 = tmp2.boss;
      }
    }
    // walk up the tree together until we find a common boss
    while (tmp1 != tmp2) {
      tmp1 = tmp1.boss;
      tmp2 = tmp2.boss;
    }

    if (tmp1 == null || tmp2 == null) {
      res = null;
    } else {
      res = tmp1.name;
    }

    return res;
  }

  // some tests
  public static void main(String[] args) {
    Q2 h = new Q2();

    // add to hierarchy
    h.addEmployee("Claude", 1, null); // Claude is the root boss at level 1.
    h.addEmployee("Bob", 2, "Claude"); // Bob reports to Claude.
    h.addEmployee("Elaine", 2, "Claude"); // Elaine also reports to Claude.
    h.addEmployee("Alice", 3, "Bob"); // Alice reports to Bob.
    h.addEmployee("David", 3, "Elaine"); // David reports to Elaine.
    // h.addEmployee("Oscar1", 3, "Bob");
    // h.addEmployee("Oscar2", 3, "Bob");
    // print the hierarchy chart
    h.printChart(h.root);

    // reassign Alice to Elaine
    // h.move("Alice", "Elaine");
    // h.printChart(h.root);

    // remove Bob and reassign his reports to Elaine
    // h.remove("Bob", "Elaine");
    // h.printChart(h.root);

    // print chain from Alice up to root
    // h.printAllBoss("Oscar2");

    // print all levels
    h.printLevelsQueue(h.root);

    // lowest common boss between Alice and David
    System.out.println(h.lowestCommonBoss("Alice", "David"));

  }

}
