package com.example.receiverdemo;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private AirplaneModeReceiver airplaneReceiver;
    private boolean isReceiverRegistered = false;

    private TextView tvStatus;
    private Button btnToggleAirplane;
    private Button btnSendCustom;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialisation des vues
        tvStatus = findViewById(R.id.tvStatus);
        btnToggleAirplane = findViewById(R.id.btnToggleAirplane);
        btnSendCustom = findViewById(R.id.btnSendCustom);

        // Création du receiver (pas encore enregistré)
        airplaneReceiver = new AirplaneModeReceiver();

        // Bouton : Activer/Désactiver le receiver Mode Avion
        btnToggleAirplane.setOnClickListener(v -> toggleAirplaneReceiver());

        // Bouton : Envoyer un custom broadcast
        btnSendCustom.setOnClickListener(v -> sendCustomBroadcast());
    }

    /**
     * Active ou désactive le receiver dynamique pour le mode avion
     */
    private void toggleAirplaneReceiver() {
        if (!isReceiverRegistered) {
            // ENREGISTREMENT DYNAMIQUE
            IntentFilter filter = new IntentFilter();
            filter.addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED);
            registerReceiver(airplaneReceiver, filter);
            isReceiverRegistered = true;
            tvStatus.setText("✅ Receiver Mode Avion : ACTIVÉ (dynamique)");
            btnToggleAirplane.setText("❌ Désactiver Receiver Mode Avion");
            Toast.makeText(this, "Receiver Mode Avion activé !", Toast.LENGTH_SHORT).show();
        } else {
            // DÉSENREGISTREMENT
            unregisterReceiver(airplaneReceiver);
            isReceiverRegistered = false;
            tvStatus.setText("⭕ Receiver Mode Avion : DÉSACTIVÉ");
            btnToggleAirplane.setText("✅ Activer Receiver Mode Avion");
            Toast.makeText(this, "Receiver Mode Avion désactivé !", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Envoie un broadcast personnalisé
     */
    private void sendCustomBroadcast() {
        Intent intent = new Intent(this, CustomEventReceiver.class);
        intent.setAction("com.example.receiverdemo.CUSTOM_EVENT");
        intent.putExtra("message", "Bonjour depuis le custom broadcast !");
        sendBroadcast(intent);
        Toast.makeText(this, "📨 Custom Broadcast envoyé !", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Nettoyage : désenregistrer le receiver pour éviter les fuites mémoire
        if (isReceiverRegistered) {
            unregisterReceiver(airplaneReceiver);
            isReceiverRegistered = false;
        }
    }
}