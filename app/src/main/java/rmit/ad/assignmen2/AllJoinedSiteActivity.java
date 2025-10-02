package rmit.ad.assignmen2;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

import Adapter.SiteAdapter;
import Callback.FirebaseCallback;
import Model.Site;
import Service.SiteService;
import Service.UserService;

public class AllJoinedSiteActivity extends AppCompatActivity implements SiteAdapter.OnSiteSelected{
    private RecyclerView recyclerView;
    private SiteAdapter siteAdapter;
    private List<Site> siteList;
    private SiteService siteService;
    private UserService userService;
    private Button button;
    private FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
    private String userId = firebaseUser.getUid();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_joined_site);
        InitialSetUp();
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AllJoinedSiteActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
        userService.getJoinSite(userId, new FirebaseCallback<List<Site>>() {
            @Override
            public void callbackListRes(List<List<Site>> listT) {
            }

            @Override
            public void callbackRes(List<Site> sites) {
                if(sites != null){
                    siteList = sites;
                    siteAdapter.setData(siteList);
                    recyclerView.setAdapter(siteAdapter);
                }
            }
        });
    }
    public void InitialSetUp(){
        recyclerView = findViewById(R.id.siteList);
        siteService = new SiteService();
        userService = new UserService();
        button = findViewById(R.id.mainBtn);
        siteAdapter = new SiteAdapter(getApplicationContext(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
    }

    @Override
    public void siteSelect(int position) {
        Toast.makeText(this, siteList.get(position).getName(), Toast.LENGTH_SHORT).show();
    }
}