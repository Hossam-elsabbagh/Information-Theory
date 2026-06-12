import java.awt.image.BufferedImage;
import java.awt.Color;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;

public class VectorQuantization {
    static class Result {
        int width, height, paddedWidth, paddedHeight, blockH, blockW, k, numBlocks;
        double mse, compressionIgnoringCodebook, compressionIncludingCodebook;
        ArrayList<double[]> codebook;
        int[] labels;
        BufferedImage reconstructedImage;
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 5) {
            System.out.println("Usage: java VectorQuantization <inputImage> <outputImage> <blockHeight> <blockWidth> <K> [maxIterations]");
            System.out.println("Example: java VectorQuantization lena.png reconstructed.png 4 4 16 100");
            return;
        }

        String inputPath = args[0];
        String outputPath = args[1];
        int blockH = Integer.parseInt(args[2]);
        int blockW = Integer.parseInt(args[3]);
        int k = Integer.parseInt(args[4]);
        int maxIterations = args.length >= 6 ? Integer.parseInt(args[5]) : 100;

        if (blockH <= 0 || blockW <= 0 || k <= 0) {
            throw new IllegalArgumentException("blockHeight, blockWidth, and K must be positive.");
        }

        BufferedImage inputImage = ImageIO.read(new File(inputPath));
        if (inputImage == null) {
            throw new IOException("Cannot read input image: " + inputPath);
        }

        Result result = compressAndReconstruct(inputImage, blockH, blockW, k, maxIterations);

        String format = getFormat(outputPath);
        ImageIO.write(result.reconstructedImage, format, new File(outputPath));
        saveCodebook(result.codebook, blockH, blockW, "codebook.txt");
        saveLabels(result.labels, result.paddedWidth / blockW, "labels.txt");

