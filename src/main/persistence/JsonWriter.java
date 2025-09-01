package persistence;

import model.RecipeList;
import org.json.JSONObject;

import java.io.*;

// Represents a writer that writes JSON represnetation of recipe list to file
//Attribution: class referenced from JsonSerializationDemo provided on edX 
public class JsonWriter {
    private static final int TAB = 4;
    private PrintWriter writer;
    private String destination;
    
    //EFFECTS: constructs writer to write to destination file
    public JsonWriter(String destination) {
        this.destination = destination;
    }

    //MODIFIES: this
    //EFFECTS: opens a file to write in; 
    // throws FileNotFoundException if destination file cannot be opened for writing
    public void open() throws FileNotFoundException {
        writer = new PrintWriter(new File(destination));
    }

    //MODIFIES: this
    //EFFECTS: close writer
    public void close() {
        writer.close();
    }

    //MODIFIES: this
    //EFFECTS: writes JSON representation of RecipeList to file
    public void write(RecipeList recipeList) {
        JSONObject json = recipeList.toJson();
        saveToFile(json.toString(TAB));
    }

    //MODIFIES: this
    //EFFECTS: writes string to file
    private void saveToFile(String json) {
        writer.print(json);
    }
}
