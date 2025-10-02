package Service;

import static android.content.ContentValues.TAG;

import android.util.Log;

import com.google.android.gms.common.api.Result;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;


import Callback.FirebaseCallback;
import Model.Site;
import Model.User;
public class SiteService {
    private FirebaseFirestore firestore = FirebaseFirestore.getInstance();
    private final CollectionReference reference = firestore.collection("sites");

    public SiteService() {
    }

    public void getAllSite(String userId, FirebaseCallback<List<Site>> callback){

        reference
                .whereNotEqualTo("owner.userId", userId)
                .get()
                .addOnCompleteListener(
                        getSiteTask -> {
                            if(getSiteTask.isSuccessful()){
                                List<Site> siteList = new ArrayList<Site>();
                                for(QueryDocumentSnapshot document : getSiteTask.getResult()){
                                    Site site = document.toObject(Site.class);
                                    site.setSiteId(document.getId());
                                    siteList.add(site);
                                }
                            callback.callbackRes(siteList);
                            }
                            else {
                                callback.callbackRes(null);
                            }
                        }
                );
    }
    public void getAdminAllSite(FirebaseCallback<List<Site>>callback){
        reference
                .get()
                .addOnCompleteListener(
                        getSiteTask -> {
                            if(getSiteTask.isSuccessful()){
                                List<Site> siteList = new ArrayList<Site>();
                                for(QueryDocumentSnapshot document : getSiteTask.getResult()){
                                    Site site = document.toObject(Site.class);
                                    site.setSiteId(document.getId());
                                    siteList.add(site);
                                }
                                callback.callbackRes(siteList);
                            }
                            else {
                                callback.callbackRes(null);
                            }
                        }
                );
    }
    public void getOneSite(String siteId, FirebaseCallback<Site> callback){
        reference
                .document(siteId)
                .get()
                .addOnCompleteListener(
                        getTask -> {
                            if(getTask.isSuccessful()){
                                DocumentSnapshot document = getTask.getResult();
                                Site getSite = document.toObject(Site.class);
                                getSite.setSiteId(document.getId());
                                callback.callbackRes(getSite);
                            }
                            else {
                                callback.callbackRes(null);
                            }
                        }
                );
    }
    public void updateSite(String siteId, Site updateSite, FirebaseCallback<Site> callback){
        reference
                .document(siteId)
                .set(updateSite)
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
    public void updateVolunteers(String siteId, User volunteer, FirebaseCallback<User> callback){
        reference
                .document(siteId)
                .update("volunteer", FieldValue.arrayUnion(volunteer))
                .addOnCompleteListener(
                        uploadTask -> {
                            if(uploadTask.isSuccessful()){
                                Log.d(TAG, "DocumentSnapshot successfully updated!");
                                callback.callbackRes(volunteer);
                            }
                            else {
                                Log.d(TAG, "DocumentSnapshot updated failed!");
                                callback.callbackRes(null);
                            }
                        }
                );
    }

}
