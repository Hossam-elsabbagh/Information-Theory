# Information Theory – All Projects in One Java Suite

This repository merges all supplied **DSAI 325 – Introduction to Information Theory** assignments and projects into one organized Java application. The original algorithms, sample data, reports, and reference outputs are preserved, while a new main menu gives one entry point for every project.

The report files keep their original student information and formatting.

## First Project List

When the application starts, the first list is:

1. **LZ77**
2. **LZ78**
3. **Standard Huffman Coding**
4. **Arithmetic Coding**
5. **Adaptive Huffman Coding**
6. **2-D Feed-Backward Predictive Coding (DPCM)**
7. **Vector Quantization for Image Compression**
0. **Exit**

Each project opens its own numbered submenu or parameter list. Exiting a project returns to this main list.

## Project Summary

### 1. LZ77

**Purpose:** Compress and decompress text using a sliding search buffer and look-ahead buffer.

**Project menu:**

1. Compress text
2. Decompress LZ77 tags
3. Return to the suite after exiting

**Compressed tag format:** `(offset, length, nextCharacter)`

**Workspace:** `workspace/01_LZ77/`

**Main outputs:**

- `compressed_output.txt`
- `decompressed_output.txt`

### 2. LZ78

**Purpose:** Build a dictionary of phrases and represent new phrases using tags.

**Project menu:**

1. Compress a text file
2. Decompress a binary file
0. Back to the main project list

**Tag format:** `<dictionaryPosition, nextCharacter>`

**Workspace:** `workspace/02_LZ78/`

**Included samples:** `input1.txt` through `input4.txt`

### 3. Standard Huffman Coding

**Purpose:** Create a static Huffman tree from symbol frequencies, encode text into a binary stream, and decode it using the same frequency model.

**Project menu:**

1. Encode a file
2. Decode a compressed file
3. Return to the suite after exiting

**Workspace:** `workspace/03_Standard_Huffman/`

**Important decoding input:** The decoder requests the original input file so it can rebuild the same Huffman tree.

**Main outputs:**

- `compressed.bin`
- `output.txt`

The merged version stores the exact encoded bit length in the binary file, preventing trailing zero bits from being lost.

### 4. Arithmetic Coding

**Purpose:** Compress text using cumulative probability intervals and a binary arithmetic-coding representation.

**Project menu:**

1. Compress
2. Decompress
3. Return to the suite after exiting

**Workspace:** `workspace/04_Arithmetic_Coding/`

For an input named `Input.txt`, compression creates:

- `Input.bin`
- `Input_probabilities.txt`

Decompression uses both files and creates `Input_decoded.txt`.

### 5. Adaptive Huffman Coding

**Purpose:** Update the Huffman tree while symbols are being processed, without requiring a frequency table in advance.

**Project menu:**

1. Encode a plain-text message
2. Decode a binary stream
3. Open the Huffman tree visualizer
0. Back

**Workspace:** `workspace/05_Adaptive_Huffman/`

**Main outputs:**

- `output/encoded.txt`
- `output/decoded.txt`

The visualizer requires a normal desktop graphical environment.

### 6. 2-D Feed-Backward Predictive Coding (DPCM)

**Purpose:** Compress a grayscale image by predicting every pixel from already reconstructed neighboring pixels, quantizing the prediction error, and reconstructing the image.

**Predictor list:**

1. Order-1 predictor
2. Order-2 predictor
3. Adaptive predictor
4. All predictors

**Quantization-level list:**

1. 8 levels
2. 16 levels
3. 32 levels
4. All levels

**Project menu:**

1. Run a custom configuration
2. Run all predictors and all supplied levels
0. Back

**Workspace:** `workspace/06_DPCM/`

**Default sample:** `input/test_gray.png`

**Generated results:**

- Original grayscale image
- Reconstructed image for every selected configuration
- Encoded residual-index text files
- `results.csv`
- Mean Squared Error (MSE)
- Compression ratio

The reference report compares Order-1, Order-2, and Adaptive predictors at 8, 16, and 32 quantization levels.

### 7. Vector Quantization

**Purpose:** Compress a grayscale image by dividing it into blocks, building a codebook with LBG splitting and K-Means refinement, and replacing each block with its nearest codebook index.

**Project menu:**

1. Run a custom configuration
2. Run the gradient sample with block size `4 × 4` and `K = 16`
3. Run the checker sample with block size `4 × 4` and `K = 8`
0. Back

**Workspace:** `workspace/07_Vector_Quantization/`

**Inputs:**

- Input image
- Output image path
- Block height
- Block width
- Number of codebook vectors `K`
- Maximum K-Means iterations

