package rmit.ad.assignmen2;

import static android.content.ContentValues.TAG;

import static androidx.core.content.ContentProviderCompat.requireContext;
import static java.util.Arrays.asList;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.ViewStub;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.common.api.Status;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.GoogleMapOptions;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.Continuation;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.AutocompleteSessionToken;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import Model.Site;
import Model.User;
import Utils.DateFormatter;
import Utils.InputValidation;

//API key: AIzaSyCIgXtACndoaxmKV6eDN46ZRxyyXWGmUHo
public class AddSiteActivity extends AppCompatActivity implements OnMapReadyCallback {
    EditText nameInput, capacityInput, descriptionInput;
    TextView nameInputError, capacityInputError, descriptionInputError, imageError, addressDisplay, addressError;
    Button addButton;
    ImageView imageView;
    private Uri imageUri;
    private LatLng coordinates;
    private SupportMapFragment mapFragment;
    private View mapPanel;
    private ViewStub stubMap;
    private Marker marker;
    private GoogleMap map;
    AutocompleteSupportFragment autocompleteSupportFragment;
    ProgressBar progressBar;
    StorageReference storageReference;
    private FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
    private String userId = currentUser.getUid();
    private User currentUserObject;
    final private FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void initialSetup() {
        nameInput = findViewById(R.id.nameInput);
        capacityInput = findViewById(R.id.capacityInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        nameInputError = findViewById(R.id.nameInputError);
        capacityInputError = findViewById(R.id.capacityInputError);
        descriptionInputError = findViewById(R.id.descriptionInputError);
        imageView = findViewById(R.id.uploadImage);
        imageError = findViewById(R.id.imageErrorMessage);
        addButton = findViewById(R.id.addSiteBtn);
        addressDisplay = findViewById(R.id.addressTextView);
        addressError = findViewById(R.id.addressError);
        progressBar = findViewById(R.id.progressBar);
        stubMap = findViewById(R.id.stub_map);
        autocompleteSupportFragment = (AutocompleteSupportFragment) getSupportFragmentManager().findFragmentById(R.id.place_auto_complete_fragment);
        checkInitial();
        checkInput();
        setUpAutoCompleteAddress();
    }

    public void checkInitial() {
        if (imageUri == null) {
            imageError.setVisibility(View.VISIBLE);
            addButton.setEnabled(false);
        } else {
            addButton.setEnabled(true);
        }
        if (TextUtils.isEmpty(addressDisplay.getText().toString())) {
            addressError.setVisibility(View.VISIBLE);
        } else {
            addressError.setVisibility(View.GONE);
        }
    }
    public void getUser(){
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        CollectionReference userReference = firestore.collection("users");
        userReference
                .document(userId)
                .get()
                .addOnCompleteListener(
                        getTask -> {
                            if(getTask.isSuccessful()){
                                DocumentSnapshot documentSnapshot = getTask.getResult();
                                currentUserObject = documentSnapshot.toObject(User.class);

                            }
                            else {
                                Log.d(TAG, "get failed with ", getTask.getException());
                            }
                        }
                );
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
                    addButton.setEnabled(true);
                } else {
                    addButton.setEnabled(false);
                }
            }
        };
        nameInput.addTextChangedListener(textWatcher);
        capacityInput.addTextChangedListener(textWatcher);
        descriptionInput.addTextChangedListener(textWatcher);
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_site);
        initialSetup();
        ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            Intent data = result.getData();
                            imageUri = data.getData();
                            imageView.setImageURI(imageUri);
                            if (imageUri != null) {
                                imageError.setVisibility(View.GONE);
                            }
                        } else {
                            Toast.makeText(AddSiteActivity.this, "No Image Selected", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent photoPicker = new Intent();
                photoPicker.setAction(Intent.ACTION_GET_CONTENT);
                photoPicker.setType("image/*");
                activityResultLauncher.launch(photoPicker);
            }
        });
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = nameInput.getText().toString();
                int capacity = Integer.parseInt(capacityInput.getText().toString());
                String description = descriptionInput.getText().toString();
                Double longitude = coordinates.longitude;
                Double latitude = coordinates.latitude;
                String address = addressDisplay.getText().toString();
                getUser();
                Date now = new Date();
                String filename = DateFormatter.toDateString(now);
                storageReference = FirebaseStorage.getInstance().getReference("images/" + filename);
                progressBar.setVisibility(View.VISIBLE);
                storageReference.putFile(imageUri)
                        .continueWithTask(new Continuation<UploadTask.TaskSnapshot, Task<Uri>>() {
                            @Override
                            public Task<Uri> then(@NonNull Task<UploadTask.TaskSnapshot> task) throws Exception {
                                if (!task.isSuccessful()) {
                                    throw task.getException();
                                }
                                return storageReference.getDownloadUrl();

                            }
                        })
                        .addOnCompleteListener(
                                uploadTask -> {
                                    if(uploadTask.isSuccessful()){
                                        Uri downloadUri = uploadTask.getResult();
                                        Log.d("imageURL", downloadUri.toString());
                                        Toast.makeText(AddSiteActivity.this, "Upload successfully", Toast.LENGTH_SHORT).show();
                                        DocumentReference ref = db.collection("sites").document();
                                        String siteId = ref.getId();
                                        Site newSite = new Site(siteId, currentUserObject, capacity, name, downloadUri.toString(), description,address, latitude, longitude, new ArrayList<>());
                                        db.collection("sites").document(siteId).set(newSite).addOnCompleteListener(addUserTask -> {
                                            if (addUserTask.isSuccessful()) {
                                                Toast.makeText(AddSiteActivity.this, "Upload Site successfully", Toast.LENGTH_SHORT).show();
                                                DocumentReference siteUser = db.collection("users").document(currentUser.getUid());
                                                siteUser.update("ownSite", newSite)
                                                                .addOnCompleteListener(updateSiteTask -> {
                                                                    if(updateSiteTask.isSuccessful()){
                                                                        DocumentReference siteUpdate = db.collection("sites").document(siteId);
                                                                        siteUpdate
                                                                                .update("owner.ownSite", newSite)
                                                                                        .addOnCompleteListener(
                                                                                                updateSiteOwnerTask -> {
                                                                                                    if (updateSiteOwnerTask.isSuccessful()){
                                                                                                        Toast.makeText(AddSiteActivity.this, "Update owner site in site successfully", Toast.LENGTH_SHORT).show();
                                                                                                    }
                                                                                                    else {
                                                                                                        Toast.makeText(AddSiteActivity.this, "failed", Toast.LENGTH_SHORT).show();
                                                                                                    }
                                                                                                }
                                                                                        );
                                                                        Intent intent = new Intent(AddSiteActivity.this, MainActivity.class);
                                                                        startActivity(intent);
                                                                        finish();
                                                                        Toast.makeText(AddSiteActivity.this, "Update user site successfully", Toast.LENGTH_SHORT).show();
                                                                    }
                                                                    else {
                                                                        Toast.makeText(AddSiteActivity.this, "Update user site failed", Toast.LENGTH_SHORT).show();
                                                                    }
                                                                });

                                                progressBar.setVisibility(View.GONE);

                                            }else{
                                                Toast.makeText(AddSiteActivity.this, "upload failed", Toast.LENGTH_SHORT).show();

                                            }
                                        });
                                    }
                                }
                        )
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Toast.makeText(AddSiteActivity.this, "Upload Failed", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });
    }

    public void setUpAutoCompleteAddress() {
        Places.initialize(this, "AIzaSyCNXu1M34Cx0OAERD2mmNK0qFm0BuvZzkQ");
        Places.createClient(this);
        AutocompleteSupportFragment autocompleteSupportFragment =
                (AutocompleteSupportFragment)
                        getSupportFragmentManager().findFragmentById(R.id.place_auto_complete_fragment);
        autocompleteSupportFragment.setActivityMode(AutocompleteActivityMode.FULLSCREEN);
        autocompleteSupportFragment.setPlaceFields(
                asList(Place.Field.LAT_LNG, Place.Field.ADDRESS, Place.Field.NAME));
        AutocompleteSessionToken.newInstance();

        autocompleteSupportFragment.setOnPlaceSelectedListener(
                new PlaceSelectionListener() {
                    @Override
                    public void onError(@NonNull Status status) {
                    }

                    @Override
                    public void onPlaceSelected(@NonNull Place place) {
                        addressDisplay.setText(place.getAddress());
                        coordinates = place.getLatLng();
                        addressError.setVisibility(View.GONE);
                        showMap(place);

                    }
                });
    }

    private void showMap(Place place) {
        mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentByTag("MAP");

        if (mapFragment == null) {
            mapPanel = stubMap.inflate();
            GoogleMapOptions mapOptions = new GoogleMapOptions();
            mapOptions.mapToolbarEnabled(false);
            mapFragment = SupportMapFragment.newInstance(mapOptions);
            getSupportFragmentManager()
                    .beginTransaction()
                    .add(R.id.confirmation_map, mapFragment, "MAP")
                    .commit();
            mapFragment.getMapAsync(this);
        } else {
            updateMap(coordinates);
        }
    }

    private void updateMap(LatLng latLng) {
        marker.setPosition(latLng);
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 18f));
        if (mapPanel.getVisibility() == View.GONE) {
            mapPanel.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        try {
            boolean success =
                    map.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.style_json));

            if (!success) {
                Log.e(TAG, "Style parsing failed.");
            }
        } catch (Resources.NotFoundException e) {
            Log.e(TAG, "Can't find style. Error: ", e);
        }
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(coordinates, 15f));
        marker = map.addMarker(new MarkerOptions().position(coordinates));
    }

}
