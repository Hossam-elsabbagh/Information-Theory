import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class HuffmanTreeVisualizer extends JFrame {
    private final JTextField inputField;
    private final JButton startButton;
    private final JButton nextButton;
    private final JButton prevButton;
    private final JLabel statusLabel;
    private final JLabel currentCharLabel;
    private final JTextArea encodedArea;
    private final TreePanel treePanel;

    private List<Snapshot> snapshots;
    private int currentIndex;

    public HuffmanTreeVisualizer() {
        super("Adaptive Huffman Tree Visualizer");
        this.snapshots = new ArrayList<>();
        this.currentIndex = -1;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 760);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JPanel inputPanel = new JPanel(new BorderLayout(8, 8));
        JLabel inputLabel = new JLabel("Enter message:");
        inputField = new JTextField("HELLO");
        startButton = new JButton("Build Visualization");

        inputPanel.add(inputLabel, BorderLayout.WEST);
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(startButton, BorderLayout.EAST);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        prevButton = new JButton("Previous Step");
        nextButton = new JButton("Next Step");
        statusLabel = new JLabel("Build the message first.");
        currentCharLabel = new JLabel("Current character: -");
        prevButton.setEnabled(false);
        nextButton.setEnabled(false);

        controlPanel.add(prevButton);
        controlPanel.add(nextButton);
        controlPanel.add(Box.createHorizontalStrut(20));
        controlPanel.add(statusLabel);
        controlPanel.add(Box.createHorizontalStrut(20));
        controlPanel.add(currentCharLabel);

        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(controlPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.22);

        JPanel infoPanel = new JPanel(new BorderLayout(8, 8));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        encodedArea = new JTextArea();
        encodedArea.setEditable(false);
        encodedArea.setLineWrap(true);
        encodedArea.setWrapStyleWord(true);
        encodedArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        encodedArea.setBorder(BorderFactory.createTitledBorder("Encoded stream so far"));

        JTextArea helpArea = new JTextArea();
        helpArea.setEditable(false);
        helpArea.setLineWrap(true);
        helpArea.setWrapStyleWord(true);
        helpArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        helpArea.setText(
                "How to read the drawing:\n" +
                "• Each node shows [symbol | count | order].\n" +
                "• Internal nodes are shown as * .\n" +
                "• The NYT node is the special empty node used for new symbols.\n" +
                "• Edge labels 0 and 1 represent the binary code path.\n" +
                "• Move step by step to see the real tree update after every encoded character.");
        helpArea.setBorder(BorderFactory.createTitledBorder("Visualization guide"));

        infoPanel.add(new JScrollPane(encodedArea), BorderLayout.CENTER);
        infoPanel.add(helpArea, BorderLayout.EAST);

        splitPane.setTopComponent(infoPanel);

        treePanel = new TreePanel();
        JScrollPane treeScroll = new JScrollPane(treePanel);
        treeScroll.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        splitPane.setBottomComponent(treeScroll);

        add(splitPane, BorderLayout.CENTER);

        startButton.addActionListener(e -> buildSnapshots());
        nextButton.addActionListener(e -> showSnapshot(currentIndex + 1));
        prevButton.addActionListener(e -> showSnapshot(currentIndex - 1));
    }

    private void buildSnapshots() {
        String message = inputField.getText();
        if (message == null) {
            message = "";
        }

        snapshots = createSnapshots(message);
        if (snapshots.isEmpty()) {
            currentIndex = -1;
            treePanel.setRoot(null);
            encodedArea.setText("");
            statusLabel.setText("Message is empty.");
            currentCharLabel.setText("Current character: -");
            prevButton.setEnabled(false);
            nextButton.setEnabled(false);
            treePanel.repaint();
            return;
        }

        showSnapshot(0);
    }

    private void showSnapshot(int index) {
        if (index < 0 || index >= snapshots.size()) {
            return;
        }

        currentIndex = index;
        Snapshot snapshot = snapshots.get(index);
        treePanel.setRoot(snapshot.root);
        encodedArea.setText(snapshot.encodedStream);
        statusLabel.setText("Step " + snapshot.step + " of " + snapshots.size());
        currentCharLabel.setText("Current character: '" + printable(snapshot.symbol) + "'");

        prevButton.setEnabled(currentIndex > 0);
        nextButton.setEnabled(currentIndex < snapshots.size() - 1);

        treePanel.revalidate();
        treePanel.repaint();
    }

    private List<Snapshot> createSnapshots(String message) {
        List<Snapshot> result = new ArrayList<>();
        HuffmanTree tree = new HuffmanTree();
        StringBuilder encoded = new StringBuilder();

        for (int i = 0; i < message.length(); i++) {
            char c = message.charAt(i);

            if (tree.contains(c)) {
                encoded.append(tree.getCode(c));
            } else {
                encoded.append(tree.getCode(tree.getNYT()));
                encoded.append(Encoder.to8BitBinary(c));
            }

            tree.updateTree(c);
            Node rootCopy = cloneTree(tree.getRoot(), null);
            result.add(new Snapshot(rootCopy, encoded.toString(), c, i + 1));
        }

        return result;
    }

    private Node cloneTree(Node node, Node parent) {
        if (node == null) {
            return null;
        }
        Node copy = new Node(node.symbol, node.weight, node.order);
        copy.parent = parent;
        copy.left = cloneTree(node.left, copy);
        copy.right = cloneTree(node.right, copy);
        return copy;
    }

    private String printable(char c) {
        switch (c) {
            case '\n': return "\\n";
            case '\t': return "\\t";
            case ' ': return "space";
            default: return Character.toString(c);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            HuffmanTreeVisualizer visualizer = new HuffmanTreeVisualizer();
            visualizer.setVisible(true);
        });
    }

    private static class Snapshot {
        Node root;
        String encodedStream;
        char symbol;
        int step;

        Snapshot(Node root, String encodedStream, char symbol, int step) {
            this.root = root;
            this.encodedStream = encodedStream;
            this.symbol = symbol;
            this.step = step;
        }
    }

    private static class TreePanel extends JPanel {
        private static final int NODE_WIDTH = 92;
        private static final int NODE_HEIGHT = 34;
        private static final int LEVEL_GAP = 90;
        private Node root;

        TreePanel() {
            setBackground(Color.WHITE);
        }

        void setRoot(Node root) {
            this.root = root;
            int depth = treeDepth(root);
            int leaves = Math.max(1, countLeaves(root));
            int width = Math.max(1000, leaves * 140);
            int height = Math.max(450, depth * LEVEL_GAP + 120);
            setPreferredSize(new Dimension(width, height));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (root == null) {
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
                g.drawString("No tree to display yet.", 30, 40);
                return;
            }

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            drawTree(g2, root, getWidth() / 2, 50, Math.max(80, getWidth() / 4));
        }

        private void drawTree(Graphics2D g2, Node node, int x, int y, int horizontalGap) {
            if (node == null) {
                return;
            }

            int childY = y + LEVEL_GAP;
            int nextGap = Math.max(50, horizontalGap / 2);

            if (node.left != null) {
                int childX = x - horizontalGap;
                drawEdge(g2, x, y, childX, childY, "0");
                drawTree(g2, node.left, childX, childY, nextGap);
            }
            if (node.right != null) {
                int childX = x + horizontalGap;
                drawEdge(g2, x, y, childX, childY, "1");
                drawTree(g2, node.right, childX, childY, nextGap);
            }

            drawNode(g2, node, x, y);
        }

        private void drawEdge(Graphics2D g2, int x1, int y1, int x2, int y2, String label) {
            int startX = x1;
            int startY = y1 + NODE_HEIGHT / 2;
            int endX = x2;
            int endY = y2 - NODE_HEIGHT / 2;

            g2.setColor(Color.DARK_GRAY);
            g2.drawLine(startX, startY, endX, endY);

            int labelX = (startX + endX) / 2;
            int labelY = (startY + endY) / 2;
            g2.setColor(new Color(20, 70, 160));
            g2.drawString(label, labelX, labelY);
        }

        private void drawNode(Graphics2D g2, Node node, int x, int y) {
            int left = x - NODE_WIDTH / 2;
            int top = y - NODE_HEIGHT / 2;

            if (node.isNYT()) {
                g2.setColor(new Color(255, 245, 204));
            } else if (node.isLeaf()) {
                g2.setColor(new Color(220, 235, 255));
            } else {
                g2.setColor(new Color(224, 224, 224));
            }
            g2.fillRoundRect(left, top, NODE_WIDTH, NODE_HEIGHT, 18, 18);
            g2.setColor(Color.BLACK);
            g2.drawRoundRect(left, top, NODE_WIDTH, NODE_HEIGHT, 18, 18);

            String text = formatNode(node);
            FontMetrics fm = g2.getFontMetrics();
            int textX = x - fm.stringWidth(text) / 2;
            int textY = y + fm.getAscent() / 2 - 2;
            g2.drawString(text, textX, textY);
        }

        private String formatNode(Node node) {
            String symbol;
            if (node.isNYT()) {
                symbol = "NYT";
            } else if (!node.isLeaf()) {
                symbol = "*";
            } else if (node.symbol == ' ') {
                symbol = "sp";
            } else if (node.symbol == '\n') {
                symbol = "\\n";
            } else if (node.symbol == '\t') {
                symbol = "\\t";
            } else {
                symbol = Character.toString(node.symbol);
            }
            return "[" + symbol + "|" + node.weight + "|" + node.order + "]";
        }

        private int treeDepth(Node node) {
            if (node == null) {
                return 0;
            }
            return 1 + Math.max(treeDepth(node.left), treeDepth(node.right));
        }

        private int countLeaves(Node node) {
            if (node == null) {
                return 0;
            }
            if (node.isLeaf()) {
                return 1;
            }
            return countLeaves(node.left) + countLeaves(node.right);
        }
    }
}
