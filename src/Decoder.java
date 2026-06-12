public class Decoder {
    private final HuffmanTree tree;

    public Decoder() {
        this.tree = new HuffmanTree();
    }

    public String decode(String encoded) {
        StringBuilder decoded = new StringBuilder();
        int index = 0;
        int step = 1;

        while (index < encoded.length()) {
            Node current = tree.getRoot();

            if (current.isNYT()) {
                if (index + 8 > encoded.length()) {
                    throw new IllegalArgumentException("Invalid encoded stream: missing ASCII bits for new symbol.");
                }
                char symbol = (char) Integer.parseInt(encoded.substring(index, index + 8), 2);
                index += 8;
                decoded.append(symbol);
                tree.updateTree(symbol);
                printStep(step++, symbol, encoded.substring(0, index));
                continue;
            }

            while (!current.isLeaf()) {
                if (index >= encoded.length()) {
                    throw new IllegalArgumentException("Invalid encoded stream: ended before reaching a leaf.");
                }
                char bit = encoded.charAt(index++);
                current = (bit == '0') ? current.left : current.right;
            }

            char symbol;
            if (current.isNYT()) {
                if (index + 8 > encoded.length()) {
                    throw new IllegalArgumentException("Invalid encoded stream: missing ASCII bits after NYT.");
                }
                symbol = (char) Integer.parseInt(encoded.substring(index, index + 8), 2);
                index += 8;
            } else {
                symbol = current.symbol;
            }

            decoded.append(symbol);
            tree.updateTree(symbol);
            printStep(step++, symbol, encoded.substring(0, index));
        }

        return decoded.toString();
    }

    private void printStep(int step, char symbol, String processedStream) {
        System.out.println("After decoding character No " + step + " ('" + printable(symbol) + "'), the processed stream is '")
;        System.out.println(processedStream + "'");
        System.out.println("The tree contains mainly the following nodes:");
        System.out.print(tree.toDetailedString());
        System.out.println("--------------------------------------------------");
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
