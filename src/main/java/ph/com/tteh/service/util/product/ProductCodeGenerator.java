
package ph.com.tteh.service.util.product;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.stream.Collectors;

public final class ProductCodeGenerator {

    private ProductCodeGenerator() {
    }

    /**
     * Generates a three-letter category code.
     * Example: Blueberry Cheesecake = BLC
     */
    public static String generateCategoryCode(String categoryName) {

        if (categoryName == null || categoryName.isBlank()) {
            throw new IllegalArgumentException("Category name is required.");
        }

        String normalized = normalize(categoryName);

        String[] words = normalized.split("\\s+");

        if (words.length >= 2) {
            return words[0].substring(0, Math.min(2, words[0].length()))
                    + words[1].charAt(0);
        }

        return words[0].substring(0, Math.min(3, words[0].length()));
    }

    /**
     * Generates SKU using category code, item name, and database ID.
     * Format: CATEGORY-ITEM-000001
     */
    public static String generateSku(
            String categoryCode,
            String itemName,
            Long productId) {

        if (categoryCode == null || categoryCode.isBlank()) {
            throw new IllegalArgumentException("Category code is required.");
        }

        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException("Valid product ID is required.");
        }

        String itemCode = generateItemCode(itemName);

        return String.format("%s-%s-%06d",
                categoryCode.trim().toUpperCase(),
                itemCode,
                productId);
    }

    /**
     * Generates a three-letter item code from the first three words.
     * Example: Blueberry Cheesecake Slice = BCS
     */
    public static String generateItemCode(String itemName) {

        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("Item name is required.");
        }

        String normalized = normalize(itemName);

        return Arrays.stream(normalized.split("\\s+"))
                .filter(word -> !word.isBlank())
                .map(word -> word.substring(0, 1))
                .limit(3)
                .collect(Collectors.joining());
    }

    /**
     * Generates a 13-digit EAN-13-style barcode preview.
     *
     * Uses a deterministic hash of category code and item name.
     * This is a preview, not a guaranteed unique or GS1-assigned barcode.
     */
    public static String generateBarcodePreview(
            String categoryCode,
            String itemName) {

        if (categoryCode == null || categoryCode.isBlank()) {
            throw new IllegalArgumentException("Category code is required.");
        }

        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("Item name is required.");
        }

        String source = categoryCode.trim().toUpperCase()
                + "-"
                + normalize(itemName);

        long hash = Integer.toUnsignedLong(source.hashCode());

        String base = "20" + String.format("%010d",
                hash % 10_000_000_000L);

        return base + calculateEan13CheckDigit(base);
    }

    /**
     * Generates a final 13-digit EAN-13-style barcode.
     *
     * Format: 2-digit prefix + 10-digit database ID + 1 check digit.
     */
    public static String generateBarcode(Long id, String prefix) {

        if (id == null || id < 0 || id > 9_999_999_999L) {
            throw new IllegalArgumentException("Invalid barcode ID.");
        }

        if (prefix == null || !prefix.matches("\\d{2}")) {
            throw new IllegalArgumentException(
                    "Prefix must contain 2 digits.");
        }

        String base = prefix + String.format("%010d", id);

        return base + calculateEan13CheckDigit(base);
    }

    /**
     * Calculates the EAN-13 check digit from the first 12 digits.
     */
    private static int calculateEan13CheckDigit(String base) {

        if (base == null || !base.matches("\\d{12}")) {
            throw new IllegalArgumentException(
                    "Barcode base must contain exactly 12 digits.");
        }

        int sum = 0;

        for (int i = 0; i < 12; i++) {
            int digit = Character.getNumericValue(base.charAt(i));

            sum += digit * (i % 2 == 0 ? 1 : 3);
        }

        return (10 - (sum % 10)) % 10;
    }

    /**
     * Normalizes text by removing accents and special characters.
     */
    private static String normalize(String value) {

        return Normalizer.normalize(
                        value,
                        Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^a-zA-Z0-9 ]", "")
                .trim()
                .replaceAll("\\s+", " ")
                .toUpperCase();
    }
}
