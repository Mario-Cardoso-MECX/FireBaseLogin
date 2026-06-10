package com.example.firebaselogin;

import android.os.Bundle;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class DashboardActivity extends AppCompatActivity {

    private SeekBar sbBrightness;
    private TextView tvPercentage;
    private CardView cardPowerOff;
    private CardView cardPowerSaving;
    private CardView cardMainLight; // Declaramos el botón central gigante

    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Inicializar Firebase
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        databaseReference = FirebaseDatabase.getInstance().getReference("dispositivos").child(userId);

        // Conectar con el diseño
        sbBrightness = findViewById(R.id.sbBrightness);
        tvPercentage = findViewById(R.id.tvPercentage);
        cardPowerOff = findViewById(R.id.cardPowerOff);
        cardPowerSaving = findViewById(R.id.cardPowerSaving);
        cardMainLight = findViewById(R.id.cardMainLight); // Conectamos el botón

        // 1. LÓGICA DE ENCENDIDO (Botón Central)
        cardMainLight.setOnClickListener(view -> {
            databaseReference.child("estado").setValue("ON");
            databaseReference.child("brillo").setValue(100); // Lo prendemos al 100%

            sbBrightness.setProgress(100);
            tvPercentage.setText("100%");
            Toast.makeText(DashboardActivity.this, "Luz encendida al máximo", Toast.LENGTH_SHORT).show();
        });

        // 2. Lógica del Slider de brillo
        sbBrightness.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvPercentage.setText(progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                int valorBrillo = seekBar.getProgress();
                databaseReference.child("brillo").setValue(valorBrillo);

                // Si el usuario sube el brillo, lógicamente queremos que se encienda
                if (valorBrillo > 0) {
                    databaseReference.child("estado").setValue("ON");
                } else {
                    databaseReference.child("estado").setValue("OFF");
                }
            }
        });

        // 3. Lógica del botón de apagar
        cardPowerOff.setOnClickListener(view -> {
            databaseReference.child("estado").setValue("OFF");
            sbBrightness.setProgress(0);
            tvPercentage.setText("0%");
            Toast.makeText(DashboardActivity.this, "Señal de apagado enviada", Toast.LENGTH_SHORT).show();
        });

        // 4. Lógica del botón de Ahorro de Energía
        cardPowerSaving.setOnClickListener(view -> {
            int nivelAhorro = 20;
            databaseReference.child("estado").setValue("ON");
            databaseReference.child("brillo").setValue(nivelAhorro);

            sbBrightness.setProgress(nivelAhorro);
            tvPercentage.setText(nivelAhorro + "%");
            Toast.makeText(DashboardActivity.this, "Modo Ahorro de Energía activado", Toast.LENGTH_SHORT).show();
        });
    }
}