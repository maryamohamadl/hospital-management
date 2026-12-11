import java.util.Arrays;

public class DrugTree {
    private static DrugNode root;
    private static String[] categories = new String[100];
    private static boolean[] activeCategories = new boolean[100];
    private static int categoryCount = 0;

    public static void addDrug(Drug drug) {
        if (searchDrugById(drug.id) != null) {
            System.out.println("Error: Drug with ID " + drug.id + " already exists.");
            return;
        }
        if (!isCategoryActive(drug.category)) {
            System.out.println("Error: Category " + drug.category + " does not exist or has been deleted.");
            return;
        }
        root = addRecursive(root, drug);
        addToCategory(drug.category);

    }

    public static void addCategory(String category) {
        if (!isValidCategoryName(category)) {
            System.out.println("Error: Invalid category name. Must contain only English letters and whitespace.");
            return;
        }
        for (int i = 0; i < categoryCount; i++) {
            if (categories[i].equals(category)) {
                System.out.println("Category already exists.");
                return;
            }
        }
        if (categoryCount < categories.length) {
            categories[categoryCount] = category;
            activeCategories[categoryCount] = true;
            categoryCount++;
            System.out.println("Category " + category + " added.");
        } else {
            System.out.println("Unable to add category. Category limit reached.");
        }
    }

    private static boolean isCategoryActive(String category) {
        for (int i = 0; i < categoryCount; i++) {
            if (categories[i].equals(category) && activeCategories[i]) {
                return true;
            }
        }
        return false;
    }

    private static boolean isValidCategoryName(String category) {
        return category.matches("[a-zA-Z\s]+");
    }

    private static void addToCategory(String category) {
        for (int i = 0; i < categoryCount; i++) {
            if (categories[i].equals(category)) {
                return;
            }
        }
        if (categoryCount < categories.length) {
            categories[categoryCount++] = category;
        } else {
            System.out.println("Unable to add category. Category limit reached.");
        }
    }

    public static void deleteCategory(String category) {
        for (int i = 0; i < categoryCount; i++) {
            if (categories[i].equals(category)) {
                activeCategories[i] = false;
                System.out.println("Category " + category + " deleted.");
                return;
            }
        }
        System.out.println("Category not found.");
    }

    public static void displayCategory() {
        System.out.println("Displaying all categories and their drugs:");
        boolean hasActiveCategories = false;

        for (int i = 0; i < categoryCount; i++) {
            if (activeCategories[i]) {
                hasActiveCategories = true;
                System.out.println("\nCategory: " + categories[i]);
                displayCategoryRecursive(root, categories[i]);
            }
        }

        if (!hasActiveCategories) {
            System.out.println("No active categories available.");
        }
    }

    private static void displayCategoryRecursive(DrugNode node, String category) {
        if (node == null) {
            return;
        }
        if (node.drug.category.equals(category)) {
            System.out.println("  " + node.drug);
        }
        displayCategoryRecursive(node.left, category);
        displayCategoryRecursive(node.right, category);
    }

    private static DrugNode addRecursive(DrugNode current, Drug drug) {
        if (current == null) {
            return new DrugNode(drug);
        }

        if (drug.id < current.drug.id) {
            current.left = addRecursive(current.left, drug);
        } else if (drug.id > current.drug.id) {
            current.right = addRecursive(current.right, drug);
        } else {
            System.out.println("Drug with ID " + drug.id + " already exists or has been added to another category.");
        }

        return current;
    }

    public static boolean deleteDrug(int id) {
        root = deleteRecursive(root, id);
        return root != null;
    }

    private static DrugNode deleteRecursive(DrugNode current, int id) {
        if (current == null) {
            return null;
        }

        if (id < current.drug.id) {
            current.left = deleteRecursive(current.left, id);
        } else if (id > current.drug.id) {
            current.right = deleteRecursive(current.right, id);
        } else {
            if (current.left == null && current.right == null) {
                return null;
            }
            if (current.left == null) {
                return current.right;
            }
            if (current.right == null) {
                return current.left;
            }

            Drug smallestDrug = findSmallestDrug(current.right);
            current.drug = smallestDrug;
            current.right = deleteRecursive(current.right, smallestDrug.id);
        }
        return current;
    }

    private static Drug findSmallestDrug(DrugNode root) {
        return root.left == null ? root.drug : findSmallestDrug(root.left);
    }

    public static Drug searchDrugById(int id) {
        return searchRecursive(root, id);
    }

    private static Drug searchRecursive(DrugNode current, int id) {
        if (current == null) {
            return null;
        }

        if (id == current.drug.id) {
            return current.drug;
        }

        return id < current.drug.id
                ? searchRecursive(current.left, id)
                : searchRecursive(current.right, id);
    }

    public static Drug[] searchDrugsByPriceRange(double minPrice, double maxPrice) {
        Drug[] drugsInRange = new Drug[100];
        int[] count = {0};
        searchByPriceRangeRecursive(root, minPrice, maxPrice, drugsInRange, count);
        return Arrays.copyOf(drugsInRange, count[0]);
    }

    private static void searchByPriceRangeRecursive(DrugNode node, double minPrice, double maxPrice, Drug[] result, int[] count) {
        if (node != null) {
            if (node.drug.price >= minPrice && node.drug.price <= maxPrice) {
                result[count[0]++] = node.drug;
            }
            searchByPriceRangeRecursive(node.left, minPrice, maxPrice, result, count);
            searchByPriceRangeRecursive(node.right, minPrice, maxPrice, result, count);
        }
    }

    public static void displayAllDrugs() {
        System.out.println("All drugs in the pharmacy (In-order Traversal):");
        inOrderTraversal(root);
    }

    private static void inOrderTraversal(DrugNode node) {
        if (node != null) {
            inOrderTraversal(node.left);
            System.out.println(node.drug);
            inOrderTraversal(node.right);
        }
    }

    public static int calculateTotalStock() {
        return calculateStockRecursive(root);
    }

    private static int calculateStockRecursive(DrugNode node) {
        if (node == null) {
            return 0;
        }
        return node.drug.stock + calculateStockRecursive(node.left) + calculateStockRecursive(node.right);
    }

    public static Drug findCheapestDrug() {
        if (root == null) {
            return null;
        }
        DrugNode current = root;
        while (current.left != null) {
            current = current.left;
        }
        return current.drug;
    }

    public static Drug findMostExpensiveDrug() {
        if (root == null) {
            return null;
        }
        DrugNode current = root;
        while (current.right != null) {
            current = current.right;
        }
        return current.drug;
    }

    public static int calculateDepth() {
        return calculateDepthRecursive(root);
    }

    private static int calculateDepthRecursive(DrugNode node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(calculateDepthRecursive(node.left), calculateDepthRecursive(node.right));
    }
}