        System.out.println("========== Vector Quantization Results ==========");
        System.out.println("Original image size       : " + result.width + " x " + result.height);
        System.out.println("Padded image size         : " + result.paddedWidth + " x " + result.paddedHeight);
        System.out.println("Block size                : " + blockH + " x " + blockW);
        System.out.println("K codebook vectors        : " + k);
        System.out.println("Number of blocks          : " + result.numBlocks);
        System.out.printf ("Mean Square Error         : %.4f%n", result.mse);
        System.out.printf ("CR ignoring codebook      : %.4f%n", result.compressionIgnoringCodebook);
        System.out.printf ("CR including codebook     : %.4f%n", result.compressionIncludingCodebook);
        System.out.println("Reconstructed image saved : " + outputPath);
        System.out.println("Codebook saved            : codebook.txt");
        System.out.println("Labels saved              : labels.txt");
    }

    static Result compressAndReconstruct(BufferedImage image, int blockH, int blockW, int k, int maxIterations) {
        int[][] gray = toGray(image);
        int height = gray.length;
        int width = gray[0].length;
        int paddedHeight = ((height + blockH - 1) / blockH) * blockH;
        int paddedWidth = ((width + blockW - 1) / blockW) * blockW;
        int[][] padded = padImage(gray, paddedHeight, paddedWidth);

        ArrayList<double[]> blocks = imageToBlocks(padded, blockH, blockW);
        ArrayList<double[]> codebook = buildCodebookLBG(blocks, k, maxIterations);
        int[] labels = assignLabels(blocks, codebook);
        int[][] reconstructedPadded = reconstructImage(labels, codebook, paddedHeight, paddedWidth, blockH, blockW);
        int[][] reconstructedOriginalSize = cropImage(reconstructedPadded, height, width);

        Result result = new Result();
        result.width = width;
        result.height = height;
        result.paddedWidth = paddedWidth;
        result.paddedHeight = paddedHeight;
        result.blockH = blockH;
        result.blockW = blockW;
        result.k = k;
        result.numBlocks = blocks.size();
        result.codebook = codebook;
        result.labels = labels;
        result.mse = calculateMSE(gray, reconstructedOriginalSize);
        result.reconstructedImage = grayToBufferedImage(reconstructedOriginalSize);
        calculateCompressionRatios(result);
        return result;
    }

    static int[][] toGray(BufferedImage image) {
        int w = image.getWidth();
        int h = image.getHeight();
        int[][] gray = new int[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = new Color(image.getRGB(x, y));
                int g = (int)Math.round(0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue());
                gray[y][x] = clamp(g);
            }
        }
        return gray;
    }

    static int[][] padImage(int[][] gray, int paddedHeight, int paddedWidth) {
        int height = gray.length;
        int width = gray[0].length;
        int[][] padded = new int[paddedHeight][paddedWidth];
        for (int y = 0; y < paddedHeight; y++) {
            for (int x = 0; x < paddedWidth; x++) {
                int sourceY = Math.min(y, height - 1);
                int sourceX = Math.min(x, width - 1);
                padded[y][x] = gray[sourceY][sourceX];
            }
        }
        return padded;
    }

    static ArrayList<double[]> imageToBlocks(int[][] image, int blockH, int blockW) {
        ArrayList<double[]> blocks = new ArrayList<>();
        for (int y = 0; y < image.length; y += blockH) {
            for (int x = 0; x < image[0].length; x += blockW) {
                double[] block = new double[blockH * blockW];
                int index = 0;
                for (int i = 0; i < blockH; i++) {
                    for (int j = 0; j < blockW; j++) {
                        block[index++] = image[y + i][x + j];
                    }
                }
                blocks.add(block);
            }
        }
        return blocks;
    }

    static ArrayList<double[]> buildCodebookLBG(ArrayList<double[]> blocks, int k, int maxIterations) {
        ArrayList<double[]> codebook = new ArrayList<>();
        codebook.add(averageVector(blocks));
        double epsilon = 1.0;

        while (codebook.size() < k) {
            ArrayList<double[]> splitBook = new ArrayList<>();
            for (double[] vector : codebook) {
                if (splitBook.size() < k) splitBook.add(shiftVector(vector, epsilon));
                if (splitBook.size() < k) splitBook.add(shiftVector(vector, -epsilon));
            }
            codebook = refineKMeans(blocks, splitBook, maxIterations);
        }
        return refineKMeans(blocks, codebook, maxIterations);
    }

    static ArrayList<double[]> refineKMeans(ArrayList<double[]> blocks, ArrayList<double[]> codebook, int maxIterations) {
        int k = codebook.size();
        int dimension = codebook.get(0).length;
        int[] labels = new int[blocks.size()];
        Arrays.fill(labels, -1);

        for (int iter = 0; iter < maxIterations; iter++) {
            boolean changed = false;
            ArrayList<ArrayList<double[]>> clusters = new ArrayList<>();
            for (int i = 0; i < k; i++) clusters.add(new ArrayList<>());

            for (int i = 0; i < blocks.size(); i++) {
                int nearest = nearestCodeword(blocks.get(i), codebook);
                if (labels[i] != nearest) changed = true;
                labels[i] = nearest;
                clusters.get(nearest).add(blocks.get(i));
            }

            ArrayList<double[]> newCodebook = new ArrayList<>();
            for (int i = 0; i < k; i++) {
                if (clusters.get(i).isEmpty()) {
                    newCodebook.add(Arrays.copyOf(codebook.get(i), dimension));
                } else {
                    newCodebook.add(averageVector(clusters.get(i)));
                }
            }

            codebook = newCodebook;
            if (!changed) break;
        }
        return codebook;
    }

    static double[] averageVector(List<double[]> vectors) {
        int dimension = vectors.get(0).length;
        double[] avg = new double[dimension];
        for (double[] v : vectors) {
            for (int i = 0; i < dimension; i++) avg[i] += v[i];
        }
        for (int i = 0; i < dimension; i++) avg[i] /= vectors.size();
        return avg;
    }

    static double[] shiftVector(double[] vector, double epsilon) {
        double[] shifted = new double[vector.length];
        for (int i = 0; i < vector.length; i++) shifted[i] = clampDouble(vector[i] + epsilon);
        return shifted;
    }

    static int[] assignLabels(ArrayList<double[]> blocks, ArrayList<double[]> codebook) {
        int[] labels = new int[blocks.size()];
        for (int i = 0; i < blocks.size(); i++) labels[i] = nearestCodeword(blocks.get(i), codebook);
        return labels;
    }

    static int nearestCodeword(double[] block, ArrayList<double[]> codebook) {
        int bestIndex = 0;
        double bestDistance = squaredDistance(block, codebook.get(0));
        for (int i = 1; i < codebook.size(); i++) {
            double d = squaredDistance(block, codebook.get(i));
            if (d < bestDistance) {
                bestDistance = d;
                bestIndex = i;
            }
        }
        return bestIndex;
    }

    static double squaredDistance(double[] a, double[] b) {
        double sum = 0.0;
        for (int i = 0; i < a.length; i++) {
            double diff = a[i] - b[i];
            sum += diff * diff;
        }
        return sum;
    }

    static int[][] reconstructImage(int[] labels, ArrayList<double[]> codebook, int height, int width, int blockH, int blockW) {
        int[][] reconstructed = new int[height][width];
        int labelIndex = 0;
        for (int y = 0; y < height; y += blockH) {
            for (int x = 0; x < width; x += blockW) {
                double[] vector = codebook.get(labels[labelIndex++]);
                int index = 0;
                for (int i = 0; i < blockH; i++) {
                    for (int j = 0; j < blockW; j++) {
                        reconstructed[y + i][x + j] = clamp((int)Math.round(vector[index++]));
                    }
                }
            }
        }
        return reconstructed;
    }

    static int[][] cropImage(int[][] image, int height, int width) {
        int[][] cropped = new int[height][width];
        for (int y = 0; y < height; y++) {
            System.arraycopy(image[y], 0, cropped[y], 0, width);
        }
        return cropped;
    }

    static double calculateMSE(int[][] original, int[][] reconstructed) {
        double sum = 0.0;
        int height = original.length;
        int width = original[0].length;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double diff = original[y][x] - reconstructed[y][x];
                sum += diff * diff;
            }
        }
        return sum / (height * width);
    }

    static void calculateCompressionRatios(Result r) {
        int vectorSize = r.blockH * r.blockW;
        int labelBits = Math.max(1, (int)Math.ceil(Math.log(r.k) / Math.log(2)));
        double originalBits = r.width * r.height * 8.0;
        double labelsBits = r.numBlocks * labelBits;
        double codebookBits = r.k * vectorSize * 8.0;
        r.compressionIgnoringCodebook = originalBits / labelsBits;
        r.compressionIncludingCodebook = originalBits / (labelsBits + codebookBits);
    }

    static BufferedImage grayToBufferedImage(int[][] gray) {
        int height = gray.length;
        int width = gray[0].length;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int g = clamp(gray[y][x]);
                int rgb = new Color(g, g, g).getRGB();
                image.setRGB(x, y, rgb);
            }
        }
        return image;
    }

    static void saveCodebook(ArrayList<double[]> codebook, int blockH, int blockW, String path) throws IOException {
        PrintWriter writer = new PrintWriter(new FileWriter(path));
        for (int c = 0; c < codebook.size(); c++) {
            writer.println("Codeword " + c + ":");
            double[] v = codebook.get(c);
            int index = 0;
            for (int i = 0; i < blockH; i++) {
                for (int j = 0; j < blockW; j++) {
                    writer.printf(Locale.US, "%8.2f ", v[index++]);
                }
                writer.println();
            }
            writer.println();
        }
        writer.close();
    }

    static void saveLabels(int[] labels, int blocksPerRow, String path) throws IOException {
        PrintWriter writer = new PrintWriter(new FileWriter(path));
        for (int i = 0; i < labels.length; i++) {
            writer.print(labels[i]);
            if ((i + 1) % blocksPerRow == 0) writer.println();
            else writer.print(" ");
        }
        writer.close();
    }

    static String getFormat(String path) {
        int dot = path.lastIndexOf('.');
        if (dot == -1) return "png";
        String ext = path.substring(dot + 1).toLowerCase();
        if (ext.equals("jpg") || ext.equals("jpeg")) return "jpg";
        return "png";
    }

    static int clamp(int v) {
        if (v < 0) return 0;
        if (v > 255) return 255;
        return v;
    }

    static double clampDouble(double v) {
        if (v < 0) return 0;
        if (v > 255) return 255;
        return v;
    }
}
