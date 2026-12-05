import java.util.Scanner;
public class RecipeFinder {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Recipe[] recipes = {
            new Recipe("Maggi", new String[]{"noodles", "water", "tastemaker"}),
            new Recipe("Omelette", new String[]{"egg", "onion", "salt", "oil"}),
            new Recipe("Black Tea", new String[]{"water", "tea powder", "sugar"}),
            new Recipe("Lemon Rice", new String[]{"rice", "lemon", "salt", "oil", "turmeric"}),
            new Recipe("Milk Tea (Chai)", new String[]{"water", "milk", "tea powder", "sugar"}),
            new Recipe("Poha", new String[]{"flattened rice", "onion", "green chilli", "peanut", "turmeric", "oil", "salt"}),
            new Recipe("Scrambled Eggs", new String[]{"egg", "butter", "salt", "pepper"}),
            new Recipe("Boiled Egg", new String[]{"egg", "water", "salt"}),
            new Recipe("Fried Rice", new String[]{"rice", "onion", "carrot", "soy sauce", "oil", "salt"}),
            new Recipe("Curd Rice", new String[]{"rice", "curd", "salt", "mustard seeds", "curry leaves"}),
            new Recipe("Tomato Soup", new String[]{"tomato", "garlic", "butter", "salt", "pepper", "water"}),
            new Recipe("Bread Toast", new String[]{"bread", "butter"}),
            new Recipe("Peanut Masala", new String[]{"peanut", "onion", "tomato", "green chilli", "coriander", "chaat masala", "salt"}),
            new Recipe("Upma", new String[]{"rava", "onion", "green chilli", "mustard seeds", "curry leaves", "water", "oil", "salt"}),
            new Recipe("Cold Coffee", new String[]{"milk", "coffee powder", "sugar", "ice cubes"})
        };

        // Collect unique ingredients into a temporary staging array
        String[] tempMenu = new String[100];
        int menuCount = 0;

        for (int i = 0; i < recipes.length; i++) {
            String[] items = recipes[i].getIngredients();
            for (int j = 0; j < items.length; j++) {
                String item = items[j];
                boolean alreadyAdded = false;

                for (int k = 0; k < menuCount; k++) {
                    if (tempMenu[k].equals(item)) {
                        alreadyAdded = true;
                        break;
                    }
                }

                if (!alreadyAdded) {
                    tempMenu[menuCount] = item;
                    menuCount++;
                }
            }
        }

        String[] ingredientMenu = new String[menuCount];
        for (int i = 0; i < menuCount; i++) {
            ingredientMenu[i] = tempMenu[i];
        }

        System.out.println("=== Pantry-to-Plate Recipe Finder ===");
        System.out.println("--- Available Ingredients Menu ---");
        for (int i = 0; i < ingredientMenu.length; i++) {
            System.out.println((i + 1) + ". " + ingredientMenu[i]);
        }

        System.out.print("\nEnter ingredient serial numbers separated by spaces or commas (e.g., 1 2 3): ");
        String choiceLine = scanner.nextLine().trim();

        // Normalize commas to spaces without using split()
        String cleanedLine = choiceLine.replace(',', ' ');

        // Count non-empty tokens using an inToken state flag
        int selectedCount = 0;
        boolean inToken = false;
        for (int i = 0; i < cleanedLine.length(); i++) {
            if (cleanedLine.charAt(i) != ' ') {
                if (!inToken) {
                    selectedCount++;
                    inToken = true;
                }
            } else {
                inToken = false;
            }
        }

        String[] userPantry = new String[selectedCount];
        int pantryIndex = 0;
        int start = 0;

        for (int i = 0; i <= cleanedLine.length() && selectedCount > 0; i++) {
            if (i == cleanedLine.length() || cleanedLine.charAt(i) == ' ') {
                String token = cleanedLine.substring(start, i).trim();
                if (!token.isEmpty()) {
                    try {
                        int serialNo = Integer.parseInt(token);
                        if (serialNo >= 1 && serialNo <= ingredientMenu.length) {
                            userPantry[pantryIndex] = ingredientMenu[serialNo - 1];
                            pantryIndex++;
                        } else {
                            System.out.println("Ignoring out-of-range serial number: " + serialNo);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Ignoring invalid input: \"" + token + "\"");
                    }
                }
                start = i + 1;
            }
        }

        System.out.println("\n--- Recipes You Can Make ---");
        boolean foundAny = false;

        for (int i = 0; i < recipes.length; i++) {
            if (recipes[i].canMake(userPantry, pantryIndex)) {
                System.out.println("- " + recipes[i].getName());
                foundAny = true;
            }
        }

        if (!foundAny) {
            System.out.println("No matching recipes found with your selected ingredients.");
        }

        scanner.close();
    }
}

class Recipe {
    private String name;
    private String[] ingredients;

    // Constructor initializes each Recipe with its name and required ingredients
    Recipe(String name, String[] ingredients) {
        this.name = name;
        this.ingredients = ingredients;
    }

    String getName() {
        return name;
    }

    String[] getIngredients() {
        return ingredients;
    }

    boolean canMake(String[] userPantry, int pantryIndex) {
        for (int j = 0; j < ingredients.length; j++) {
            String needed = ingredients[j];
            boolean hasItem = false;

            for (int k = 0; k < pantryIndex; k++) {
                if (userPantry[k] != null && userPantry[k].equals(needed)) {
                    hasItem = true;
                    break;
                }
            }

            if (!hasItem) {
                return false;
            }
        }
        return true;
    }
}
