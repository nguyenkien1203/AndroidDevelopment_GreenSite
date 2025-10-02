package rmit.ad.assignmen2;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.Continuation;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.ArrayList;
import java.util.Date;

import Model.User;
import Utils.DateFormatter;
import Utils.InputValidation;

public class RegisterActivity extends AppCompatActivity {
    final private FirebaseFirestore db = FirebaseFirestore.getInstance();
    EditText emailInput, passwordInput, nameInput;
    Button registerBtn;
    FirebaseAuth mAuth;
    TextView loginText;
    TextView nameErrorMessage, emailErrorMessage, passwordErrorMessage, imageErrorMessage;
    ProgressBar progressBar;
    ImageView uploadImage;
    StorageReference storageReference;
    private Uri imageUri;

    public void intinalSettings() {
        emailInput = findViewById(R.id.emailRegInput);
        passwordInput = findViewById(R.id.passwordRegInput);
        registerBtn = findViewById(R.id.registerBtn);
        loginText = findViewById(R.id.loginText);
        nameInput = findViewById(R.id.nameInput);
        uploadImage = findViewById(R.id.uploadImage);
        nameErrorMessage = findViewById(R.id.nameInputError);
        emailErrorMessage = findViewById(R.id.emailInputError);
        passwordErrorMessage = findViewById(R.id.passwordInputError);
        imageErrorMessage = findViewById(R.id.imageErrorMessage);
        progressBar = findViewById(R.id.progressBar);
        checkInput();
        checkImage();
    }

    public void checkImage() {
        if (imageUri == null) {
            imageErrorMessage.setVisibility(View.VISIBLE);
            registerBtn.setEnabled(false);
        } else {
            imageErrorMessage.setVisibility(View.GONE);
            registerBtn.setEnabled(true);
        }
    }

    public void checkInput() {
        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                registerBtn.setEnabled((!TextUtils.isEmpty(nameInput.getText().toString().trim())) && (InputValidation.isValidEmail(emailInput.getText().toString().trim())) && (InputValidation.isValidPass(passwordInput.getText().toString().trim(), 6, 10)));
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!InputValidation.isValidEmail(emailInput.getText().toString().trim())) {
                    emailErrorMessage.setVisibility(View.VISIBLE);
                } else {
                    emailErrorMessage.setVisibility(View.GONE);
                }
                if (!InputValidation.isValidPass(passwordInput.getText().toString().trim(), 6, 10)) {
                    passwordErrorMessage.setVisibility(View.VISIBLE);
                } else {
                    passwordErrorMessage.setVisibility(View.GONE);
                }
                if (TextUtils.isEmpty(nameInput.getText().toString().trim())) {
                    nameErrorMessage.setVisibility(View.VISIBLE);
                } else {
                    nameErrorMessage.setVisibility(View.GONE);
                }


            }

            @Override
            public void afterTextChanged(Editable s) {
                registerBtn.setEnabled((!TextUtils.isEmpty(nameInput.getText().toString().trim())) && (InputValidation.isValidEmail(emailInput.getText().toString().trim())) && (InputValidation.isValidPass(passwordInput.getText().toString().trim(), 6, 10)));
            }
        };
        nameInput.addTextChangedListener(textWatcher);
        emailInput.addTextChangedListener(textWatcher);
        passwordInput.addTextChangedListener(textWatcher);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        mAuth = FirebaseAuth.getInstance();
        intinalSettings();
        ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            Intent data = result.getData();
                            imageUri = data.getData();
                            uploadImage.setImageURI(imageUri);
                            if (imageUri != null) {
                                imageErrorMessage.setVisibility(View.GONE);
                            }
                        } else {
                            Toast.makeText(RegisterActivity.this, "No Image Selected", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
        uploadImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent photoPicker = new Intent();
                photoPicker.setAction(Intent.ACTION_GET_CONTENT);
                photoPicker.setType("image/*");
                activityResultLauncher.launch(photoPicker);
            }
        });

        registerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name, email, password;
                email = emailInput.getText().toString();
                password = passwordInput.getText().toString();
                name = nameInput.getText().toString();
                Date now = new Date();
                String filename = DateFormatter.toDateString(now);
                storageReference = FirebaseStorage.getInstance().getReference("images/" + filename);
                progressBar.setVisibility(View.VISIBLE);
                storageReference.putFile(imageUri)
                        .continueWithTask(new Continuation<UploadTask.TaskSnapshot, Task<Uri>>() {
                            @Override
                            public Task<Uri> then(@NonNull Task<UploadTask.TaskSnapshot> task) throws Exception {
                                if (!task.isSuccessful()) {
                                    throw task.getException();
                                }
                                return storageReference.getDownloadUrl();

                            }
                        })
                        .addOnCompleteListener(
                                uploadTask -> {
                                    if (uploadTask.isSuccessful()) {
                                        Uri downloadUri = uploadTask.getResult();
                                        Log.d("imageURL", downloadUri.toString());
                                        Toast.makeText(RegisterActivity.this, "Upload successfully", Toast.LENGTH_SHORT).show();
                                        User newUser = new User(email, password, null, name, downloadUri.toString(), null, null, null, null, new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
                                        mAuth.createUserWithEmailAndPassword(email, password)
                                                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                                                    @Override
                                                    public void onComplete(@NonNull Task<AuthResult> task) {
                                                        if (task.isSuccessful()) {
                                                            FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
                                                            newUser.setUserId(firebaseUser.getUid());
                                                            db.collection("users").document(newUser.getUserId()).set(newUser).addOnCompleteListener(addUserTask -> {
                                                                if (addUserTask.isSuccessful()) {
                                                                    Toast.makeText(RegisterActivity.this, "Register successfully", Toast.LENGTH_SHORT).show();
                                                                    progressBar.setVisibility(View.GONE);

                                                                } else {
                                                                    Toast.makeText(RegisterActivity.this, "Register failed", Toast.LENGTH_SHORT).show();
                                                                }
                                                            });
                                                            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                                                            startActivity(intent);
                                                            finish();
                                                        } else {
                                                            if (task.getException().toString().contains("The email address is already in use by another account.")) {
                                                                emailErrorMessage.setText("Your email has been existed");
                                                                emailErrorMessage.setVisibility(View.VISIBLE);
                                                            }
                                                        }
                                                    }
                                                });
                                    }
                                }
                        ).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Toast.makeText(RegisterActivity.this, "Upload failed", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

        loginText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });

    }
}