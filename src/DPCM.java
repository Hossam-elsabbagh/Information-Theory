import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

public class DPCM {
    static class Result {
        String predictor;
        int levels;
        int width;
        int height;
        double mse;
        double compressionRatio;
        long originalBits;
        long encodedBits;
        String reconstructedPath;
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 4) {
            System.out.println("Usage:");
            System.out.println("  java DPCM <inputImage> <predictor: order1|order2|adaptive|all> <levels: number|all> <outputFolder>");
            System.out.println("Example:");
            System.out.println("  java DPCM input.png all all output");
            return;
        }

        String inputPath = args[0];
        String predictorArg = args[1].toLowerCase();
        String levelsArg = args[2].toLowerCase();
        String outputFolder = args[3];

        File outDir = new File(outputFolder);
        if (!outDir.exists()) outDir.mkdirs();

        BufferedImage input = ImageIO.read(new File(inputPath));
        if (input == null) throw new IllegalArgumentException("Cannot read image: " + inputPath);

        int[][] original = toGrayArray(input);
        saveGrayImage(original, outputFolder + File.separator + "original_gray.png");

        List<String> predictors = new ArrayList<>();
        if (predictorArg.equals("all")) {
            predictors.add("order1");
            predictors.add("order2");
            predictors.add("adaptive");
        } else {
            predictors.add(predictorArg);
        }

        List<Integer> levelsList = new ArrayList<>();
        if (levelsArg.equals("all")) {
            levelsList.add(8);
            levelsList.add(16);
            levelsList.add(32);
        } else {
            levelsList.add(Integer.parseInt(levelsArg));
        }