**Generated results:**

- Reconstructed grayscale image
- `codebook.txt`
- `labels.txt`
- MSE
- Compression ratio ignoring the codebook
- Compression ratio including the codebook

## Folder Structure

```text
Information_Theory_All_Projects/
├── README.md
├── PROJECT_LIST.txt
├── run.bat
├── run.sh
├── src/
│   ├── InformationTheorySuite.java
│   ├── LZ77.java
│   ├── LZ78.java
│   ├── HuffmanApp.java
│   ├── ArithmeticCodingAssignment.java
│   ├── AdaptiveHuffmanMenu.java
│   ├── AdaptiveHuffman.java
│   ├── Encoder.java
│   ├── Decoder.java
│   ├── HuffmanTree.java
│   ├── Node.java
│   ├── HuffmanTreeVisualizer.java
│   ├── DPCMMenu.java
│   ├── DPCM.java
│   ├── VectorQuantizationMenu.java
│   └── VectorQuantization.java
├── reports/
│   ├── 01_LZ77_Report.txt
│   ├── 02_LZ78_Assignment_Report.pdf
│   ├── 03_Standard_Huffman_Report.pdf
│   ├── 04_Arithmetic_Coding_Report.pdf
│   ├── 05_Adaptive_Huffman_Mini_Project.pdf
│   ├── 06_DPCM_Assignment_Report.pdf
│   └── 07_Vector_Quantization_Term_Project.pdf
└── workspace/
    ├── 01_LZ77/
    ├── 02_LZ78/
    ├── 03_Standard_Huffman/
    ├── 04_Arithmetic_Coding/
    ├── 05_Adaptive_Huffman/
    ├── 06_DPCM/
    └── 07_Vector_Quantization/
```

Each project is launched inside its own workspace. Therefore, fixed output names from the original projects do not overwrite files belonging to another project.

## Requirements

- **Java Development Kit:** JDK 11 or newer
- Recommended: JDK 17 or JDK 21
- No external Java libraries are required

Check Java installation:

```bash
java -version
javac -version
```

## Run on Windows

1. Extract the ZIP file.
2. Open the extracted folder.
3. Double-click `run.bat`.

Or run from Command Prompt:

```bat
run.bat
```

The script compiles all Java files into `build\` and starts the unified menu.

## Run on Linux or macOS

From a terminal inside the project folder:

```bash
chmod +x run.sh
./run.sh
```

The script compiles all Java files into `build/` and starts the unified menu.

## Manual Compilation

### Windows

```bat
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d build @sources.txt
java -cp build InformationTheorySuite
```

### Linux or macOS

```bash
mkdir -p build
find src -name "*.java" -print0 | xargs -0 javac -encoding UTF-8 -d build
java -cp build InformationTheorySuite
```

## Direct Execution of Individual Projects

After compilation, individual classes can also be run directly:

```bash
java -cp build LZ77
java -cp build LZ78
java -cp build HuffmanApp
java -cp build ArithmeticCodingAssignment
java -cp build AdaptiveHuffmanMenu
java -cp build DPCMMenu
java -cp build VectorQuantizationMenu
```

For direct execution, start the command from the relevant workspace or provide full input/output paths.

## Metrics Used

### Compression Ratio

Most projects compare original size with compressed size. Some supplied implementations report `original/compressed`, while the Arithmetic Coding source reports compressed bits relative to original bits. Read the label printed by the selected project when comparing results.

### Mean Squared Error

DPCM and Vector Quantization are lossy image-compression projects. They use MSE to measure reconstruction error:

```text
MSE = average of (original pixel - reconstructed pixel)^2
```

A lower MSE means that the reconstructed image is closer to the original image.

## Notes

- Sample input data and reference outputs from the supplied ZIP files are included.
- Compiled `.class` files from the original ZIP files were intentionally excluded; the run scripts rebuild the program from source.
- All original reports are stored in `reports/`.
- Generated output files remain inside the selected project workspace.
- The image projects require readable image paths and writable output folders.
- Adaptive Huffman visualization uses Java Swing and will not open in a headless terminal environment.

## Troubleshooting

**`javac` is not recognized:** Install a JDK, not only a Java Runtime Environment, and add its `bin` folder to the system PATH.

**Input file not found:** The project runs inside its own workspace. Use the supplied relative paths shown in this README or enter an absolute path.

**Visualizer does not open:** Run the project on a desktop computer with graphical display support.

**Output file already exists:** The program may overwrite a previous output with the same name. Rename or move important previous results before running the same test again.
