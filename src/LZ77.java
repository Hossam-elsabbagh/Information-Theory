import java.util.*;
import java.io.*;

/**
 * LZ77 Compression and Decompression Implementation
 * This program implements the LZ77 algorithm for text compression.
 */
public class LZ77 {
    
    // Default window sizes for the algorithm
    private static final int DEFAULT_SEARCH_BUFFER_SIZE = 4096;  // Size of search buffer (sliding window)
    private static final int LOOKAHEAD_BUFFER_SIZE = 15; // Size of lookahead buffer
    
    /**
     * Represents an LZ77 tag/tuple (offset, length, nextChar)
     */
    static class Tag {
        int offset;     // Distance back in the search buffer
        int length;     // Length of the match
        char nextChar;  // Next character after the match
        
        Tag(int offset, int length, char nextChar) {
            this.offset = offset;
            this.length = length;
            this.nextChar = nextChar;
        }
        
        @Override
        public String toString() {
            return "(" + offset + "," + length + "," + nextChar + ")";
        }
        
        /**
         * Parse a tag from string format "(offset,length,char)"
         */
        static Tag fromString(String s) {
            s = s.trim();
            if (s.startsWith("(") && s.endsWith(")")) {
                s = s.substring(1, s.length() - 1);
                
                // Find the first comma
                int firstComma = s.indexOf(',');
                // Find the second comma
                int secondComma = s.indexOf(',', firstComma + 1);
                
                int offset = Integer.parseInt(s.substring(0, firstComma).trim());
                int length = Integer.parseInt(s.substring(firstComma + 1, secondComma).trim());
                
                // The rest is the character (handle special cases)
                String charPart = s.substring(secondComma + 1);
                char nextChar;
                if (charPart.isEmpty()) {
                    nextChar = '\0';  // Empty means null character (end of text)
                } else {
                    nextChar = charPart.charAt(0);
                }
                
                return new Tag(offset, length, nextChar);
            }
            return null;
        }
    }
    
    /**
     * Compress method: Takes text input and window size, prints LZ77 tags to console
     * @param text The plain text to compress
     * @param windowSize The size of the search buffer (sliding window)
     */
    public static void compress(String text, int windowSize) {
        if (text.isEmpty()) {
            System.out.println("Error: Input text is empty.");
            return;
        }
        
        List<Tag> tags = new ArrayList<>();
        int currentPos = 0;
        
        while (currentPos < text.length()) {
            int bestOffset = 0;
            int bestLength = 0;
            
            // Define the search buffer start position
            int searchStart = Math.max(0, currentPos - windowSize);
            
            // Define the lookahead buffer end position
            int lookaheadEnd = Math.min(text.length(), currentPos + LOOKAHEAD_BUFFER_SIZE);
            
            // Search for the longest match in the search buffer
            for (int i = searchStart; i < currentPos; i++) {
                int matchLength = 0;
                
                // Try to match as many characters as possible
                // This handles repetitive sequences by allowing match to extend beyond current position
                while (currentPos + matchLength < lookaheadEnd) {
                    // For repetitive sequences, use modulo to wrap around
                    int searchIndex = i + (matchLength % (currentPos - i));
                    
                    if (text.charAt(searchIndex) == text.charAt(currentPos + matchLength)) {
                        matchLength++;
                    } else {
                        break;
                    }
                }
                
                // Update best match if this one is longer
                if (matchLength > bestLength) {
                    bestLength = matchLength;
                    bestOffset = currentPos - i;
                }
            }
            
            // Get the next character after the match
            char nextChar;
            if (currentPos + bestLength < text.length()) {
                nextChar = text.charAt(currentPos + bestLength);
            } else {
                // End of text - use null character
                nextChar = '\0';
            }
            
            // Create and add the tag
            tags.add(new Tag(bestOffset, bestLength, nextChar));
            
            // Move position forward
            currentPos += bestLength + 1;
        }
        
        // Calculate sizes
        int originalSize = text.length();
        int compressedSize = calculateCompressedSize(tags);
        
        // Print results to console
        System.out.println("\n--- Compression Result ---");
        System.out.println("Original text: " + text);
        System.out.println("Original text size: " + originalSize + " bytes");
        System.out.println("\nCompressed tags:");
        for (Tag tag : tags) {
            System.out.println(tag.toString());
        }
        System.out.println("\nCompressed data size: " + compressedSize + " bytes");
        System.out.println("Number of tags: " + tags.size());
        
        // Write to output file
        try (PrintWriter writer = new PrintWriter(new FileWriter("compressed_output.txt"))) {
            writer.println("--- Compression Result ---");
            writer.println("Original text: " + text);
            writer.println("Original text size: " + originalSize + " bytes");
            writer.println();
            writer.println("Compressed tags:");
            for (Tag tag : tags) {
                writer.println(tag.toString());
            }
            writer.println();
            writer.println("Compressed data size: " + compressedSize + " bytes");
            writer.println("Number of tags: " + tags.size());
            System.out.println("\nOutput saved to: compressed_output.txt");
        } catch (IOException e) {
            System.out.println("Error writing to file: " + e.getMessage());
        }
    }
    
