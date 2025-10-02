package rmit.ad.assignmen2;

import static android.app.PendingIntent.getActivity;
import static android.content.ContentValues.TAG;
import android.Manifest;


import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.content.Intent;
import android.content.res.Resources;
import android.icu.text.Transliterator;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.GoogleMapOptions;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.libraries.places.api.model.Place;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.maps.DirectionsApiRequest;
import com.google.maps.GeoApiContext;
import com.google.maps.PendingResult;
import com.google.maps.android.clustering.ClusterManager;
import com.google.maps.internal.PolylineEncoding;
import com.google.maps.model.DirectionsResult;
import com.google.maps.model.DirectionsRoute;

import org.w3c.dom.Text;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import Adapter.SiteAdapter;
import Callback.FirebaseCallback;
import Model.CustomMarker;
import Model.PolylineData;
import Model.Site;
import Model.User;
import Service.SiteService;
import Service.UserService;
import Utils.MyClusterManagerRenderer;
import kotlin.Result;

public class MapSiteActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap map;
    private FusedLocationProviderClient fusedLocationClient;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;
    private LatLngBounds latLngBounds;
    private SiteService siteService;
    private UserService userService;
    private Button mainBtn;
    private boolean isAllowedAccessLocation;
    private SupportMapFragment mapFragment;

    private GeoApiContext mGeoApiContext;
    private List<PolylineData> polylineDataList = new ArrayList<>();

    private Marker selectedMarker = null;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private static final int LOCATION_INTERVAL = 3000;

    private static final int LOCATION_FASTEST_INTERVAL = 1000;
    private static final int LOCATION_MAX_WAIT_TIME = 100;
    private ClusterManager<CustomMarker> customManager;
    private TextView siteAddress;
    private TextView siteName, siteNameDis, durationText;
    private MyClusterManagerRenderer customerMarkerRenderer;
    private ArrayList<CustomMarker> customMarkers = new ArrayList<>();
    private List<Site> sites = new ArrayList<>();
    private FirebaseFirestore firestore = FirebaseFirestore.getInstance();
    private FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
    private String userId = currentUser.getUid();
    private User currentUserObject;
    private Handler handler;
    public void initialSetup(){
        siteName = findViewById(R.id.siteName);
        siteAddress = findViewById(R.id.siteAddress);
        siteService = new SiteService();
        userService = new UserService();
        siteNameDis = findViewById(R.id.siteNameDis);
        durationText = findViewById(R.id.duration);
        mainBtn = findViewById(R.id.mainBtn);
    }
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
                            currentUserObject = user;
                            getLastLocation();
                            getAllSite(userId);

                        }
                    }
                }
        );
    }

    public void getAllSite(String userId){
        siteService.getAllSite(
                userId, new FirebaseCallback<List<Site>>() {
                    @Override
                    public void callbackListRes(List<List<Site>> listT) {
                    }

                    @Override
                    public void callbackRes(List<Site> siteList) {
                        if(siteList == null){
                            Log.d(TAG, "Can not get data");
                        }
                        else {
                            sites = siteList;
                           addMapMarkers();

                        }
                    }
                }
        );
    }
    private void checkAndRequestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(
                getApplicationContext(), android.Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(
                getApplicationContext(), android.Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
//            startLocationUpdates();
//            getLastLocation();
        } else {
            requestLocationPermission();
        }
    }
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        if (isGranted) {
                            isAllowedAccessLocation = true;
//                            startLocationUpdates();
                        } else {
                            Toast.makeText(
                                    getApplicationContext(),
                                    "Please turn on GPS so you can use map features",
                                    Toast.LENGTH_SHORT);
                            isAllowedAccessLocation = false;
                        }
                    });
    private void getLastLocation() {
        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(
               this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient
                .getLastLocation()
                .addOnCompleteListener(
                        task -> {
                            if (task.isSuccessful()) {
                                Location location = task.getResult();
                                GeoPoint geoPoint = new GeoPoint(location.getLatitude(), location.getLongitude());
                                Log.d("My location", "Latitude: " + geoPoint.getLatitude());
                                Log.d("My location", "Longitude: " + geoPoint.getLongitude());
                                try {
                                    Geocoder geocoder = new Geocoder(this, Locale.getDefault());

                                    List<Address> addresses =
                                            geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
                                    if (addresses != null && addresses.size() > 0) {
                                        Address address = addresses.get(0);
                                        // Use the address details as needed
                                        String addressLine = address.getAddressLine(0);
                                        currentUserObject.setAddress(addressLine);
                                    }
                                } catch (IOException e) {
                                    throw new RuntimeException(e);
                                }
                                currentUserObject.setLongitude(106.7009801);
                                currentUserObject.setLatitude(10.7431997);
                                setCameraView(map);
                            } else {
                                Log.d("Can not get location", task.getException().toString());
                            }

                        });
    }

    private void requestLocationPermission() {
        requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
    }
    private void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null);
    }
    private void stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback);
    }

    public void addMapMarkers(){
        if(map != null){
            if(customManager == null){
                customManager = new ClusterManager<>(getApplicationContext(), map);
            }
            if(customerMarkerRenderer == null){
                customerMarkerRenderer = new MyClusterManagerRenderer(
                        getApplicationContext(),
                        map,
                        customManager
                );
                customManager.setRenderer(customerMarkerRenderer);
            }
        }
        for(Site site : sites){
            CustomMarker customMarker = new CustomMarker(new LatLng(site.getLatitude(), site.getLongitude()), site.getOwner().getName(), site.getName(), R.drawable.ic_house, site);
            customManager.addItem(customMarker);
            customMarkers.add(customMarker);

        }
        LatLng coordinates = new LatLng(currentUserObject.getLatitude(), currentUserObject.getLongitude());
        CustomMarker customMarker = new CustomMarker(coordinates, currentUserObject.getName(), currentUserObject.getUserId(), R.drawable.ic_person, null);
        customManager.addItem(customMarker);
        customMarkers.add(customMarker);
        customManager.setOnClusterItemClickListener(new ClusterManager.OnClusterItemClickListener<CustomMarker>() {
            @Override
            public boolean onClusterItemClick(CustomMarker item) {
                if(item.getSite() == null){
                    siteNameDis.setVisibility(View.VISIBLE);
                    siteName.setText(item.getTitle());
                    siteAddress.setVisibility(View.VISIBLE);
                    siteAddress.setText(currentUserObject.getAddress());
                }
                else {
                    calculateDirections(item);
                    siteNameDis.setVisibility(View.VISIBLE);
                    siteName.setText(item.getTitle());
                    siteAddress.setVisibility(View.VISIBLE);
                    siteAddress.setText(item.getSite().getAddress());

                }
                return true;
            }
        });
        customManager.cluster();
    }
    private void setCameraView(GoogleMap googleMap) {
        double bottomBoundary = currentUserObject.getLatitude() - .1;
        double leftBoundary = currentUserObject.getLongitude() - .1;
        double topBoundary = currentUserObject.getLatitude() + .1;
        double rightBoundary = currentUserObject.getLongitude() + .1;
        latLngBounds =
                new LatLngBounds(
                        new LatLng(bottomBoundary, leftBoundary), new LatLng(topBoundary, rightBoundary));
        map.moveCamera(CameraUpdateFactory.newLatLngBounds(latLngBounds, 0));
    }
    private void showMap() {
        mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
            mapFragment.getMapAsync(this);
    }
    private void calculateDirections(CustomMarker marker) {
        com.google.maps.model.LatLng destination =
                new com.google.maps.model.LatLng(
                        marker.getPosition().latitude, marker.getPosition().longitude);
        DirectionsApiRequest directions = new DirectionsApiRequest(mGeoApiContext);

        directions.alternatives(true);
        directions.origin(
                new com.google.maps.model.LatLng(currentUserObject.getLatitude(), currentUserObject.getLongitude()));
        Log.d(TAG, "calculateDirections: destination: " + destination.toString());
        directions
                .destination(destination)
                .setCallback(
                        new PendingResult.Callback<DirectionsResult>() {
                            @Override
                            public void onResult(DirectionsResult result) {

                                Log.d(TAG, "onResult: successfully retrieved directions.");
                                addPolylinesToMap(result);
                            }

                            @Override
                            public void onFailure(Throwable e) {
                                Log.e(TAG, "calculateDirections: Failed to get directions: " + e.getMessage());
                            }
                        });
    }
    private void addPolylinesToMap(final DirectionsResult result) {
        new Handler(Looper.getMainLooper())
                .post(
                        new Runnable() {
                            @Override
                            public void run() {
                                Log.d(TAG, "run: result routes: " + result.routes.length);
                                if (polylineDataList.size() > 0) {
                                    for (PolylineData polylineData : polylineDataList) {
                                        polylineData.getPolyline().remove();
                                    }
                                    polylineDataList.clear();
                                    polylineDataList = new ArrayList<>();
                                }

                                double duration = 999999999;
                                for (DirectionsRoute route : result.routes) {
                                    Log.d(TAG, "run: leg: " + route.legs[0].toString());
                                    List<com.google.maps.model.LatLng> decodedPath =
                                            PolylineEncoding.decode(route.overviewPolyline.getEncodedPath());

                                    List<LatLng> newDecodedPath = new ArrayList<>();

                                    // This loops through all the LatLng coordinates of ONE polyline.
                                    for (com.google.maps.model.LatLng latLng : decodedPath) {


                                        newDecodedPath.add(new LatLng(latLng.lat, latLng.lng));
                                    }
                                    Polyline polyline = map.addPolyline(new PolylineOptions().addAll(newDecodedPath));
                                    polyline.setColor(ContextCompat.getColor(getApplicationContext(), R.color.green));
                                    polyline.setClickable(true);
                                    polylineDataList.add(new PolylineData(polyline, route.legs[0]));
                                    double tempDuration = route.legs[0].duration.inSeconds;
                                    if (tempDuration < duration) {
                                        duration = tempDuration;
                                        onPolylineClick(polyline);
                                        zoomRoute(polyline.getPoints());
                                    }
                                }
                            }
                        });
    }
    public void zoomRoute(List<LatLng> lstLatLngRoute) {

        if (map == null || lstLatLngRoute == null || lstLatLngRoute.isEmpty()) return;

        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
        for (LatLng latLngPoint : lstLatLngRoute) boundsBuilder.include(latLngPoint);

        int routePadding = 50;
        LatLngBounds latLngBounds = boundsBuilder.build();

        map.animateCamera(CameraUpdateFactory.newLatLngBounds(latLngBounds, routePadding), 600, null);
    }

    public void onPolylineClick(@NonNull Polyline polyline) {
        int index = 0;
        for (PolylineData polylineData : polylineDataList) {
            index++;
            Log.d(TAG, "onPolylineClick: toString: " + polylineData.toString());
            if (polyline.getId().equals(polylineData.getPolyline().getId())) {
                polylineData
                        .getPolyline()
                        .setColor(ContextCompat.getColor(getApplicationContext(), R.color.red));
                polylineData.getPolyline().setZIndex(1);

                LatLng endLocation =
                        new LatLng(
                                polylineData.getLeg().endLocation.lat, polylineData.getLeg().endLocation.lng);
               durationText.setText(polylineData.getLeg().duration.toString());
            } else {
                polylineData.getPolyline().setColor(ContextCompat.getColor(getApplicationContext(), R.color.green));
                polylineData.getPolyline().setZIndex(0);
            }
        }
    }



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_site);
        initialSetup();
        getCurrentUser(userId);
        showMap();
        mainBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MapSiteActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        locationRequest = new LocationRequest();
        locationRequest.setPriority(Priority.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(LOCATION_INTERVAL);
        locationRequest.setFastestInterval(LOCATION_FASTEST_INTERVAL);
        locationRequest.setMaxWaitTime(LOCATION_MAX_WAIT_TIME);
        locationCallback =
                new LocationCallback() {
                    @Override
                    public void onLocationResult(@NonNull LocationResult locationResult) {
                        for (Location location : locationResult.getLocations()) {
                            Log.d("updated location:", String.valueOf(location.getLatitude()));
                            Log.d("updated location:", String.valueOf(location.getLongitude()));

                        }
                        super.onLocationResult(locationResult);
                    }
                };

//        getLastLocation();

        checkAndRequestLocationPermission();



    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        map.setMapType(GoogleMap.MAP_TYPE_TERRAIN);
        try {
            boolean success =
                    map.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.style_json));
            if (!success) {
                Log.e(TAG, "Style parsing failed.");
            }
        } catch (Resources.NotFoundException e) {
            Log.e(TAG, "Can't find style. Error: ", e);
        }
        if (mGeoApiContext == null) {
            mGeoApiContext = new GeoApiContext.Builder().apiKey("AIzaSyCNXu1M34Cx0OAERD2mmNK0qFm0BuvZzkQ").build();
        }
    }

}