package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;

import model.Category;
import model.Event;
import model.EventLog;
import model.Recipe;
import model.RecipeList;
import persistence.JsonReader;
import persistence.JsonWriter;

// Attribution: class referenced from https://youtu.be/FwpREs5ogQE?si=0-6byCA3zINQ_jqe
// Represents the first screen of the application, where all the recipes are listed
public class MainGUI extends JFrame implements ActionListener, WindowListener, LogPrinter {
    protected static final int WIDTH = 650;
    protected static final int HEIGHT = 800;
    private static final int BANNER_HEIGHT = 50;
    private static final Dimension BUTTON_DIMENSION = new Dimension(WIDTH * 2 / 5, BANNER_HEIGHT * 2 / 3);

    private Dimension recipeListPanelSize = new Dimension(WIDTH - 30, HEIGHT * 5 / 7 - 50);
    private int scrollPaneXPos = findCenter(WIDTH, recipeListPanelSize.width);
    private int scrollPaneYPos = BANNER_HEIGHT + 60;

    private JPanel recipeListPanel;
    private JPanel recipePanel;
    private JPanel filterPanel;
    private JComboBox<Category> categoryBox;

    private RecipeList recipeList = new RecipeList();

    private static final String JSON_STORE = "./data/recipeList.json";
    private JsonWriter jsonWriter = new JsonWriter(JSON_STORE);
    private JsonReader jsonReader = new JsonReader(JSON_STORE);

    // EFFECTS: set up the basic GUI for the main window
    public MainGUI() {
        super("TastyHub");
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setSize(WIDTH, HEIGHT);
        setResizable(false);
        setLocationRelativeTo(null);
        setLayout(null);

        addGuiCompnents();
        addWindowListener(this);
        setVisible(true);
    }

    // EFFECTS: Creates the main GUI for TastyHub (list of recipes)
    private void addGuiCompnents() {
        JLabel bannerLabel = new JLabel("TastyHub");
        bannerLabel.setBounds(findCenter(WIDTH, bannerLabel.getPreferredSize().width) - 35, 10, WIDTH, BANNER_HEIGHT);

        ImageIcon appIcon = new ImageIcon("src/main/ui/AppIcon.png");
        appIcon = new ImageIcon(appIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH));
        bannerLabel.setIcon(appIcon);

        add(bannerLabel);
        addFilter();
        bottomButtonPanel();
        recipeListGui();
    }

    //Attribution: Method referenced from C3 Lecture Lab (Traffic Lights)
    //EFFECTS: create a comboBox of categories to filter the recipe list
    public void addFilter() {
        filterPanel = new JPanel();
        filterPanel.setLayout(new BoxLayout(filterPanel, BoxLayout.Y_AXIS));
        filterPanel.setBounds(0, BANNER_HEIGHT + 30, WIDTH, 30);

        categoryBox = new JComboBox<>(Category.values());
        categoryBox.addActionListener(this);

        filterPanel.add(categoryBox);
        add(filterPanel);
    }

    // EFFECTS: create the GUI for the add recipe button
    private void bottomButtonPanel() {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BorderLayout());

        buildButton("Add Recipe", buttonPanel);

        JPanel saveLoadPanel = new JPanel();
        saveLoadPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));

        buildButton("Save", saveLoadPanel);
        buildButton("Load", saveLoadPanel);

        buttonPanel.setBounds(scrollPaneXPos, HEIGHT - 100, WIDTH - 30, BUTTON_DIMENSION.height * 2);
        buttonPanel.add(saveLoadPanel, BorderLayout.SOUTH);
        add(buttonPanel);
    }

    //EFFECTS: builds the button specified
    private void buildButton(String buttonName, JPanel panel) {
        JButton button = new JButton(buttonName);
        button.setActionCommand(buttonName);
        button.setPreferredSize(BUTTON_DIMENSION);
        button.addActionListener(this);

        panel.add(button);
    }

    // EFFECTS: creates a panel for recipe list that can be scrolled
    private void recipeListGui() {
        recipeListPanel = new JPanel();
        recipePanel = new JPanel();
        recipePanel.setLayout(new BoxLayout(recipePanel, BoxLayout.Y_AXIS));
        recipeListPanel.add(recipePanel);

        JScrollPane scrollPane = new JScrollPane(recipeListPanel);
        scrollPane.setBounds(scrollPaneXPos, scrollPaneYPos, recipeListPanelSize.width, recipeListPanelSize.height);
        scrollPane.setMaximumSize(recipeListPanelSize);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        add(scrollPane);
    }

    // EFFECTS: returns the center of a given axis
    private int findCenter(int axis, int itemLength) {
        return (axis - itemLength) / 2;
    }

    // EFFECTS: performs the action according to button clicked
    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        if (command.equalsIgnoreCase("Add Recipe")) {
            RecipeGUI recipeGui = new RecipeGUI(recipePanel, recipeList, new Recipe(""));
            recipePanel.add(recipeGui);
            
            recipeGui.getRecipeText().requestFocus();
            recipeList.addRecipe(recipeGui.getRecipe());
            repaint();
            revalidate();
        }

        if (command.equalsIgnoreCase("save")) {
            saveRecipeList();
        }
        if (command.equalsIgnoreCase("load")) {
            loadRecipeList();
        }
        if (e.getSource() == categoryBox) {
            updateRecipeList(recipeList.filterRecipes((Category) categoryBox.getSelectedItem()));
        }
    }

    //MODIFIES: recipeList
    //EFFECTS: saves the recipeList to file
    private void saveRecipeList() {
        try {
            jsonWriter.open();
            jsonWriter.write(recipeList);
            jsonWriter.close();
        } catch (FileNotFoundException e) {
            System.out.println("File not Found");
        }
    }

    //MODIFIES: recipeList
    //EFFECTS: loads recipeList from file, return a new list if there is nothing saved
    private RecipeList loadRecipeList() {
        try {
            recipeList = jsonReader.read();
            updateRecipeList(recipeList.getRecipes());
            return recipeList;
        } catch (IOException e) {
            return new RecipeList();
        }
    }

    //MODIFIES: recipeList
    //EFFECTS: updates the current recipe list with the loaded recipe list
    private void updateRecipeList(List<Recipe> recipes) {
        recipePanel.removeAll();
        for (Recipe recipe : recipes) {
            RecipeGUI recipeGUI = new RecipeGUI(recipePanel, recipeList, recipe);
            recipeGUI.getRecipeText().setText(recipe.getName());
            recipePanel.add(recipeGUI);
        }
        recipePanel.revalidate();
        recipePanel.repaint();
    }

    //EFFECTS: calls to print event logs and closes the window once finished
    @Override
    public void windowClosing(WindowEvent e) {
        printLog(EventLog.getInstance());
        dispose();
    }

    //EFFECTS: prints the event logs to console
    @Override
    public void printLog(EventLog el) {
        for (Event event : el) {
            System.out.println(event.toString() + "\n");
        }
    }

    // Empty implementations for unused WindowListener methods
    @Override
    public void windowOpened(WindowEvent e) {

    }

    @Override
    public void windowClosed(WindowEvent e) {

    }

    @Override
    public void windowIconified(WindowEvent e) {

    }

    @Override
    public void windowDeiconified(WindowEvent e) {

    }

    @Override
    public void windowActivated(WindowEvent e) {

    }

    @Override
    public void windowDeactivated(WindowEvent e) {

    }
}
