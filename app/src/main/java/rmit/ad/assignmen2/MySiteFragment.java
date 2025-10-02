package rmit.ad.assignmen2;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

import Adapter.VolunteerAdapter;
import Callback.FirebaseCallback;
import Model.Site;
import Model.User;
import Service.SiteService;
import Service.UserService;


public class MySiteFragment extends Fragment {
    TextView nameText, capacityText, descriptionText, addressText;
    ImageView siteImage;
    RecyclerView recyclerView;
    VolunteerAdapter volunteerAdapter;
    private FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
    private String userId = firebaseUser.getUid();
    private SiteService siteService;
    private UserService userService;
    private User currentUserObj;
    private Site ownSite;
    private String ownSiteId;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        siteService = new SiteService();
        userService = new UserService();
        userService.getCurrentUserId(userId, new FirebaseCallback<User>() {
            @Override
            public void callbackListRes(List<User> listT) {

            }

            @Override
            public void callbackRes(User user) {
                if(user == null){
                    Log.d(TAG, "can not get data");
                }
                else {
                    currentUserObj = user;
                    ownSiteId = currentUserObj.getOwnSite().getSiteId();
                    siteService.getOneSite(ownSiteId, new FirebaseCallback<Site>() {
                        @Override
                        public void callbackListRes(List<Site> listT) {

                        }

                        @Override
                        public void callbackRes(Site site) {
                            if(site == null){
                                Log.d(TAG, "can not get data");
                            }
                            else {
                                ownSite = site;
                                nameText.setText(ownSite.getName());
                                capacityText.setText(String.valueOf(ownSite.getMaxCapacity()));
                                descriptionText.setText(ownSite.getDescription());
                                addressText.setText(ownSite.getAddress());
                                Glide.with(getContext()).load(ownSite.getImageUrl()).into(siteImage);
                                volunteerAdapter = new VolunteerAdapter(ownSite.getVolunteer(), getContext());
                                recyclerView.setAdapter(volunteerAdapter);
                            }
                        }
                    });
                }
            }
        });

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view =  inflater.inflate(R.layout.fragment_my_site, container, false);
        nameText = view.findViewById(R.id.nameSiteDis);
        capacityText = view.findViewById(R.id.capacitySiteDis);
        descriptionText = view.findViewById(R.id.descriptionDis);
        addressText = view.findViewById(R.id.addressTextView);
        siteImage = view.findViewById(R.id.siteImage);
        recyclerView = view.findViewById(R.id.volunteerList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        return view;
    }
}