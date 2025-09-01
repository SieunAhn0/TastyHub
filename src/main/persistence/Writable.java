package persistence;

import org.json.JSONObject;

//EFFECTS: returns this as JSON object
public interface Writable {
    //EFFECTS: returns this as JSON object
    //Attribution: referenced from JsonSerializationDemo provided on edX 
    JSONObject toJson();
}
