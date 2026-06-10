package com.example.firebaselogin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    private EditText txtNombre, txtCorreo, txtPassword;
    private Button btnRegistrar, btnLogin;
    private FirebaseAuth mAuth;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
            );
            return insets;
        });

        // CONECTAR JAVA CON XML
        txtNombre = findViewById(R.id.txtNombre);
        txtCorreo = findViewById(R.id.txtCorreo);
        txtPassword = findViewById(R.id.txtPassword);

        btnRegistrar = findViewById(R.id.btnRegistrar);
        btnLogin = findViewById(R.id.btnLogin);

        // Inicializar instancias en Firebase
        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("usuarios");

        // Configuración de evento OnClick Registrar usuarios
        btnRegistrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String nombre = txtNombre.getText().toString().trim();
                String correo = txtCorreo.getText().toString().trim();
                String password = txtPassword.getText().toString().trim();

                // Validar campos obligatorios
                if (nombre.isEmpty() || correo.isEmpty() || password.isEmpty()) {
                    Toast.makeText(
                            MainActivity.this,
                            "Por favor llene todos los campos",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                if (password.length() < 6) {
                    Toast.makeText(
                            MainActivity.this,
                            "La contraseña debe tener al menos 6 caracteres",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                // Creamos la autenticación en Firebase Auth
                mAuth.createUserWithEmailAndPassword(correo, password)
                        .addOnCompleteListener(task -> {

                            if (task.isSuccessful()) {

                                String id = mAuth.getCurrentUser().getUid();

                                HashMap<String, String> datos = new HashMap<>();
                                datos.put("nombre", nombre);
                                datos.put("correo", correo);

                                databaseReference.child(id)
                                        .setValue(datos)
                                        .addOnCompleteListener(dbTask -> {

                                            if (dbTask.isSuccessful()) {

                                                Toast.makeText(
                                                        MainActivity.this,
                                                        "Usuario registrado correctamente",
                                                        Toast.LENGTH_SHORT
                                                ).show();

                                            } else {

                                                Toast.makeText(
                                                        MainActivity.this,
                                                        "Error al guardar datos",
                                                        Toast.LENGTH_SHORT
                                                ).show();
                                            }
                                        });

                            } else {

                                Toast.makeText(
                                        MainActivity.this,
                                        "Error al registrar usuario",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        });
            }
        });

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String correo = txtCorreo.getText().toString().trim();
                String password = txtPassword.getText().toString().trim();

                if(correo.isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Debes ingresar usuario y contraseña", Toast.LENGTH_SHORT).show();
                    return;
                }

                mAuth.signInWithEmailAndPassword(correo, password).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(MainActivity.this, "Bienvenido!!", Toast.LENGTH_SHORT).show();
                        // AGREGAR ESTO:
                        Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
                        startActivity(intent);
                        finish(); // Para que el usuario no pueda volver al login presionando "Atrás"
                    } else {
                        Toast.makeText(MainActivity.this, "Contraseña o datos inválidos", Toast.LENGTH_SHORT).show();
                    }
                });

            }
        });

    }
}