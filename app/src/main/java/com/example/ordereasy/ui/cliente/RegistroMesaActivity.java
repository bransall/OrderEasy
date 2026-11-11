package com.example.ordereasy.ui.cliente;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.R;
import com.example.ordereasy.databinding.ActivityRegistroMesaBinding;
import com.example.ordereasy.domain.reglas.DisponibilidadMesa;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.ui.comun.NombreRestaurante;
import com.example.ordereasy.util.Constantes;
import com.example.ordereasy.util.GeneradorCodigo;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

/**
 * Figma: "Registro de mesa". Dos formas de entrar:
 * - escanear el QR de la mesa (trae número y código);
 * - escribir el número y el código impreso junto al QR.
 */
public class RegistroMesaActivity extends AppCompatActivity {

    /** Espera tras la última tecla antes de consultar la mesa (evita una consulta por dígito). */
    private static final long ESPERA_CONSULTA_MS = 400;

    private ActivityRegistroMesaBinding vista;
    private RegistroMesaViewModel modelo;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable consultaPendiente = () -> modelo.consultar(numeroEscrito());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        vista = ActivityRegistroMesaBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, vista.barra.getRoot());
        Encabezado.configurar(vista.barra, getString(R.string.registro_titulo), R.color.modulo_cliente,
                v -> finish(), null);

        modelo = new ViewModelProvider(this).get(RegistroMesaViewModel.class);
        NombreRestaurante.observar(this, nombre -> {
            vista.textoRestaurante.setVisibility(nombre == null ? View.GONE : View.VISIBLE);
            if (nombre != null) {
                vista.textoRestaurante.setText(getString(R.string.registro_estas_en, nombre));
            }
        });

        vista.campoCodigo.setFilters(new InputFilter[]{
                new InputFilter.AllCaps(), new InputFilter.LengthFilter(Constantes.LONGITUD_CODIGO_MESA)});

        vista.campoNumero.addTextChangedListener(new CambioDeTexto() {
            @Override
            public void afterTextChanged(Editable s) {
                handler.removeCallbacks(consultaPendiente);
                if (numeroEscrito() > 0) {
                    handler.postDelayed(consultaPendiente, ESPERA_CONSULTA_MS);
                } else {
                    modelo.limpiarConsulta();
                }
                actualizarBoton();
            }
        });
        vista.campoCodigo.addTextChangedListener(new CambioDeTexto() {
            @Override
            public void afterTextChanged(Editable s) {
                actualizarBoton();
            }
        });
        vista.campoCodigo.setOnEditorActionListener((v, accion, e) -> {
            if (accion == EditorInfo.IME_ACTION_DONE && vista.btnConfirmar.isEnabled()) {
                confirmar();
                return true;
            }
            return false;
        });

        vista.btnEscanear.setOnClickListener(v -> escanear());
        vista.btnConfirmar.setOnClickListener(v -> confirmar());

        modelo.getDisponibilidad().observe(this, this::mostrarDisponibilidad);
        modelo.getConsultando().observe(this, consultando -> {
            if (consultando) {
                vista.textoDisponibilidad.setVisibility(View.VISIBLE);
                vista.textoDisponibilidad.setText(R.string.registro_consultando);
                vista.textoDisponibilidad.setTextColor(ContextCompat.getColor(this, R.color.texto_secundario));
                vista.textoPruebaOtra.setVisibility(View.GONE);
            }
            actualizarBoton();
        });
        modelo.getRegistrando().observe(this, registrando -> {
            vista.btnConfirmar.setText(registrando ? R.string.registro_registrando : R.string.registro_confirmar);
            actualizarBoton();
        });
        modelo.getError().observe(this, mensaje -> {
            vista.textoError.setText(mensaje);
            vista.textoError.setVisibility(mensaje == null ? View.GONE : View.VISIBLE);
        });
        modelo.getRegistrada().observe(this, evento -> {
            if (evento.tomar() != null) {
                NavegacionCliente.abrirMenuComoInicio(this);
                finish();
            }
        });
        modelo.getYaTieneVisita().observe(this, evento -> {
            String mensaje = evento.tomar();
            if (mensaje != null) {
                new MaterialAlertDialogBuilder(this)
                        .setMessage(mensaje)
                        .setPositiveButton(R.string.registro_ir_a_mi_visita, (d, w) -> {
                            NavegacionCliente.abrirSeguimiento(this);
                            finish();
                        })
                        .setNegativeButton(R.string.cancelar, null)
                        .show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(consultaPendiente);
        super.onDestroy();
    }

    private void escanear() {
        GmsBarcodeScannerOptions opciones = new GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .enableAutoZoom()
                .build();
        GmsBarcodeScanner escaner = GmsBarcodeScanning.getClient(this, opciones);
        escaner.startScan()
                .addOnSuccessListener(codigo -> modelo.registrarDesdeQr(codigo.getRawValue()))
                .addOnFailureListener(e ->
                        Snackbar.make(vista.raiz, R.string.registro_escaner_error, Snackbar.LENGTH_LONG).show());
    }

    private void confirmar() {
        modelo.registrar(numeroEscrito(), vista.campoCodigo.getText().toString());
    }

    private void mostrarDisponibilidad(DisponibilidadMesa d) {
        if (d == null) {
            vista.textoDisponibilidad.setVisibility(View.GONE);
            vista.textoPruebaOtra.setVisibility(View.GONE);
            actualizarBoton();
            return;
        }
        vista.textoDisponibilidad.setVisibility(View.VISIBLE);
        if (d.sePuedeOcupar()) {
            vista.textoDisponibilidad.setText(R.string.registro_disponible);
            vista.textoDisponibilidad.setTextColor(ContextCompat.getColor(this, R.color.exito));
            vista.textoPruebaOtra.setVisibility(View.GONE);
        } else {
            vista.textoDisponibilidad.setText(d == DisponibilidadMesa.OCUPADA
                    ? R.string.registro_ocupada : R.string.registro_no_existe);
            vista.textoDisponibilidad.setTextColor(ContextCompat.getColor(this, R.color.error));
            vista.textoPruebaOtra.setVisibility(View.VISIBLE);
        }
        actualizarBoton();
    }

    /** "Confirmar mesa" solo se activa con una mesa disponible y un código completo. */
    private void actualizarBoton() {
        DisponibilidadMesa d = modelo.getDisponibilidad().getValue();
        boolean codigoCompleto = GeneradorCodigo.esFormatoValido(
                GeneradorCodigo.normalizar(vista.campoCodigo.getText().toString()));
        boolean ocupado = Boolean.TRUE.equals(modelo.getRegistrando().getValue())
                || Boolean.TRUE.equals(modelo.getConsultando().getValue());
        boolean habilitado = d != null && d.sePuedeOcupar() && codigoCompleto && !ocupado;
        vista.btnConfirmar.setEnabled(habilitado);
        vista.btnConfirmar.setAlpha(habilitado ? 1f : 0.5f);
    }

    private int numeroEscrito() {
        try {
            return Integer.parseInt(vista.campoNumero.getText().toString().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** TextWatcher con solo el método que se usa. */
    private abstract static class CambioDeTexto implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }
    }
}
