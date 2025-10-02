package rmit.ad.assignmen2;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;
import java.util.List;

import Callback.FirebaseCallback;
import Model.Report;
import Model.User;
import Service.UserService;
import Utils.InputValidation;
import rmit.ad.assignmen2.R;

public class CreateReportFragment extends Fragment {

    private EditText amountInput, descriptionInput;
    private TextView amountError, descriptionError;
    private Button button;
    private ProgressBar progressBar;
    private FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
    private String userId = firebaseUser.getUid();
    final private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private UserService userService;

    public void OnInputCheck(){
        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                if(TextUtils.isEmpty(amountInput.getText().toString().trim()) || TextUtils.isEmpty(descriptionInput.getText().toString().trim())){
                    button.setEnabled(false);
                }
                else {
                    button.setEnabled(true);
                }
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(TextUtils.isEmpty(amountInput.getText().toString())){
                    amountError.setVisibility(View.VISIBLE);
                }
                else {
                    if(Integer.parseInt(amountInput.getText().toString().trim()) <= 0){
                        amountError.setVisibility(View.VISIBLE);
                    }
                    else {
                        amountError.setVisibility(View.GONE);
                    }
                }
                if(!InputValidation.isValidStringCharacters(descriptionInput.getText().toString().trim(), 10, 20)){
                    descriptionError.setVisibility(View.VISIBLE);
                }
                else {
                    descriptionError.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                String amount = amountInput.getText().toString().trim();
                String description = descriptionInput.getText().toString().trim();
                if(InputValidation.isValidStringCharacters(description, 10, 20)
                && amount != null
                && Integer.parseInt(amount) > 0){
                    button.setEnabled(true);
                }
                else {
                    button.setEnabled(false);
                }
            }
        };
        amountInput.addTextChangedListener(textWatcher);
        descriptionInput.addTextChangedListener(textWatcher);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        userService = new UserService();

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_create_report, container, false);
        amountInput = (EditText) view.findViewById(R.id.amountInput);
        descriptionInput = (EditText) view.findViewById(R.id.descriptionInput);
        amountError = view.findViewById(R.id.amountInputError);
        descriptionError = view.getRootView().findViewById(R.id.descriptionInputError);
        button = view.findViewById(R.id.addReportBtn);
        progressBar = view.findViewById(R.id.progressBar);
        OnInputCheck();
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Double amount = Double.parseDouble(amountInput.getText().toString().trim());
                String description = descriptionInput.getText().toString().trim();
                Date now = new Date();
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
                                    DocumentReference documentReference = db.collection("reports").document();
                                    String reportId = documentReference.getId();
                                    Report report = new Report(reportId, user, description, amount, now);
                                    db.collection("reports").document(reportId).set(report).addOnCompleteListener(
                                            addReportTask -> {
                                                if (addReportTask.isSuccessful()){
                                                    userService.updateRequest(
                                                            userId, report, new FirebaseCallback<Report>() {
                                                                @Override
                                                                public void callbackListRes(List<Report> listT) {

                                                                }

                                                                @Override
                                                                public void callbackRes(Report report) {
                                                                    Toast.makeText(getContext(), "Create report successfully", Toast.LENGTH_SHORT).show();
                                                                }
                                                            }
                                                    );
                                                }
                                            }
                                    );
                                }
                            }
                        }
                );

            }
        });
        return view;
    }
}