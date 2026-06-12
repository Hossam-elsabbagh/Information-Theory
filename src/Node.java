public class Node {
    char symbol;
    int weight;
    int order;
    Node left;
    Node right;
    Node parent;

    public Node(char symbol, int weight, int order) {
        this.symbol = symbol;
        this.weight = weight;
        this.order = order;
    }

    public boolean isLeaf() {
        return left == null && right == null;
    }

    public boolean isNYT() {
        return isLeaf() && symbol == '\0' && weight == 0;
    }
}
