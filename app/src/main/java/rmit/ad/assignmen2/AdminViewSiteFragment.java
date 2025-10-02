package rmit.ad.assignmen2;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import java.util.List;

import Adapter.SiteAdapter;
import Callback.FirebaseCallback;
import Model.Site;
import Service.SiteService;


public class AdminViewSiteFragment extends Fragment implements SiteAdapter.OnSiteSelected {
    private RecyclerView recyclerView;
    private SiteAdapter siteAdapter;
    private SiteService siteService;
    private List<Site> allSite;



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        siteService = new SiteService();

    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_admin_view_site, container, false);
        recyclerView = view.findViewById(R.id.siteList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        siteAdapter = new SiteAdapter(getContext(), this);
        siteService.getAdminAllSite(new FirebaseCallback<List<Site>>() {
            @Override
            public void callbackListRes(List<List<Site>> listT) {

            }

            @Override
            public void callbackRes(List<Site> sites) {
                if(sites == null){
                    Log.d(TAG, "Can not get data");
                }
                else {
                    allSite = sites;
                    siteAdapter.setData(allSite);
                    recyclerView.setAdapter(siteAdapter);
                }
            }
        });
        return view;
    }

    @Override
    public void siteSelect(int position) {
        Toast.makeText(getContext(), allSite.get(position).getName(), Toast.LENGTH_SHORT).show();
    }
}