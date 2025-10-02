package rmit.ad.assignmen2;

import static android.content.ContentValues.TAG;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

import Adapter.NotificationAdapter;
import Adapter.SiteAdapter;
import Callback.FirebaseCallback;
import Model.Notification;
import Model.Site;
import Model.User;
import Service.SiteService;
import Service.UserService;

public class NotificationActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private NotificationAdapter notificationAdapter;
    private List<Notification> notificationList;
    private SiteService siteService;
    private UserService userService;
    private Button button;
    private FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
    private String userId = firebaseUser.getUid();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);
        InitialSetUp();
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(NotificationActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
        userService.getCurrentUserId(
                userId, new FirebaseCallback<User>() {
                    @Override
                    public void callbackListRes(List<User> listT) {

                    }

                    @Override
                    public void callbackRes(User user) {
                        if(user == null){
                            Log.d(TAG, "Can not get data");
                        }
                        else {
                            notificationAdapter = new NotificationAdapter(getApplicationContext(), user.getNotifications());
                            recyclerView.setAdapter(notificationAdapter);
                        }
                    }
                }
        );
    }
    public void InitialSetUp(){
        recyclerView = findViewById(R.id.notificationList);
        siteService = new SiteService();
        userService = new UserService();
        button = findViewById(R.id.mainBtn);
        recyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
    }
}