        List<Result> results = new ArrayList<>();
        for (String predictor : predictors) {
            validatePredictor(predictor);
            for (int levels : levelsList) {
                if (levels < 2) throw new IllegalArgumentException("Quantization levels must be at least 2.");
                Result r = process(original, predictor, levels, outputFolder);
                results.add(r);
                printResult(r);
            }
        }
        writeCsv(results, outputFolder + File.separator + "results.csv");
    }

    static int[][] toGrayArray(BufferedImage image) {
        int w = image.getWidth();
        int h = image.getHeight();
        int[][] gray = new int[h][w];
        for (int i = 0; i < h; i++) {
            for (int j = 0; j < w; j++) {
                Color c = new Color(image.getRGB(j, i));
                int g = (int)Math.round(0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue());
                gray[i][j] = clamp(g);
            }
        }
        return gray;
    }

    static Result process(int[][] original, String predictorType, int levels, String outputFolder) throws Exception {
        int h = original.length;
        int w = original[0].length;
        int[][] reconstructed = new int[h][w];
        int[][] quantizedResidualIndex = new int[h][w];

        for (int i = 0; i < h; i++) {
            for (int j = 0; j < w; j++) {
                int predicted = predict(reconstructed, i, j, predictorType);
                int error = original[i][j] - predicted;
                int qIndex = quantize(error, levels);
                int dequantizedError = dequantize(qIndex, levels);
                int rec = clamp(predicted + dequantizedError);
                quantizedResidualIndex[i][j] = qIndex;
                reconstructed[i][j] = rec;
            }
        }

        String safeName = predictorType + "_L" + levels;
        String imagePath = outputFolder + File.separator + "reconstructed_" + safeName + ".png";
        saveGrayImage(reconstructed, imagePath);
        writeEncodedText(quantizedResidualIndex, predictorType, levels, outputFolder + File.separator + "encoded_" + safeName + ".txt");

        Result result = new Result();
        result.predictor = predictorType;
        result.levels = levels;
        result.width = w;
        result.height = h;
        result.mse = calculateMSE(original, reconstructed);
        result.originalBits = (long)w * h * 8;
        int bitsPerIndex = (int)Math.ceil(Math.log(levels) / Math.log(2));
        long headerBits = 32 + 32 + 8 + 16;
        result.encodedBits = headerBits + (long)w * h * bitsPerIndex;
        result.compressionRatio = (double)result.originalBits / result.encodedBits;
        result.reconstructedPath = imagePath;
        return result;
    }

    static int predict(int[][] rec, int i, int j, String type) {
        int left = (j > 0) ? rec[i][j - 1] : 0;
        int up = (i > 0) ? rec[i - 1][j] : 0;
        int upLeft = (i > 0 && j > 0) ? rec[i - 1][j - 1] : 0;

        if (type.equals("order1")) {
            return left;
        }
        if (type.equals("order2")) {
            return clamp(left + up - upLeft);
        }
        if (type.equals("adaptive")) {
            if (upLeft >= Math.max(left, up)) return Math.min(left, up);
            if (upLeft <= Math.min(left, up)) return Math.max(left, up);
            return clamp(left + up - upLeft);
        }
        throw new IllegalArgumentException("Unknown predictor type: " + type);
    }

    static int quantize(int error, int levels) {
        double min = -255.0;
        double max = 255.0;
        double step = (max - min + 1.0) / levels;
        int index = (int)Math.floor((error - min) / step);
        if (index < 0) index = 0;
        if (index >= levels) index = levels - 1;
        return index;
    }

    static int dequantize(int index, int levels) {
        double min = -255.0;
        double max = 255.0;
        double step = (max - min + 1.0) / levels;
        return (int)Math.round(min + (index + 0.5) * step);
    }

    static double calculateMSE(int[][] original, int[][] reconstructed) {
        int h = original.length;
        int w = original[0].length;
        double sum = 0.0;
        for (int i = 0; i < h; i++) {
            for (int j = 0; j < w; j++) {
                double diff = original[i][j] - reconstructed[i][j];
                sum += diff * diff;
            }
        }
        return sum / (w * h);
    }

    static void saveGrayImage(int[][] data, String path) throws Exception {
        int h = data.length;
        int w = data[0].length;
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_GRAY);
        for (int i = 0; i < h; i++) {
            for (int j = 0; j < w; j++) {
                int g = clamp(data[i][j]);
                int rgb = new Color(g, g, g).getRGB();
                image.setRGB(j, i, rgb);
            }
        }
        ImageIO.write(image, "png", new File(path));
    }

    static void writeEncodedText(int[][] indices, String predictor, int levels, String path) throws Exception {
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            writer.println("Predictor=" + predictor);
            writer.println("Levels=" + levels);
            writer.println("Height=" + indices.length);
            writer.println("Width=" + indices[0].length);
            writer.println("QuantizedResidualIndices:");
            for (int i = 0; i < indices.length; i++) {
                for (int j = 0; j < indices[0].length; j++) {
                    writer.print(indices[i][j]);
                    if (j < indices[0].length - 1) writer.print(" ");
                }
                writer.println();
            }
        }
    }

    static void writeCsv(List<Result> results, String path) throws Exception {
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            writer.println("Predictor,Levels,OriginalBits,EncodedBits,CompressionRatio,MSE,ReconstructedImage");
            for (Result r : results) {
                writer.printf("%s,%d,%d,%d,%.4f,%.4f,%s%n",
                        r.predictor, r.levels, r.originalBits, r.encodedBits,
                        r.compressionRatio, r.mse, new File(r.reconstructedPath).getName());
            }
        }
    }

    static void printResult(Result r) {
        System.out.println("----------------------------------------");
        System.out.println("Predictor: " + r.predictor);
        System.out.println("Quantization levels: " + r.levels);
        System.out.println("Original size (bits): " + r.originalBits);
        System.out.println("Encoded size (bits): " + r.encodedBits);
        System.out.printf("Compression ratio: %.4f%n", r.compressionRatio);
        System.out.printf("MSE: %.4f%n", r.mse);
        System.out.println("Reconstructed image: " + r.reconstructedPath);
    }

    static void validatePredictor(String predictor) {
        if (!predictor.equals("order1") && !predictor.equals("order2") && !predictor.equals("adaptive")) {
            throw new IllegalArgumentException("Predictor must be order1, order2, adaptive, or all.");
        }
    }

    static int clamp(int value) {
        if (value < 0) return 0;
        if (value > 255) return 255;
        return value;
    }
}
