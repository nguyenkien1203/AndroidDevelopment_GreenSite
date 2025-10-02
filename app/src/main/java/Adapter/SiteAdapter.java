package Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

import Model.Site;
import rmit.ad.assignmen2.R;

public class SiteAdapter extends RecyclerView.Adapter<SiteAdapter.MyViewHolder> {
    private List<Site> sites;
    private Context context;
    private OnSiteSelected onSiteSelected;
    public SiteAdapter(Context context, OnSiteSelected onSiteSelected) {
        this.context = context;
        this.onSiteSelected = onSiteSelected;
    }
    public void setData(List<Site> sites) {
        this.sites = sites;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.site_list, parent, false);
        return new MyViewHolder(view, onSiteSelected);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Site site = sites.get(position);
        Glide.with(context).load(site.getImageUrl()).into(holder.siteImage);
        holder.siteName.setText(site.getName());
        holder.siteAddress.setText(site.getAddress());
        holder.ownerName.setText(site.getOwner().getName());
        holder.capacity.setText(String.valueOf(site.getMaxCapacity()));
    }

    @Override
    public int getItemCount() {
        if (sites != null) {
            return sites.size();
        }
        return 0;
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener{
        ImageView siteImage;
        TextView siteName;
        TextView ownerName;
        TextView siteAddress;
        TextView capacity;
        OnSiteSelected onSiteSelected;
         public MyViewHolder(@NonNull View itemView, OnSiteSelected onSiteSelected) {
             super(itemView);
             siteImage = itemView.findViewById(R.id.siteImage);
             siteName = itemView.findViewById(R.id.siteName);
             ownerName = itemView.findViewById(R.id.ownerName);
             siteAddress = itemView.findViewById(R.id.siteAddress);
             capacity = itemView.findViewById(R.id.siteCapacity);
             itemView.setOnClickListener(this);
             this.onSiteSelected = onSiteSelected;
         }

        @Override
        public void onClick(View v) {
            onSiteSelected.siteSelect(getAdapterPosition());
        }
    }
    public interface OnSiteSelected {
        void siteSelect(int position);
    }
}
