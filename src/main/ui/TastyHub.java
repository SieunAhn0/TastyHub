package ui;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

import model.Category;
import model.Ingredient;
import model.Recipe;
import model.RecipeList;

import persistence.JsonWriter;
import persistence.JsonReader;

// Attribution: class referenced from FlashcardReviewer lab and Workroom sample application 
// RecipeBook application
public class TastyHub {
    private RecipeList recipeList;
    private JsonWriter jsonWriter;
    private JsonReader jsonReader;
    private Scanner scanner;
    private Boolean programActivity;
    private int currentRecipeIndex = 0;

    private static final String JSON_STORE = "./data/recipeList.json";

    //EFFECTS: Runs an instance of the TastyHub console ui application
    public TastyHub() throws FileNotFoundException {
        init();

        lineDivider();
        System.out.println("Welcome to TastyHub!");

        while (programActivity) {
            handleMainMenu();
        }

    }

    // MODIFIES: this
    // EFFECTS: intializes the application with initial values
    public void init() {
        this.recipeList = new RecipeList();
        this.scanner = new Scanner(System.in);
        this.programActivity = true;
        jsonWriter = new JsonWriter(JSON_STORE);
        jsonReader = new JsonReader(JSON_STORE);
    }

    // EFFECTS: display and process the inputs of main menu
    public void handleMainMenu() {
        displayMenu();
        String input = this.scanner.nextLine();
        lineDivider();
        processMainMenuInput(input);
    }

    // EFFECTS: display and process the inputs of recipe menu

    // EFFECTS: displays the choices for main menu of RecipeBook
    public void displayMenu() {
        lineDivider();
        System.out.println("What would you like to do?");
        System.out.println("a: add a recipe");
        System.out.println("v: view all recipes");
        System.out.println("f: filter recipes");
        System.out.println("s: save recipe list to file");
        System.out.println("l: load recipe list from file");
        System.out.println("q: Quit Application");
        lineDivider();
    }

    // EFFECTS: processes user input from main menu
    public void processMainMenuInput(String input) {
        System.out.print("\n");
        switch (input) {
            case "a":
                addRecipe();
                break;
            case "v":
                viewRecipes(recipeList.getRecipes());
                break;
            case "f":
                filterMenu();
                break;
            case "s":
                saveRecipeList();
                break;
            case "l":
                loadRecipeList();
                break;
            case "q":
                quitApplication();
                break;

            default:
                System.out.println("Invalid option, please try again");
        }
    }

    // MODIFIES: this
    // EFFECTS: adds recipe to list of recipes
    public void addRecipe() {
        System.out.println("What is the name of the recipe?");
        String prompt = this.scanner.nextLine();

        Recipe recipe = new Recipe(prompt);
        recipeList.addRecipe(recipe);
        System.out.println("Your recipe has succesfully been added");
    }

    // EFFECTS: display all recipe names saved in RecipeBook
    public void viewRecipes(List<Recipe> recipes) {
        if (recipes.isEmpty()) {
            System.out.println("No recipes listed. Please add Recipes!");
            return;
        }

        String input = "";
        while (!input.equals("q")) {
            Recipe currentRecipe = recipes.get(this.currentRecipeIndex);
            displayRecipe(currentRecipe);
            input = this.scanner.nextLine();
            processRecipeMenuInput(input, recipes);
        }
        this.currentRecipeIndex = 0;
    }

    // EFFECTS: Displays the given recipe name and ingredients
    public void displayRecipe(Recipe r) {
        displayRecipeMenu();
        System.out.println("Recipe #" + (this.currentRecipeIndex + 1) + " " + r.getName());
        System.out.println("Categories:");
        for (Category c : r.getCategories()) {
            System.out.println(c + " ");
        }
        System.out.println("Ingredients:");
        for (Ingredient i : r.getIngredients()) {
            System.out.println(i.getIngredientName() + " - " + i.getMeasurement() + "g");
        }
    }

    // EFFECTS: displays list of options for viewing the recipe
    public void displayRecipeMenu() {
        lineDivider();
        System.out.println("What would you like to do with the recipe?");
        System.out.println("i: add ingredients");
        System.out.println("c: add categories");
        System.out.println("s: adjust serving size");
        System.out.println("n: view next recipe");
        System.out.println("p: view previous recipe");
        System.out.println("q: return to main menu");
        lineDivider();
    }

    // MODIFIES: this
    // EFFECTS: processes the user input from recipe menu
    public void processRecipeMenuInput(String input, List<Recipe> recipes) {
        Recipe currentRecipe = recipes.get(currentRecipeIndex);
        switch (input) {
            case "i":
                addIngredient(currentRecipe);
                break;
            case "c":
                addRecipeCategory(currentRecipe);
                break;
            case "s":
                adjustServings(currentRecipe);
                break;
            case "n":
                getNextRecipe(recipes);
                break;
            case "p":
                getPreviousRecipe();
                break;
            case "q":
                System.out.println("Returning to Main Menu...");
                break;

            default:
                System.out.println("Invalid option, please try again");
        }
    }

