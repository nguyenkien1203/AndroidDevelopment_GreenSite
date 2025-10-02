package Service;

import static android.content.ContentValues.TAG;

import android.content.Context;
import android.preference.Preference;
import android.util.Log;


import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import Callback.FirebaseCallback;
import Model.Notification;
import Model.Report;
import Model.Site;
import Model.User;
import Utils.PreferenceManager;
import rmit.ad.assignmen2.R;

public class UserService {
    private final FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
    private final FirebaseFirestore fireStore = FirebaseFirestore.getInstance();
    private final CollectionReference userReference = fireStore.collection("users");
    private final CollectionReference reportReference = fireStore.collection("reports");
    private PreferenceManager preferenceManager;
    private Context context;

    public UserService() {

    }

    public void getCurrentUserId(String userId, FirebaseCallback<User> callback){
        userReference
                .document(userId)
                .get()
                .addOnCompleteListener(
                        getTask -> {
                            if(getTask.isSuccessful()){
                                User user = new User();
                                DocumentSnapshot documentSnapshot = getTask.getResult();
                                user = documentSnapshot.toObject(User.class);
                                user.setUserId(documentSnapshot.getId());
                                callback.callbackRes(user);
                            }
                            else {
                                callback.callbackRes(null);
                            }

                        }
                );
    }
    public void updateVolunteerSite(String userId, Site volunteerSite, FirebaseCallback<Site> callback){
        userReference
                .document(userId)
                .update("volunteerSite", FieldValue.arrayUnion(volunteerSite))
                .addOnCompleteListener(
                        updateTask -> {
                            if(updateTask.isSuccessful()){
                                callback.callbackRes(volunteerSite);
                            }
                            else {
                                callback.callbackRes(null);
                            }
                        }
                );
    }
    public void updateRequest(String userId, Report report, FirebaseCallback<Report> callback){
        userReference
                .document(userId)
                .update("reports", FieldValue.arrayUnion(report))
                .addOnCompleteListener(
                        updateTask -> {
                            if(updateTask.isSuccessful()){
                                callback.callbackRes(report);
                            }
                            else {
                                callback.callbackRes(null);
                            }
                        }
                );
    }
    public void getJoinSite(String userId, FirebaseCallback<List<Site>>callback){
        userReference
                .document(userId)
                .get()
                .addOnCompleteListener(
                        getTask -> {
                            if (getTask.isSuccessful()){
                                User user = new User();
                                DocumentSnapshot documentSnapshot = getTask.getResult();
                                user = documentSnapshot.toObject(User.class);
                                List<Site> sites = user.getVolunteerSite();
                                callback.callbackRes(sites);
                            }
                            else {
                                callback.callbackRes(null);
                            }
                        }
                );
    }
    public void getAllReport(String userId, FirebaseCallback<List<Report>>callback){
        reportReference
                .whereEqualTo("owner.userId", userId)
                .get()
                .addOnCompleteListener(
                        getTask -> {
                            if (getTask.isSuccessful()){
                                List<Report> reportList = new ArrayList<>();
                                for(QueryDocumentSnapshot document : getTask.getResult()){
                                    Report report = document.toObject(Report.class);
                                    report.setReportId(document.getId());
                                    reportList.add(report);
                                }
                                callback.callbackRes(reportList);
                            }
                            else {
                                callback.callbackRes(null);
                            }
                        }
                );
    }
    public void updateSite(String userId, Site updateSite, FirebaseCallback<Site> callback){
        userReference
                .document(userId)
                .update("ownSite", updateSite)
                .addOnCompleteListener(
                        updateTask -> {
                            if(updateTask.isSuccessful()){
                                Log.d(TAG, "DocumentSnapshot successfully updated!");
                                callback.callbackRes(updateSite);

                            }

                            else {
                                Log.d(TAG, "DocumentSnapshot updated failed!");
                                callback.callbackRes(null);
                            }
                        }
                );
    }
    public void updateNotification(String userId, Notification notification, FirebaseCallback<Notification> callback){
        userReference
                .document(userId)
                .update("notifications", FieldValue.arrayUnion(notification))
                .addOnCompleteListener(
                        updateTask -> {
                            if(updateTask.isSuccessful()){
                                Log.d(TAG, "DocumentSnapshot successfully updated!");
                                callback.callbackRes(notification);
                            }
                            else {
                                Log.d(TAG, "DocumentSnapshot updated failed!");
                                callback.callbackRes(null);
                            }
                        }
                );
    }
    public void getAllAdminReport(FirebaseCallback<List<Report>>callback){
        reportReference
                .get()
                .addOnCompleteListener(
                        getTask -> {
                            if (getTask.isSuccessful()){
                                List<Report> reportList = new ArrayList<>();
                                for(QueryDocumentSnapshot document : getTask.getResult()){
                                    Report report = document.toObject(Report.class);
                                    report.setReportId(document.getId());
                                    reportList.add(report);
                                }
                                callback.callbackRes(reportList);
                            }
                            else {
                                callback.callbackRes(null);
                            }
                        }
                );
    }
    public User getCurrentUser() {
        return preferenceManager.getCurrentUser();
    }

    public void setCurrentUser(User currentUser) {
        preferenceManager.putCurrentUser(currentUser);
    }
    
}