    /**
     * Decompress method: Takes LZ77 tags as input and prints decompressed text
     * @param tagsInput The string containing LZ77 tags (one per line or space-separated)
     */
    public static void decompress(String tagsInput) {
        List<Tag> tags = parseTags(tagsInput);
        
        if (tags.isEmpty()) {
            System.out.println("Error: No valid tags found in input.");
            return;
        }
        
        StringBuilder decompressed = new StringBuilder();
        
        for (Tag tag : tags) {
            // If there's a match (offset > 0 and length > 0), copy from the buffer
            if (tag.offset > 0 && tag.length > 0) {
                int startPos = decompressed.length() - tag.offset;
                
                // Handle repetitive sequences
                for (int i = 0; i < tag.length; i++) {
                    int sourceIndex = startPos + (i % tag.offset);
                    decompressed.append(decompressed.charAt(sourceIndex));
                }
            }
            
            // Append the next character (if not null)
            if (tag.nextChar != '\0') {
                decompressed.append(tag.nextChar);
            }
        }
        
        // Print results to console
        System.out.println("\n--- Decompression Result ---");
        System.out.println("Decompressed text: " + decompressed.toString());
        System.out.println("Decompressed text size: " + decompressed.length() + " bytes");
        
        // Write to output file
        try (PrintWriter writer = new PrintWriter(new FileWriter("decompressed_output.txt"))) {
            writer.println("--- Decompression Result ---");
            writer.println("Decompressed text: " + decompressed.toString());
            writer.println("Decompressed text size: " + decompressed.length() + " bytes");
            System.out.println("\nOutput saved to: decompressed_output.txt");
        } catch (IOException e) {
            System.out.println("Error writing to file: " + e.getMessage());
        }
    }
    
    /**
     * Parse tags from string input (handles multiple formats)
     */
    private static List<Tag> parseTags(String input) {
        List<Tag> tags = new ArrayList<>();
        
        // Find all tags using pattern matching
        int i = 0;
        while (i < input.length()) {
            int start = input.indexOf('(', i);
            if (start == -1) break;
            
            int end = input.indexOf(')', start);
            if (end == -1) break;
            
            String tagStr = input.substring(start, end + 1);
            Tag tag = Tag.fromString(tagStr);
            if (tag != null) {
                tags.add(tag);
            }
            i = end + 1;
        }
        
        return tags;
    }
    
    /**
     * Calculate the size of compressed data (as text representation)
     */
    private static int calculateCompressedSize(List<Tag> tags) {
        int size = 0;
        for (Tag tag : tags) {
            size += tag.toString().length() + 1; // +1 for newline/separator
        }
        return size;
    }
    
    /**
     * Main method: Interactive menu for compression/decompression
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("========================================");
        System.out.println("     LZ77 Compression/Decompression     ");
        System.out.println("========================================");
        
        while (true) {
            System.out.println("\nPlease select an option:");
            System.out.println("1. Compress text");
            System.out.println("2. Decompress tags");
            System.out.println("3. Exit");
            System.out.print("\nEnter your choice (1-3): ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    System.out.print("Enter the text to compress: ");
                    String textToCompress = scanner.nextLine();
                    System.out.print("Enter the window size (default 4096): ");
                    String windowInput = scanner.nextLine().trim();
                    int windowSize = DEFAULT_SEARCH_BUFFER_SIZE;
                    if (!windowInput.isEmpty()) {
                        try {
                            windowSize = Integer.parseInt(windowInput);
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid window size, using default: " + DEFAULT_SEARCH_BUFFER_SIZE);
                        }
                    }
                    compress(textToCompress, windowSize);
                    break;
                    
                case "2":
                    System.out.println("Enter the LZ77 tags (e.g., (0,0,A)(1,1,B) or one per line, type 'done' when finished):");
                    StringBuilder tagsBuilder = new StringBuilder();
                    String line;
                    while (!(line = scanner.nextLine()).equalsIgnoreCase("done")) {
                        tagsBuilder.append(line).append(" ");
                    }
                    decompress(tagsBuilder.toString());
                    break;
                    
                case "3":
                    System.out.println("Thank you for using LZ77 Compression tool. Goodbye!");
                    scanner.close();
                    return;
                    
                default:
                    System.out.println("Invalid choice. Please enter 1, 2, or 3.");
            }
        }
    }
}
