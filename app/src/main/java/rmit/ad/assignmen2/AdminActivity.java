package rmit.ad.assignmen2;

import static android.content.ContentValues.TAG;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import Adapter.SiteAdapter;
import Callback.FirebaseCallback;
import Model.Site;
import Model.User;
import Service.UserService;

public class AdminActivity extends AppCompatActivity {
    private Button signOutBtn, viewBtn;
    private ImageView imageView;
    private TextView nameText;
    private UserService userService;
    private FirebaseFirestore firestore = FirebaseFirestore.getInstance();
    private final CollectionReference reference = firestore.collection("sites");
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);
        signOutBtn = findViewById(R.id.signOutBtn);
        viewBtn = findViewById(R.id.viewBtn);
        imageView = findViewById(R.id.userImage);
        nameText = findViewById(R.id.nameDisplay);
        userService = new UserService();
        userService.getCurrentUserId(FirebaseAuth.getInstance().getCurrentUser().getUid(),
                new FirebaseCallback<User>() {
                    @Override
                    public void callbackListRes(List<User> listT) {

                    }

                    @Override
                    public void callbackRes(User user) {
                        if(user == null){
                            Log.d(TAG, "Can not get data");
                        }
                        else {
                            Glide.with(getApplicationContext()).load(user.getImageUrl()).into(imageView);
                            nameText.setText(user.getName());
                        }
                    }
                });
        signOutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
        viewBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, AdminViewActivity.class);
                startActivity(intent);
                finish();
            }
        });


    }
}