package com.example.receiverdemo;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class AirplaneModeReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // Vérifier que c'est bien le broadcast du mode avion
        if (Intent.ACTION_AIRPLANE_MODE_CHANGED.equals(intent.getAction())) {

            // Récupérer l'état du mode avion
            boolean isAirplaneOn = intent.getBooleanExtra("state", false);

            String message = isAirplaneOn
                    ? "✈️ Mode Avion ACTIVÉ - Plus de connexion !"
                    : "📡 Mode Avion DÉSACTIVÉ - Connexions rétablies";

            // Afficher un Toast
            Toast.makeText(context, message, Toast.LENGTH_LONG).show();
        }
    }
}