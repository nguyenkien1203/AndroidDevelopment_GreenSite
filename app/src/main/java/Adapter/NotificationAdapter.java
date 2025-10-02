package Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import Model.Notification;
import Model.Report;
import rmit.ad.assignmen2.R;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationHolder> {
    private List<Notification> notifications;
    private Context context;
    public NotificationAdapter(Context context, List<Notification> notifications){
        this.context = context;
        this.notifications = notifications;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotificationAdapter.NotificationHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.notification_list, parent, false);
        return new NotificationAdapter.NotificationHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationAdapter.NotificationHolder holder, int position) {
        Notification notification = notifications.get(position);
        holder.nameDis.setText(notification.getOwnerName());
        holder.desDis.setText(notification.getMessage());
    }

    @Override
    public int getItemCount() {
        if(notifications != null){
            return notifications.size();
        }
        return 0;
    }
    public static class NotificationHolder extends RecyclerView.ViewHolder{
        TextView nameDis, desDis;
        public NotificationHolder(@NonNull View itemView) {
            super(itemView);
            nameDis = itemView.findViewById(R.id.nameDis);
            desDis = itemView.findViewById(R.id.descriptionDis);
        }
    }
}
