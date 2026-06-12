Adaptive Huffman Coding Project
===============================

Files
-----
- src/AdaptiveHuffman.java         -> console program for encoding/decoding
- src/Node.java                    -> tree node structure
- src/HuffmanTree.java             -> adaptive Huffman tree logic
- src/Encoder.java                 -> encoding process
- src/Decoder.java                 -> decoding process
- visualization/HuffmanTreeVisualizer.java -> real step-by-step tree visualization

How to run in VS Code terminal
------------------------------
1) Open the extracted folder in VS Code.
2) Open terminal in the project root folder.
3) Compile everything:

   javac src/*.java visualization/*.java

4) Run the console version:

   java -cp src AdaptiveHuffman

5) Run the bonus visualization:

   java -cp src:visualization HuffmanTreeVisualizer

   On Windows PowerShell / CMD use a semicolon instead of a colon:

   java -cp src;visualization HuffmanTreeVisualizer

Visualization notes
-------------------
- Type a message and press "Build Visualization".
- Use Next Step / Previous Step to move through the message.
- The tree shown is the real adaptive Huffman tree after each processed character.
- Each node is displayed as [symbol | count | order].
- Internal nodes are shown as * and the special node is shown as NYT.
