package rmit.ad.assignmen2;

import static android.content.ContentValues.TAG;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

import Callback.FirebaseCallback;
import Model.AboutUsDialog;
import Model.User;
import Service.UserService;

public class MainActivity extends AppCompatActivity {
    FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
    String userId = firebaseUser.getUid();
    private UserService userService;
    private Button signOutBtn, notificationBtn, createSiteBtn, siteDetailBtn, AboutUsBtn, mapBtn, joinSiteBtn, allJoinedBtn;
    private ImageView userImage;
    private TextView nameText, emailText;
    TextView errorMessage;
    private User currentUserObj;
    public void getCurrentUser(String userId){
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
                            currentUserObj = user;
                            Glide.with(getApplicationContext()).load(currentUserObj.getImageUrl()).into(userImage);
                            nameText.setText(currentUserObj.getName());
                            emailText.setText(currentUserObj.getGmail());
                            if(currentUserObj.getOwnSite() == null){
                                siteDetailBtn.setEnabled(false);
                                createSiteBtn.setEnabled(true);
                            }
                            else {
                                createSiteBtn.setEnabled(false);
                                siteDetailBtn.setEnabled(true);
                            }

                        }
                    }
                }
        );
    }
    public void initialSetUp(){
        signOutBtn = findViewById(R.id.signOutBtn);
        notificationBtn = findViewById(R.id.notificationBtn);
        createSiteBtn = findViewById(R.id.createSiteBtn);
        siteDetailBtn = findViewById(R.id.siteDetailBtn);
        AboutUsBtn = findViewById(R.id.AboutUsBtn);
        mapBtn = findViewById(R.id.MapBtn);
        joinSiteBtn = findViewById(R.id.joinSiteBtn);
        userImage = findViewById(R.id.userImage);
        nameText = findViewById(R.id.nameDisplay);
        emailText = findViewById(R.id.emailDisplay);
        allJoinedBtn = findViewById(R.id.myJoinSiteBtn);
        errorMessage = findViewById(R.id.ButtonInputError);
        userService = new UserService();
        setOnclick();
    }
    public void setOnclick(){
        signOutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
        createSiteBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AddSiteActivity.class);
                startActivity(intent);
                finish();
            }
        });
        siteDetailBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SiteDetailActivity.class);
                startActivity(intent);
                finish();
            }
        });
        joinSiteBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, JoinSiteActivity.class);
                startActivity(intent);
                finish();
            }
        });
        allJoinedBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AllJoinedSiteActivity.class);
                startActivity(intent);
                finish();
            }
        });
        mapBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MapSiteActivity.class);
                startActivity(intent);
                finish();
            }
        });
        notificationBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, NotificationActivity.class);
                startActivity(intent);
                finish();
            }
        });
        AboutUsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AboutUsDialog aboutUsDialog = new AboutUsDialog();
                aboutUsDialog.show(getSupportFragmentManager(), "about us dialog");
            }
        });
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        initialSetUp();
        getCurrentUser(userId);

    }
}