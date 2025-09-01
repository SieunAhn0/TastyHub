package ui;

import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import model.Ingredient;
import model.Recipe;
import model.Category;

// Represents the detailed information of the recipe in a new window
public class ViewRecipeGUI extends JFrame {
    private Recipe recipe;
    private EmptyBorder labelBorder = new EmptyBorder(10, 10, 10, 10);

    private JLabel recipeLabel;
    private JPanel categoriesPanel;
    private JPanel ingredientsPanel;

    //EFFECTS: creates a new window with recipe details
    public ViewRecipeGUI(Recipe r) {
        super(r.getName());
        this.recipe = r;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(MainGUI.WIDTH - 50, MainGUI.HEIGHT / 2);
        setResizable(false);
        setLocationRelativeTo(null);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        labelRecipe();
        displayCategories();
        displayIngredients();
        
        setVisible(true);
    }

    //EFFECTS: creates label for recipe name
    public void labelRecipe() {
        recipeLabel = new JLabel(recipe.getName());
        recipeLabel.setBorder(labelBorder);
        recipeLabel.setAlignmentX(CENTER_ALIGNMENT);
        add(recipeLabel);
    }

    //EFFECTS: Displays the categories of a recipe
    public void displayCategories() {
        categoriesPanel = new JPanel();
        categoriesPanel.setLayout(new BoxLayout(categoriesPanel, BoxLayout.X_AXIS));

        JLabel categoriesLabel = new JLabel("Categories:");
        categoriesLabel.setBorder(labelBorder);
        categoriesPanel.add(categoriesLabel);

        for (Category c : recipe.getCategories()) {
            JLabel category = new JLabel(c.toString() + ", ");
            categoriesPanel.add(category);
        }
        categoriesPanel.setAlignmentX(CENTER_ALIGNMENT);
        add(categoriesPanel);
    }

    //EFFECTS: Generates the GUI of the ingredients in a recipe
    public void displayIngredients() {
        ingredientsPanel = new JPanel();
        ingredientsPanel.setLayout(new BoxLayout(ingredientsPanel, BoxLayout.Y_AXIS));
        ingredientsPanel.setBorder(labelBorder);

        JLabel ingredientsLabel = new JLabel("Ingredients: ");
        ingredientsLabel.setBorder(labelBorder);
        ingredientsPanel.add(ingredientsLabel);

        for (Ingredient i : recipe.getIngredients()) {
            JLabel ingredientName = new JLabel(i.getIngredientName() + " - " + i.getMeasurement());
            ingredientName.setAlignmentX(CENTER_ALIGNMENT);
            ingredientsPanel.add(ingredientName);
        }
        add(ingredientsPanel);
    }
}
