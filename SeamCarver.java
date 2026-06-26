package SeamCarver;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class SeamCarver {
    private static final double BORDER_ENERGY = 1000.0;

    private int[][] pixels; // Stores RGB values as packed 32-bit integers
    private int width;
    private int height;

    public SeamCarver(String imagePath) throws IOException {
        File file = new File(imagePath);
        BufferedImage image = ImageIO.read(file);
        this.width = image.getWidth();
        this.height = image.getHeight();
        
        // Initialize the pixel grid
        this.pixels = new int[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                this.pixels[y][x] = image.getRGB(x, y);
            }
        }
    }

    /**
     * Calculates the energy of a pixel at (x, y) using the dual-gradient formula.
     */
    private double getPixelEnergy(int x, int y) {
        if (x == 0 || x == width - 1 || y == 0 || y == height - 1) {
            return BORDER_ENERGY;
        }

        // X-gradient component extraction
        int rgbLeft = pixels[y][x - 1];
        int rgbRight = pixels[y][x + 1];
        int deltaXSq = getComponentSquareDifference(rgbLeft, rgbRight);

        // Y-gradient component extraction
        int rgbUp = pixels[y - 1][x];
        int rgbDown = pixels[y + 1][x];
        int deltaYSq = getComponentSquareDifference(rgbUp, rgbDown);

        return deltaXSq + deltaYSq;
    }

    private int getComponentSquareDifference(int rgb1, int rgb2) {
        int r1 = (rgb1 >> 16) & 0xFF;
        int g1 = (rgb1 >> 8) & 0xFF;
        int b1 = rgb1 & 0xFF;

        int r2 = (rgb2 >> 16) & 0xFF;
        int g2 = (rgb2 >> 8) & 0xFF;
        int b2 = rgb2 & 0xFF;

        return (r1 - r2) * (r1 - r2) + (g1 - g2) * (g1 - g2) + (b1 - b2) * (b1 - b2);
    }

    /**
     * Dynamic Programming Phase:
     * Computes the global minimum cumulative energy grid and backtracks to find the path.
     */
    public int[] findVerticalSeam() {
        double[][] energyMap = new double[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                energyMap[y][x] = getPixelEnergy(x, y);
            }
        }

        // dp[y][x] stores the minimum path cost to reach pixel (x, y) from the top row
        double[][] dp = new double[height][width];
        // parent[y][x] tracks the x-coordinate of the chosen parent pixel in row y-1
        int[][] parent = new int[height][width];

        // Base case: initialization of top row cost matrix
        for (int x = 0; x < width; x++) {
            dp[0][x] = energyMap[0][x];
        }

        // Fill the state table row by row
        for (int y = 1; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double mid = dp[y - 1][x];
                double left = (x > 0) ? dp[y - 1][x - 1] : Double.POSITIVE_INFINITY;
                double right = (x < width - 1) ? dp[y - 1][x + 1] : Double.POSITIVE_INFINITY;

                double minParent = Math.min(mid, Math.min(left, right));
                dp[y][x] = energyMap[y][x] + minParent;

                // Track historical coordinate index path
                if (minParent == left) {
                    parent[y][x] = x - 1;
                } else if (minParent == mid) {
                    parent[y][x] = x;
                } else {
                    parent[y][x] = x + 1;
                }
            }
        }

        // Backtrack step: start from the minimum value in the bottom row
        int[] seam = new int[height];
        int minX = 0;
        double minCost = dp[height - 1][0];

        for (int x = 1; x < width; x++) {
            if (dp[height - 1][x] < minCost) {
                minCost = dp[height - 1][x];
                minX = x;
            }
        }
        seam[height - 1] = minX;

        for (int y = height - 1; y > 0; y--) {
            minX = parent[y][minX];
            seam[y - 1] = minX;
        }

        return seam;
    }

    /**
     * Shuffs elements inside rows to drop the target coordinates cleanly in O(W * H) time.
     */
    public void removeVerticalSeam(int[] seam) {
        for (int y = 0; y < height; y++) {
            int xToRemove = seam[y];
            // Shift remaining elements left by 1 index position
            System.arraycopy(pixels[y], xToRemove + 1, pixels[y], xToRemove, width - xToRemove - 1);
        }
        width--;
    }

    public void saveResult(String outputPath) throws IOException {
        BufferedImage outputImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                outputImage.setRGB(x, y, pixels[y][x]);
            }
        }
        File outputFile = new File(outputPath);
        ImageIO.write(outputImage, "png", outputFile); // PNG is lossless and often better for this
        System.out.println("Saved content-aware layout cleanly to: " + outputPath);
    }

    // --- Entry Execution Method ---
    public static void main(String[] args) {
        if (args.length < 3) {
            System.out.println("Usage: java SeamCarver <input_path> <output_path> <num_seams_to_remove>");
            System.exit(1);
        }

        String inputPath = args[0];
        String outputPath = args[1];
        int seamsToRemove = Integer.parseInt(args[2]);

        try {
            System.out.println("Loading image assets dynamically...");
            SeamCarver carver = new SeamCarver(inputPath);

            System.out.println("Executing dynamic programming matrix resolutions...");
            for (int i = 0; i < seamsToRemove; i++) {
                if (carver.width <= 10) {
                    System.out.println("Minimum layout size threshold reached.");
                    break;
                }
                int[] seam = carver.findVerticalSeam();
                carver.removeVerticalSeam(seam);

                if ((i + 1) % 20 == 0 || (i + 1) == seamsToRemove) {
                    System.out.println("Progress: Processed " + (i + 1) + "/" + seamsToRemove + " seams (Current width: " + carver.width + "px)");
                }
            }

            carver.saveResult(outputPath);

        } catch (IOException e) {
            System.err.println("Fatal Error interacting with file paths: " + e.getMessage());
        }
    }
}