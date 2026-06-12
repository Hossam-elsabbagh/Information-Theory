public class Encoder {
    private final HuffmanTree tree;

    public Encoder() {
        this.tree = new HuffmanTree();
    }

    public HuffmanTree getTree() {
        return tree;
    }

    public String encode(String text) {
        StringBuilder encoded = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (tree.contains(c)) {
                encoded.append(tree.getCode(c));
            } else {
                encoded.append(tree.getCode(tree.getNYT()));
                encoded.append(to8BitBinary(c));
            }

            tree.updateTree(c);

            System.out.println("After encoding character No " + (i + 1) + " ('" + printable(c) + "'), the compressed stream is '")
;            System.out.println(encoded + "'");
            System.out.println("The tree contains mainly the following nodes:");
            System.out.print(tree.toDetailedString());
            System.out.println("--------------------------------------------------");
        }

        return encoded.toString();
    }

    public static String to8BitBinary(char c) {
        String binary = Integer.toBinaryString(c);
        if (binary.length() > 8) {
            binary = binary.substring(binary.length() - 8);
        }
        return String.format("%8s", binary).replace(' ', '0');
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
