package ui;

import model.Recipe;
import model.RecipeList;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;

// Attribution: class referenced from https://youtu.be/FwpREs5ogQE?si=0-6byCA3zINQ_jqe
// Represents each recipe box in the application
public class RecipeGUI extends JPanel implements ActionListener {
    private static final int RECIPE_WIDTH = MainGUI.WIDTH - 70;
    private static final int RECIPE_HEIGHT = 80;
    private static final int VGAP = 15;
    private static Dimension buttonDimension = new Dimension(80, 30);

    private Recipe recipe;
    private RecipeList recipeList;

    private JTextField recipeText;
    private JButton viewRecipeButton;
    private JButton removeRecipeButton;
    private JPanel recipePanel;

    // EFFECTS: returns the current recipe ui selected
    public JTextField getRecipeText() {
        return recipeText;
    }

    //EFFECTS: returns the recipe
    public Recipe getRecipe() {
        return recipe;
    }

    // EFFECTS: Creates the individual recipe boxes inside of recipe list. 
    // Only displays name of recipe
    public RecipeGUI(JPanel recipePanel, RecipeList recipeList, Recipe recipe) {
        this.recipePanel = recipePanel;
        this.recipeList = recipeList;
        this.recipe = recipe;
        buildRecipe();
        buildViewRecipeButton();
        buildRemoveRecipeButton();
    }

    // EFFECTS: builds the recipe pane to visualize inside of recipe list
    private void buildRecipe() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        recipeText = new JTextField();
        recipeText.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        recipeText.setPreferredSize(new Dimension(RECIPE_WIDTH, RECIPE_HEIGHT));
        recipeText.addFocusListener(new FocusListener() {
            //indicate which recipe is currently being edited
            @Override
            public void focusGained(FocusEvent e) {
                recipeText.setBackground(Color.WHITE);
            }

            @Override
            public void focusLost(FocusEvent e) {
                recipeText.setBackground(null);
                String name = recipeText.getText().trim();
                recipe.setName(name);
            }
        });

        add(recipeText);
    }

    // EFFECTS: adds an edit recipe button to open the page with the corresponding recipe
    private void buildViewRecipeButton() {
        viewRecipeButton = new JButton("View Recipe");
        viewRecipeButton.setPreferredSize(buttonDimension);
        viewRecipeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewRecipeButton.addActionListener(this);
        add(viewRecipeButton);
        add(Box.createVerticalStrut(VGAP));
    }

    // EFFECTS: adds a remove recipe button to remove recipes from the list
    private void buildRemoveRecipeButton() {
        removeRecipeButton = new JButton("Remove Recipe");
        removeRecipeButton.setPreferredSize(buttonDimension);
        removeRecipeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        removeRecipeButton.addActionListener(this);
        add(removeRecipeButton);
    }

    // EFFECTS: Decides what each button does
    @Override 
    public void actionPerformed(ActionEvent e) {
        // EFFECTS: opens a new window with recipe details
        String recipeName = recipeText.getText().trim();
        if (e.getSource() == viewRecipeButton) {
            if (!recipeName.isEmpty()) {
                recipe.setName(recipeName);
            }
            new ViewRecipeGUI(recipe);
        }

        // MODIFIES: recipeList
        // EFFECTS: removes the recipe from the application
        if (e.getActionCommand().equalsIgnoreCase("remove recipe")) {
            recipePanel.remove(this);
            recipeList.removeRecipe(recipe);
            recipePanel.repaint();
            recipePanel.revalidate();
        }
    }
}
