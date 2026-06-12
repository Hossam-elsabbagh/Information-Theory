import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HuffmanTree {
    private Node root;
    private Node nyt;
    private final Map<Character, Node> symbolNodes;
    private int nextOrder;

    public HuffmanTree() {
        this.nextOrder = 512;
        this.root = new Node('\0', 0, nextOrder--);
        this.nyt = root;
        this.symbolNodes = new HashMap<>();
    }

    public Node getRoot() {
        return root;
    }

    public Node getNYT() {
        return nyt;
    }

    public boolean contains(char c) {
        return symbolNodes.containsKey(c);
    }

    public String getCode(char c) {
        Node node = symbolNodes.get(c);
        return node == null ? "" : getCode(node);
    }

    public String getCode(Node node) {
        StringBuilder code = new StringBuilder();
        Node current = node;
        while (current != null && current.parent != null) {
            if (current.parent.left == current) {
                code.append('0');
            } else {
                code.append('1');
            }
            current = current.parent;
        }
        return code.reverse().toString();
    }

    public void updateTree(char symbol) {
        Node current;

        if (!contains(symbol)) {
            Node internal = nyt;
            Node newNYT = new Node('\0', 0, nextOrder--);
            Node newSymbolNode = new Node(symbol, 0, nextOrder--);

            internal.left = newNYT;
            internal.right = newSymbolNode;
            newNYT.parent = internal;
            newSymbolNode.parent = internal;
            internal.symbol = '\0';

            symbolNodes.put(symbol, newSymbolNode);
            nyt = newNYT;
            current = newSymbolNode;
        } else {
            current = symbolNodes.get(symbol);
        }

        while (current != null) {
            Node leader = findLeader(current.weight, current);
            if (leader != null && leader != current && leader != current.parent) {
                swapNodes(current, leader);
            }
            current.weight++;
            current = current.parent;
        }
    }

    private Node findLeader(int weight, Node current) {
        List<Node> allNodes = new ArrayList<>();
        collectNodes(root, allNodes);
        Node leader = current;
        for (Node node : allNodes) {
            if (node.weight == weight && node.order > leader.order && node != current.parent) {
                leader = node;
            }
        }
        return leader;
    }

    private void collectNodes(Node node, List<Node> nodes) {
        if (node == null) {
            return;
        }
        nodes.add(node);
        collectNodes(node.left, nodes);
        collectNodes(node.right, nodes);
    }

    private void swapNodes(Node a, Node b) {
        if (a == null || b == null || a.parent == null || b.parent == null || a == b) {
            return;
        }

        Node aParent = a.parent;
        Node bParent = b.parent;

        if (aParent.left == a) {
            aParent.left = b;
        } else {
            aParent.right = b;
        }

        if (bParent.left == b) {
            bParent.left = a;
        } else {
            bParent.right = a;
        }

        a.parent = bParent;
        b.parent = aParent;

        int tempOrder = a.order;
        a.order = b.order;
        b.order = tempOrder;

        if (root == a) {
            root = b;
        } else if (root == b) {
            root = a;
        }
    }

    public String toDetailedString() {
        StringBuilder sb = new StringBuilder();
        appendDetails(root, "", sb);
        return sb.toString();
    }

    private void appendDetails(Node node, String code, StringBuilder sb) {
        if (node == null) {
            return;
        }

        if (node.isLeaf()) {
            if (node.isNYT()) {
                sb.append("NYT node with code ")
                  .append(code.isEmpty() ? "(root)" : code)
                  .append(" and count ")
                  .append(node.weight)
                  .append('\n');
            } else {
                sb.append("symbol '")
                  .append(printable(node.symbol))
                  .append("' with code ")
                  .append(code)
                  .append(" and count ")
                  .append(node.weight)
                  .append('\n');
            }
        }

        appendDetails(node.left, code + "0", sb);
        appendDetails(node.right, code + "1", sb);
    }

    private String printable(char c) {
        switch (c) {
            case '\n': return "\\n";
            case '\t': return "\\t";
            case ' ': return "space";
            default: return Character.toString(c);
        }
    }
}
