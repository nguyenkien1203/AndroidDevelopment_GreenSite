package Utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;

import Model.User;

public class PreferenceManager {
    private SharedPreferences sharedPreferences;

    public PreferenceManager(Context context) {
        sharedPreferences =
                context.getSharedPreferences("MyApplication", Context.MODE_PRIVATE);
    }
    public void putCurrentUser(User currentUser) {
        SharedPreferences.Editor userEditor = sharedPreferences.edit();
        Gson gson = new Gson();
        String currentUserJson = gson.toJson(currentUser);
        userEditor.putString("CurrentUser", currentUserJson);
        userEditor.apply();
    }

    public User getCurrentUser() {
        String currentUserJson = sharedPreferences.getString("CurrentUser", null);
        Gson gson = new Gson();
        return gson.fromJson(currentUserJson, User.class);
    }
}
