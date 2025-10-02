package Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import Model.Report;
import Utils.DateFormatter;
import rmit.ad.assignmen2.R;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ReportHolder> {
    private List<Report> reports;
    private Context context;
    public ReportAdapter(Context context, List<Report> reports){
        this.context = context;
        this.reports = reports;
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public ReportAdapter.ReportHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.report_list, parent, false);
        return new ReportAdapter.ReportHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportAdapter.ReportHolder holder, int position) {
            Report report = reports.get(position);
            holder.dateDis.setText(DateFormatter.toDateString(report.getCreatedDate()));
            holder.desDis.setText(report.getDescription());
            holder.amountDis.setText(String.valueOf(report.getAmount()));
            holder.nameDis.setText(report.getOwner().getName());
    }

    @Override
    public int getItemCount() {
        if(reports != null){
            return reports.size();
        }
        return 0;
    }
    public static class ReportHolder extends RecyclerView.ViewHolder {
        TextView nameDis, amountDis, desDis, dateDis;
        public ReportHolder(@NonNull View itemView) {
            super(itemView);
           nameDis = itemView.findViewById(R.id.nameDis);
           amountDis = itemView.findViewById(R.id.amountDis);
           desDis = itemView.findViewById(R.id.descriptionDis);
           dateDis = itemView.findViewById(R.id.dateDis);
        }
    }
}