    // MODIFIES: this
    // EFFECTS: adds ingredients to the recipe
    public void addIngredient(Recipe r) {
        try {
            System.out.println("What ingredient would you like to add?");
            String ingredientName = this.scanner.nextLine();
            System.out.println("What is the measurement? (g)");
            String measurement = this.scanner.nextLine();
            Ingredient ingredient = new Ingredient(ingredientName, Integer.valueOf(measurement));
            r.addIngredient(ingredient);
            System.out.println("Ingredient successfuly added!");
        } catch (Exception e) {
            System.out.println("Not a valid measurement. Please try again");
        }
    }

    // MODIFIES: this
    // EFFECTS: adds a category to the recipe
    public void addRecipeCategory(Recipe r) {
        System.out.println("What category would you like to add?");
        System.out.println("The choices are: Meal, Dessert, Spicy, Savory, Sweet");
        String input = this.scanner.nextLine().toUpperCase();

        try {
            Category c = Category.valueOf(input);
            r.addCategory(c);
            System.out.println("Category added to recipe!");
        } catch (Exception e) {
            System.out.println("Invalid category, please try again");
        }
    }

    // MODIFIES: this
    // EFFECTS: adjusts serving size of recipe
    public void adjustServings(Recipe r) {
        System.out.println("For how many servings would you like to view?");
        String servings = this.scanner.nextLine();

        try {
            r.calculateServingSize(Integer.valueOf(servings));
            System.out.println("Adjusting serving size complete");
        } catch (Exception e) {
            System.out.println("Invalid serving size, please try again.");
        }
    }

    // MODIFIES: this
    // EFFECTS: if there are more recipes to view, adds 1 to the current recipe
    // index
    public void getNextRecipe(List<Recipe> recipes) {
        if (this.currentRecipeIndex >= recipes.size() - 1) {
            lineDivider();
            System.out.println("This is the last recipe!");
        } else {
            this.currentRecipeIndex++;
        }
    }

    // MODIFIES: thisd
    // EFFECTS: if there is a precious recipe to view, decrease the current recipe
    // index
    public void getPreviousRecipe() {
        if (currentRecipeIndex <= 0) {
            lineDivider();
            System.out.println("This is the first recipe!");
        } else {
            this.currentRecipeIndex--;
        }
    }

    //EFFECTS: asks the user to choose which filter to categorize by
    public void filterMenu() {
        System.out.println("From which category will you filter by?");
        System.out.println("ALL, Meal, Dessert, Spicy, Savory, Sweet");
        lineDivider();
        String c = this.scanner.nextLine();
        filterRecipes(c);
    }

    // EFFECTS: filters recipes according to filter category
    public void filterRecipes(String c) {
        switch (c.toLowerCase()) {
            case "all":
                printFilteredRecipes(Category.ALL);
                break;
            case "meal":
                printFilteredRecipes(Category.MEAL);
                break;
            case "dessert":
                printFilteredRecipes(Category.DESSERT);
                break;
            case "spicy":
                printFilteredRecipes(Category.SPICY);
                break;
            case "sweet":
                printFilteredRecipes(Category.SWEET);
                break;
            case "savory":
                printFilteredRecipes(Category.SAVORY);
                break;

            default:
                System.out.println("Invalid category. Please try again.");
                lineDivider();
        }
    }

    // EFFECTS: prints the filtered recipe
    public void printFilteredRecipes(Category c) {
        lineDivider();
        if (recipeList.filterRecipes(c).isEmpty()) {
            System.out.println("* There are no menus under this category! *");
        }
        for (Recipe r : recipeList.filterRecipes(c)) {
            System.out.println(r.getName());
        }
    }

    //EFFECTS: saves the recipeList to file
    private void saveRecipeList() {
        try {
            jsonWriter.open();
            jsonWriter.write(recipeList);
            jsonWriter.close();
            System.out.println("Saved current recipe list to " + JSON_STORE);
        } catch (FileNotFoundException e) {
            System.out.println("Unable to write to file: " + JSON_STORE);
        }
    }

    //MODIFIES: this 
    //EFFECTS: loads recipeList from file
    private void loadRecipeList() {
        try {
            recipeList = jsonReader.read();
            System.out.println("Loaded RecipeList from " + JSON_STORE);
        } catch (IOException e) {
            System.out.println("Unable to read from file: " + JSON_STORE);
        }
    }

    // MODIFIES: this
    // EFFECTS: prints ending messages and mark program activity to no activity
    public void quitApplication() {
        System.out.println("Quitting Application...");
        System.out.println(".");
        System.out.println(".");
        System.out.println(".");
        System.out.println("Thanks for using TastyHub!");
        this.programActivity = false;
        lineDivider();
    }

    // EFFECTS: separate the outputs with a line of dashes
    private void lineDivider() {
        System.out.println("----------------------------------------------");
    }
}
