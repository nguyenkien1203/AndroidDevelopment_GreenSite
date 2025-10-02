
package rmit.ad.assignmen2;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

import Utils.InputValidation;

public class LoginActivity extends AppCompatActivity {
    EditText emailInput, passwordInput;
    Button loginBtn;
    FirebaseAuth mAuth;
    TextView signUpTextView;
    TextView emailErrorMessage, passwordErrorMessage;
    public void initialSetup(){
        emailInput = findViewById(R.id.emailLoginInput);
        passwordInput = findViewById(R.id.passworLoginInput);
        loginBtn = findViewById(R.id.loginBtn);
        signUpTextView = findViewById(R.id.signUpText);
        emailErrorMessage = findViewById(R.id.emailInputError);
        passwordErrorMessage = findViewById(R.id.passwordInputError);
        checkInput();
    }
    public void checkInput() {
        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                if((!InputValidation.isValidEmail(emailInput.getText().toString().trim())) && (!InputValidation.isValidPass(passwordInput.getText().toString().trim(), 6, 10))){
                    loginBtn.setEnabled(false);
                }
                else {
                    loginBtn.setEnabled(true);
                }
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(!InputValidation.isValidEmail(emailInput.getText().toString().trim())){
                    emailErrorMessage.setVisibility(View.VISIBLE);
                }
                else {
                    emailErrorMessage.setVisibility(View.GONE);
                }
                if(!InputValidation.isValidPass(passwordInput.getText().toString().trim(), 6 , 10)){
                    passwordErrorMessage.setVisibility(View.VISIBLE);
                }
                else {
                    passwordErrorMessage.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                if((!InputValidation.isValidEmail(emailInput.getText().toString().trim())) && (!InputValidation.isValidPass(passwordInput.getText().toString().trim(), 6, 10))){
                    loginBtn.setEnabled(false);
                }
                else {
                    loginBtn.setEnabled(true);
                }
            }
        };
        emailInput.addTextChangedListener(textWatcher);
        passwordInput.addTextChangedListener(textWatcher);
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        mAuth = FirebaseAuth.getInstance();
        initialSetup();
        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email, password;
                email = emailInput.getText().toString();
                password = passwordInput.getText().toString();
                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener( new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {

                                    // Sign in success, update UI with the signed-in user's information
                                    Toast.makeText(LoginActivity.this, "Login successfully", Toast.LENGTH_SHORT).show();
                                    if(email.equals("admin@gmail.com")){
                                        Intent intent = new Intent(LoginActivity.this, AdminActivity.class);
                                        startActivity(intent);
                                        finish();
                                    }
                                    else {
                                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                                        startActivity(intent);
                                        finish();
                                    }

                                } else {
                                    // If sign in fails, display a message to the user.
                                    Toast.makeText(LoginActivity.this, "Login Failed", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });

            }
        });
        signUpTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}