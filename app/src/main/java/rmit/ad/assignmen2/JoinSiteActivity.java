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
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

import Adapter.SiteAdapter;
import Callback.FirebaseCallback;
import Model.JoinSiteDialog;
import Model.Site;
import Model.User;
import Service.SiteService;
import Service.UserService;

public class JoinSiteActivity extends AppCompatActivity implements SiteAdapter.OnSiteSelected, JoinSiteDialog.DialogListener {
    private RecyclerView recyclerView;
    private SiteAdapter siteAdapter;
    private List<Site> siteList;
    private SiteService siteService;
    private UserService userService;
    private Button button;
    private FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
    private String userId = firebaseUser.getUid();
    private User currentUserObj;
    private int positionList;
    public void InitialSetUp(){
        recyclerView = findViewById(R.id.siteList);
        siteService = new SiteService();
        userService = new UserService();
        button = findViewById(R.id.mainBtn);
        siteAdapter = new SiteAdapter(getApplicationContext(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_site);
        InitialSetUp();
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(JoinSiteActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
        siteService.getAllSite(userId, new FirebaseCallback<List<Site>>() {
            @Override
            public void callbackListRes(List<List<Site>> listT) {

            }

            @Override
            public void callbackRes(List<Site> sites) {
                if(sites == null){
                    Log.d(TAG, "Can not get data");
                }
                else {
                    siteList = sites;
                    siteAdapter.setData(siteList);
                    recyclerView.setAdapter(siteAdapter);

                }
            }
        });
    }

    @Override
    public void siteSelect(int position) {
        JoinSiteDialog joinSiteDialog = new JoinSiteDialog();
        joinSiteDialog.show(getSupportFragmentManager(), "confirmation dialog");
        positionList = position;
        onYesClicked();
    }
    @Override
    public void onYesClicked() {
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
                            siteService.updateVolunteers(siteList.get(positionList).getSiteId(), currentUserObj, new FirebaseCallback<User>() {
                                @Override
                                public void callbackListRes(List<User> listT) {
                                }

                                @Override
                                public void callbackRes(User user) {
                                    userService.updateVolunteerSite(userId, siteList.get(positionList), new FirebaseCallback<Site>() {
                                        @Override
                                        public void callbackListRes(List<Site> listT) {

                                        }

                                        @Override
                                        public void callbackRes(Site site) {
                                            Toast.makeText(JoinSiteActivity.this, "Join successfully", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                }
                            });

                        }
                    }
                }
        );
    }
}