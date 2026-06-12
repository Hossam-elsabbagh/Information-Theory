import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class ArithmeticCodingAssignment {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArithmeticCoding coder = new ArithmeticCoding();

        while (true) {
            System.out.println("\n===== Binary Arithmetic Coding =====");
            System.out.println("1) Compress");
            System.out.println("2) Decompress");
            System.out.println("3) Exit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            try {
                if (choice.equals("1")) {
                    System.out.print("Enter path of the input text file: ");
                    String inputPath = scanner.nextLine().trim();
                    CompressionResult result = coder.compress(inputPath);
                    System.out.println("Compression completed successfully.");
                    System.out.println("Probability file: " + result.probabilityFilePath);
                    System.out.println("Compressed file : " + result.binaryFilePath);
                    System.out.println("Original text size      = " + result.originalSizeBits + " bits");
                    System.out.println("Compressed data size    = " + result.compressedSizeBits + " bits");
                    System.out.printf(Locale.US, "Compression ratio       = %.4f%n", result.compressionRatio);
                } else if (choice.equals("2")) {
                    System.out.print("Enter path of the .bin file: ");
                    String binPath = scanner.nextLine().trim();
                    System.out.print("Enter path of the probabilities file: ");
                    String probPath = scanner.nextLine().trim();
                    String outputPath = coder.decompress(binPath, probPath);
                    System.out.println("Decompression completed successfully.");
                    System.out.println("Output text file: " + outputPath);
                } else if (choice.equals("3")) {
                    System.out.println("Program terminated.");
                    break;
                } else {
                    System.out.println("Invalid choice. Please enter 1, 2, or 3.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    static class ArithmeticCoding {

        public CompressionResult compress(String inputFilePath) throws IOException {
            Path inputPath = Paths.get(inputFilePath);
            if (!Files.exists(inputPath)) {
                throw new FileNotFoundException("Input text file does not exist.");
            }

            String text = Files.readString(inputPath, StandardCharsets.UTF_8);
            if (text.isEmpty()) {
                throw new IllegalArgumentException("Input text file is empty.");
            }

            ProbabilityModel model = ProbabilityModel.fromText(text);
            int k = bitsForFinalHalf(model.minProbability);

            double low = 0.0;
            double high = 1.0;
            StringBuilder bitStream = new StringBuilder();

            for (char symbol : text.toCharArray()) {
                Interval interval = model.intervals.get(symbol);
                double range = high - low;
                double newLow = low + range * interval.low;
                double newHigh = low + range * interval.high;
                low = newLow;
                high = newHigh;

                while (true) {
                    if (high <= 0.5) {
                        bitStream.append('0');
                        low *= 2.0;
                        high *= 2.0;
                    } else if (low >= 0.5) {
                        bitStream.append('1');
                        low = 2.0 * (low - 0.5);
                        high = 2.0 * (high - 0.5);
                    } else {
                        break;
                    }
                }
            }

            while (true) {
                if (high <= 0.5) {
                    bitStream.append('0');
                    low *= 2.0;
                    high *= 2.0;
                } else if (low >= 0.5) {
                    bitStream.append('1');
                    low = 2.0 * (low - 0.5);
                    high = 2.0 * (high - 0.5);
                } else {
                    break;
                }
            }

            bitStream.append("1");
            for (int i = 1; i < k; i++) {
                bitStream.append('0');
            }

            String baseName = removeExtension(inputPath.getFileName().toString());
            Path parent = inputPath.getParent() == null ? Paths.get(".") : inputPath.getParent();
            Path probPath = parent.resolve(baseName + "_probabilities.txt");
            Path binPath = parent.resolve(baseName + ".bin");

            writeProbabilityFile(probPath, model, text.length(), k);
            writeBitsAsBinaryFile(binPath, bitStream.toString());

            long originalBits = text.getBytes(StandardCharsets.UTF_8).length * 8L;
            long compressedBits = bitStream.length();
            double ratio = (double) compressedBits / originalBits;

            return new CompressionResult(probPath.toString(), binPath.toString(), originalBits, compressedBits, ratio);
        }

        public String decompress(String binFilePath, String probabilityFilePath) throws IOException {
            Path binPath = Paths.get(binFilePath);
            Path probPath = Paths.get(probabilityFilePath);

            if (!Files.exists(binPath)) {
                throw new FileNotFoundException("Compressed .bin file does not exist.");
            }
            if (!Files.exists(probPath)) {
                throw new FileNotFoundException("Probability file does not exist.");
            }

            ProbabilityFileData data = readProbabilityFile(probPath);
            String bits = readBitsFromBinaryFile(binPath);
            if (bits.length() < data.finalHalfBits) {
                throw new IllegalArgumentException("Compressed data is invalid or too short.");
            }

            double code = binaryFractionToDouble(bits);
            double low = 0.0;
            double high = 1.0;
            StringBuilder decoded = new StringBuilder();

            for (int i = 0; i < data.originalLength; i++) {
                double range = high - low;
                double value = (code - low) / range;
                char symbol = findSymbol(value, data.model);
                decoded.append(symbol);

                Interval interval = data.model.intervals.get(symbol);
                double newLow = low + range * interval.low;
                double newHigh = low + range * interval.high;
                low = newLow;
                high = newHigh;

                while (true) {
                    if (high <= 0.5) {
                        low *= 2.0;
                        high *= 2.0;
                        code *= 2.0;
                    } else if (low >= 0.5) {
                        low = 2.0 * (low - 0.5);
                        high = 2.0 * (high - 0.5);
                        code = 2.0 * (code - 0.5);
                    } else {
                        break;
                    }
                }
            }

            String outputName = removeExtension(binPath.getFileName().toString()) + "_decoded.txt";
            Path parent = binPath.getParent() == null ? Paths.get(".") : binPath.getParent();
            Path outputPath = parent.resolve(outputName);
            Files.writeString(outputPath, decoded.toString(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            return outputPath.toString();
        }

        private void writeProbabilityFile(Path filePath, ProbabilityModel model, int originalLength, int k) throws IOException {
            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                writer.write("LENGTH=" + originalLength);
                writer.newLine();
                writer.write("FINAL_HALF_BITS=" + k);
                writer.newLine();
                writer.write("SYMBOL\tUNICODE\tPROBABILITY");
                writer.newLine();
                for (char symbol : model.sortedSymbols) {
                    String printable = printableSymbol(symbol);
                    writer.write(printable + "\t" + (int) symbol + "\t" + String.format(Locale.US, "%.15f", model.probabilities.get(symbol)));
                    writer.newLine();
                }
            }
        }

        private ProbabilityFileData readProbabilityFile(Path filePath) throws IOException {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            if (lines.size() < 4) {
                throw new IllegalArgumentException("Probability file format is invalid.");
            }

            int originalLength = Integer.parseInt(lines.get(0).split("=", 2)[1].trim());
            int finalHalfBits = Integer.parseInt(lines.get(1).split("=", 2)[1].trim());

            Map<Character, Double> probabilities = new TreeMap<>();
            for (int i = 3; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\t");
                if (parts.length < 3) {
                    throw new IllegalArgumentException("Invalid probability file line: " + line);
                }
                int codePoint = Integer.parseInt(parts[1]);
                double probability = Double.parseDouble(parts[2]);
                probabilities.put((char) codePoint, probability);
            }

            ProbabilityModel model = ProbabilityModel.fromProbabilities(probabilities);
            return new ProbabilityFileData(model, originalLength, finalHalfBits);
        }

        private void writeBitsAsBinaryFile(Path filePath, String bits) throws IOException {
            try (DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(filePath)))) {
                dos.writeInt(bits.length());
                int currentByte = 0;
                int count = 0;
                for (int i = 0; i < bits.length(); i++) {
                    currentByte = (currentByte << 1) | (bits.charAt(i) - '0');
                    count++;
                    if (count == 8) {
                        dos.writeByte(currentByte);
                        currentByte = 0;
                        count = 0;
                    }
                }
                if (count > 0) {
                    currentByte <<= (8 - count);
                    dos.writeByte(currentByte);
                }
            }
        }

        private String readBitsFromBinaryFile(Path filePath) throws IOException {
            try (DataInputStream dis = new DataInputStream(new BufferedInputStream(Files.newInputStream(filePath)))) {
                int bitLength = dis.readInt();
                StringBuilder bits = new StringBuilder();
                while (dis.available() > 0) {
                    int value = dis.readUnsignedByte();
                    for (int i = 7; i >= 0; i--) {
                        bits.append(((value >> i) & 1));
                    }
                }
                if (bitLength > bits.length()) {
                    throw new IllegalArgumentException("Stored bit length exceeds available data.");
                }
                return bits.substring(0, bitLength);
            }
        }

        private double binaryFractionToDouble(String bits) {
            double value = 0.0;
            double weight = 0.5;
            for (int i = 0; i < bits.length(); i++) {
                if (bits.charAt(i) == '1') {
                    value += weight;
                }
                weight /= 2.0;
            }
            return value;
        }

        private char findSymbol(double value, ProbabilityModel model) {
            for (char symbol : model.sortedSymbols) {
                Interval interval = model.intervals.get(symbol);
                if (value >= interval.low && value < interval.high) {
                    return symbol;
                }
            }
            char last = model.sortedSymbols.get(model.sortedSymbols.size() - 1);
            Interval interval = model.intervals.get(last);
            if (Math.abs(value - interval.high) < 1e-12) {
                return last;
            }
            throw new IllegalStateException("Could not decode symbol for value: " + value);
        }

        private int bitsForFinalHalf(double minProbability) {
            if (minProbability <= 0.0) {
                throw new IllegalArgumentException("Minimum probability must be positive.");
            }
            return (int) Math.ceil(Math.log(1.0 / minProbability) / Math.log(2.0)) + 1;
        }

        private String removeExtension(String fileName) {
            int dotIndex = fileName.lastIndexOf('.');
            if (dotIndex == -1) return fileName;
            return fileName.substring(0, dotIndex);
        }

        private String printableSymbol(char c) {
            if (c == '\n') return "\\n";
            if (c == '\r') return "\\r";
            if (c == '\t') return "\\t";
            if (c == ' ') return "[space]";
            return Character.toString(c);
        }
    }

    static class ProbabilityModel {
        Map<Character, Double> probabilities;
        Map<Character, Interval> intervals;
        List<Character> sortedSymbols;
        double minProbability;

        static ProbabilityModel fromText(String text) {
            Map<Character, Integer> counts = new HashMap<>();
            for (char c : text.toCharArray()) {
                counts.put(c, counts.getOrDefault(c, 0) + 1);
            }

            int length = text.length();
            Map<Character, Double> probabilities = new TreeMap<>();
            for (Map.Entry<Character, Integer> entry : counts.entrySet()) {
                probabilities.put(entry.getKey(), entry.getValue() / (double) length);
            }

            return fromProbabilities(probabilities);
        }

        static ProbabilityModel fromProbabilities(Map<Character, Double> probabilities) {
            if (probabilities == null || probabilities.isEmpty()) {
                throw new IllegalArgumentException("Probability model cannot be empty.");
            }

            ProbabilityModel model = new ProbabilityModel();
            model.probabilities = new TreeMap<>(probabilities);
            model.intervals = new TreeMap<>();
            model.sortedSymbols = new ArrayList<>(model.probabilities.keySet());
            Collections.sort(model.sortedSymbols);

            double cumulative = 0.0;
            double minP = Double.MAX_VALUE;
            for (char symbol : model.sortedSymbols) {
                double p = model.probabilities.get(symbol);
                if (p <= 0.0) {
                    throw new IllegalArgumentException("All probabilities must be positive.");
                }
                model.intervals.put(symbol, new Interval(cumulative, cumulative + p));
                cumulative += p;
                minP = Math.min(minP, p);
            }

            double difference = Math.abs(cumulative - 1.0);
            if (difference > 1e-9) {
                char last = model.sortedSymbols.get(model.sortedSymbols.size() - 1);
                Interval lastInterval = model.intervals.get(last);
                model.intervals.put(last, new Interval(lastInterval.low, 1.0));
            }

            model.minProbability = minP;
            return model;
        }
    }

    static class Interval {
        double low;
        double high;

        Interval(double low, double high) {
            this.low = low;
            this.high = high;
        }
    }

    static class CompressionResult {
        String probabilityFilePath;
        String binaryFilePath;
        long originalSizeBits;
        long compressedSizeBits;
        double compressionRatio;

        CompressionResult(String probabilityFilePath, String binaryFilePath, long originalSizeBits,
                          long compressedSizeBits, double compressionRatio) {
            this.probabilityFilePath = probabilityFilePath;
            this.binaryFilePath = binaryFilePath;
            this.originalSizeBits = originalSizeBits;
            this.compressedSizeBits = compressedSizeBits;
            this.compressionRatio = compressionRatio;
        }
    }

    static class ProbabilityFileData {
        ProbabilityModel model;
        int originalLength;
        int finalHalfBits;

        ProbabilityFileData(ProbabilityModel model, int originalLength, int finalHalfBits) {
            this.model = model;
            this.originalLength = originalLength;
            this.finalHalfBits = finalHalfBits;
        }
    }
}
