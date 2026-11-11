package com.example.ordereasy.ui.cliente;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ordereasy.R;
import com.example.ordereasy.databinding.ActivityBienvenidaBinding;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.NombreRestaurante;

/** Figma: "Bienvenida" → "Registrar mi llegada". */
public class BienvenidaActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        ActivityBienvenidaBinding vista = ActivityBienvenidaBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, null);
        NombreRestaurante.observar(this, nombre -> vista.textoBienvenida.setText(nombre == null
                ? getString(R.string.bienvenida_generica)
                : getString(R.string.bienvenida_restaurante, nombre)));
        vista.btnRegistrar.setOnClickListener(v ->
                startActivity(new Intent(this, RegistroMesaActivity.class)));
    }
}
