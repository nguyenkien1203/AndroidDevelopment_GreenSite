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

import java.util.List;

import Model.User;
import rmit.ad.assignmen2.R;

public class VolunteerAdapter extends RecyclerView.Adapter<VolunteerAdapter.VolunteerHolder> {
    private List<User> volunteers;
    private Context context;
    public VolunteerAdapter(List<User> volunteers, Context context){
        this.volunteers = volunteers;
        notifyDataSetChanged();
        this.context = context;
    }


    @NonNull
    @Override
    public VolunteerHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.volunteer_list, parent, false);
       return new VolunteerHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VolunteerHolder holder, int position) {
        User volunteer = volunteers.get(position);
        Glide.with(context).load(volunteer.getImageUrl()).into(holder.userImage);
        holder.userName.setText(volunteer.getName());
        holder.userEmail.setText(volunteer.getGmail());
    }

    @Override
    public int getItemCount() {
        if(volunteers != null){
            return volunteers.size();
        }
        return 0;
    }
    public static class VolunteerHolder extends RecyclerView.ViewHolder {
        ImageView userImage;
        TextView userName;
        TextView userEmail;
        public VolunteerHolder(@NonNull View itemView) {
            super(itemView);
            userImage = itemView.findViewById(R.id.userImage);
            userName = itemView.findViewById(R.id.userName);
            userEmail = itemView.findViewById(R.id.userEmail);
        }
    }
}
