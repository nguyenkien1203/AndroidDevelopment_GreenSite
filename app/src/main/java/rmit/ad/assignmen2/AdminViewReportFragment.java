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

import java.util.List;

import Adapter.ReportAdapter;
import Callback.FirebaseCallback;
import Model.Report;
import Service.UserService;


public class AdminViewReportFragment extends Fragment {
    private RecyclerView recyclerView;
    private ReportAdapter reportAdapter;
    private UserService userService;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userService = new UserService();
    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view =  inflater.inflate(R.layout.fragment_admin_view_report, container, false);
        recyclerView = view.findViewById(R.id.reportList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        userService.getAllAdminReport(new FirebaseCallback<List<Report>>() {
            @Override
            public void callbackListRes(List<List<Report>> listT) {

            }

            @Override
            public void callbackRes(List<Report> reports) {
                if(reports == null){
                    Log.d(TAG, "Can not get data");
                }
                else {
                    reportAdapter = new ReportAdapter(getContext(), reports);
                    recyclerView.setAdapter(reportAdapter);
                }
            }
        });
        return view;
    }
}