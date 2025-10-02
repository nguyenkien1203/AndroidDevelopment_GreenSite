package rmit.ad.assignmen2;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

import Adapter.VolunteerAdapter;
import Callback.FirebaseCallback;
import Model.Notification;
import Model.Site;
import Model.User;
import Service.SiteService;
import Service.UserService;
import Utils.InputValidation;


public class UpdateSiteFragment extends Fragment {

    EditText nameInput, capacityInput, descriptionInput;
    TextView nameInputError, capacityInputError,addressDisplay, descriptionInputError;
    Button addBtn;
    ProgressBar progressBar;
    ImageView imageView;
    private FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
    private String userId = currentUser.getUid();
    private Site ownSite;
    private String ownSiteId;
    private SiteService siteService;
    private UserService userService;
    private User currentUserObj;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
    public void checkInput() {
        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!InputValidation.isValidStringCharacters(nameInput.getText().toString().trim(), 5, 10)) {
                    nameInputError.setVisibility(View.VISIBLE);
                } else {
                    nameInputError.setVisibility(View.GONE);
                }
                if (TextUtils.isEmpty(capacityInput.getText().toString().trim())) {
                    capacityInputError.setVisibility(View.VISIBLE);
                } else {
                    if (Integer.parseInt(capacityInput.getText().toString().trim()) == 0 || Integer.parseInt(capacityInput.getText().toString().trim()) > 15) {
                        capacityInputError.setVisibility(View.VISIBLE);
                    } else {
                        capacityInputError.setVisibility(View.GONE);
                    }
                }

                if (!InputValidation.isValidStringCharacters(descriptionInput.getText().toString().trim(), 10, 20)) {
                    descriptionInputError.setVisibility(View.VISIBLE);
                } else {
                    descriptionInputError.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                String name = nameInput.getText().toString().trim();
                String maxCapacity = capacityInput.getText().toString().trim();
                String description = descriptionInput.getText().toString().trim();
                if (InputValidation.isValidStringCharacters(name, 5, 10)
                        && InputValidation.isValidStringCharacters(description, 10, 20)
                        && maxCapacity != null
                        && Integer.parseInt(maxCapacity) != 0
                        && Integer.parseInt(maxCapacity) <= 15) {
                    addBtn.setEnabled(true);
                } else {
                    addBtn.setEnabled(false);
                }
            }
        };
        nameInput.addTextChangedListener(textWatcher);
        capacityInput.addTextChangedListener(textWatcher);
        descriptionInput.addTextChangedListener(textWatcher);
    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_update_site, container, false);
        nameInput = view.findViewById(R.id.nameInput);
        capacityInput = view.findViewById(R.id.capacityInput);
        descriptionInput = view.findViewById(R.id.descriptionInput);
        nameInputError = view.findViewById(R.id.nameInputError);
        capacityInputError = view.findViewById(R.id.capacityInputError);
        addressDisplay = view.findViewById(R.id.addressTextView);
        descriptionInputError = view.findViewById(R.id.capacityInputError);
        imageView = view.findViewById(R.id.siteImage);
        progressBar = view.findViewById(R.id.progressBar);
        addBtn = view.findViewById(R.id.addSiteBtn);
        checkInput();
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
                                nameInput.setText(ownSite.getName());
                                capacityInput.setText(String.valueOf(ownSite.getMaxCapacity()));
                                descriptionInput.setText(ownSite.getDescription());
                                addressDisplay.setText(ownSite.getAddress());
                                Glide.with(getContext()).load(ownSite.getImageUrl()).into(imageView);
                                addBtn.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        progressBar.setVisibility(View.VISIBLE);
                                        String name = nameInput.getText().toString().trim();
                                        String maxCapacity = capacityInput.getText().toString().trim();
                                        String description = descriptionInput.getText().toString().trim();
                                        ownSite.setName(name);
                                        ownSite.setMaxCapacity(Integer.parseInt(maxCapacity));
                                        ownSite.setDescription(description);
                                        siteService.updateSite(
                                                ownSiteId, ownSite, new FirebaseCallback<Site>() {
                                                    @Override
                                                    public void callbackListRes(List<Site> listT) {

                                                    }

                                                    @Override
                                                    public void callbackRes(Site site) {

                                                        userService.updateSite(
                                                                userId, ownSite, new FirebaseCallback<Site>() {
                                                                    @Override
                                                                    public void callbackListRes(List<Site> listT) {

                                                                    }

                                                                    @Override
                                                                    public void callbackRes(Site site) {

                                                                        Notification notification = new Notification(currentUserObj.getName(), currentUserObj.getName() + "has just updated the site you have joined");
                                                                        for(User user1 : site.getVolunteer()){
                                                                            userService.updateNotification(
                                                                                    user1.getUserId(), notification, new FirebaseCallback<Notification>() {
                                                                                        @Override
                                                                                        public void callbackListRes(List<Notification> listT) {

                                                                                        }

                                                                                        @Override
                                                                                        public void callbackRes(Notification notification) {
                                                                                            progressBar.setVisibility(View.GONE);
                                                                                        }
                                                                                    }
                                                                            );
                                                                        }
                                                                    }
                                                                }
                                                        );
                                                    }
                                                }
                                        );
                                    }
                                });
                            }
                        }
                    });
                }
            }
        });
        return view;
    }
}