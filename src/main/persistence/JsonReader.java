package persistence;

import model.Category;
import model.Ingredient;
import model.Recipe;
import model.RecipeList;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;

import org.json.*;

// Represents a reader that reads the recipe list from JSON data stored
//Attribution: test class referenced from JsonSerializationDemo provided on edX
public class JsonReader {
    private String source;
    
    //EFFECTS: constructs reader to read from source file
    public JsonReader(String source) {
        this.source = source;
    }

    //EFFECTS: read the recipe list from file and returns it;
    // throws IOException if an error occurs reading data
    public RecipeList read() throws IOException {
        String jsonData = readFile(source);
        JSONObject jsonObject = new JSONObject(jsonData);
        return parseRecipeList(jsonObject);
    }

    //EFFECTS: reads source file as string and returns it
    private String readFile(String source) throws IOException {
        StringBuilder contentBuilder = new StringBuilder();

        try (Stream<String> stream = Files.lines(Paths.get(source), StandardCharsets.UTF_8)) {
            stream.forEach(s -> contentBuilder.append(s));
        }

        return contentBuilder.toString();
    }

    //EFFECTS: parses recipe list from JSON object and returns it
    private RecipeList parseRecipeList(JSONObject jsonObject) {
        RecipeList recipeList = new RecipeList();
        addRecipes(recipeList, jsonObject);
        return recipeList; 
    }

    //MODIFIES: rl
    //EFFECTS: analyzes recipe list from JSON object and adds them to current recipe list
    private void addRecipes(RecipeList rl, JSONObject jsonObject) {
        JSONArray jsonArray = jsonObject.getJSONArray("recipes");
        for (Object json : jsonArray) {
            JSONObject nextRecipe = (JSONObject) json;
            addRecipe(rl, nextRecipe);
        }
    }

    //MODIFIES: recipeList
    //EFFECTS: parses recipe from JSON object and adds it to recipe list
    private void addRecipe(RecipeList recipeList, JSONObject jsonObject) {
        String recipeName = jsonObject.getString("recipeName");
        JSONArray categories = jsonObject.getJSONArray("categories");
        JSONArray ingredients = jsonObject.getJSONArray("ingredients");

        Recipe r = new Recipe(recipeName);
        addCategories(r, categories);
        addIngredients(r, ingredients);

        recipeList.addRecipe(r);
    }

    //MODIFIES: r
    //EFFECTS: parses categories from JSONArray and adds to recipe
    private void addCategories(Recipe r, JSONArray jsonCategories) {
        for (int i = 0; i < jsonCategories.length(); i++) {
            r.addCategory(Category.valueOf(jsonCategories.getString(i)));
        }
    }

    //MODIFIES: r
    //EFFECTS: parses ingredients from JSONArray and adds to recipe
    private void addIngredients(Recipe r, JSONArray jsonArray) {
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject jsonIngredient = jsonArray.getJSONObject(i);
            String ingredientName = jsonIngredient.getString("ingredientName");
            int measurement = jsonIngredient.getInt("measurement");

            r.addIngredient(new Ingredient(ingredientName, measurement));
        }
    }
}
