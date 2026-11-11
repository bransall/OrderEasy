package com.example.ordereasy.ui.mesero;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.ColorRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.R;
import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.data.enums.FormaPago;
import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.databinding.ActivityCobrarCuentaBinding;
import com.example.ordereasy.databinding.ItemLineaCuentaBinding;
import com.example.ordereasy.domain.reglas.ReglasVisita;
import com.example.ordereasy.domain.usecase.mesero.ObtenerCuentasPorCobrar;
import com.example.ordereasy.ui.comun.Bordes;
import com.example.ordereasy.ui.comun.Encabezado;
import com.example.ordereasy.ui.comun.Modulos;
import com.example.ordereasy.ui.comun.Tiempos;
import com.example.ordereasy.util.Formato;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;
import java.util.Locale;

/**
 * "Cobrar cuenta": detalle de lo consumido (solo se cobra lo entregado), total, forma de pago
 * (efectivo o tarjeta) y "Cobrar". Al cobrar, la visita se cierra y la mesa queda libre.
 * La abren el mesero (Cuentas por cobrar) y el admin (Gestión de mesas → Cobrar cuenta).
 */
public class CobrarCuentaActivity extends AppCompatActivity {

    private static final String EXTRA_VISITA_ID = "visitaId";
    private static final String EXTRA_MESA = "mesa";
    private static final String EXTRA_MODULO = "modulo";

    private ActivityCobrarCuentaBinding vista;
    private CobrarCuentaViewModel modelo;
    private int mesa;
    @ColorRes
    private int color;
    private long total;
    private boolean cerrada;

    public static Intent abrir(Context ctx, String visitaId, int mesa, Rol modulo) {
        return new Intent(ctx, CobrarCuentaActivity.class)
                .putExtra(EXTRA_VISITA_ID, visitaId)
                .putExtra(EXTRA_MESA, mesa)
                .putExtra(EXTRA_MODULO, modulo.name());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String visitaId = getIntent().getStringExtra(EXTRA_VISITA_ID);
        if (visitaId == null
                || !OrderEasyApp.getInstancia().getContenedor().getRestaurarSesion().haySesionGuardada()) {
            Modulos.irAlInicio(this);
            finish();
            return;
        }
        EdgeToEdge.enable(this);
        vista = ActivityCobrarCuentaBinding.inflate(getLayoutInflater());
        setContentView(vista.getRoot());
        Bordes.aplicar(this, vista.raiz, vista.barra.getRoot());

        mesa = getIntent().getIntExtra(EXTRA_MESA, 0);
        color = Modulos.color(Rol.ADMIN.name().equals(getIntent().getStringExtra(EXTRA_MODULO)) ? Rol.ADMIN : Rol.MESERO);
        Encabezado.configurar(vista.barra, getString(R.string.cobrar_titulo), color, v -> finish(), null);
        vista.btnCobrar.setBackgroundTintList(ContextCompat.getColorStateList(this, color));
        vista.mesa.setText(getString(R.string.mesa_numero, mesa));

        modelo = new ViewModelProvider(this).get(CobrarCuentaViewModel.class);
        modelo.iniciar(visitaId);

        vista.chipEfectivo.setOnClickListener(v -> modelo.elegir(FormaPago.EFECTIVO));
        vista.chipTarjeta.setOnClickListener(v -> modelo.elegir(FormaPago.TARJETA));
        vista.btnCobrar.setOnClickListener(v -> confirmar());

        modelo.getVisita().observe(this, r -> pintarVisita(r.esExito() ? r.getDato() : null));
        modelo.getOrdenes().observe(this, r -> {
            if (r.esExito()) {
                pintarOrdenes(r.getDato());
            } else {
                vista.textoError.setText(r.getMensaje());
                vista.textoError.setVisibility(View.VISIBLE);
            }
        });
        modelo.getFormaPago().observe(this, forma -> {
            pintarChip(vista.chipEfectivo, forma == FormaPago.EFECTIVO);
            pintarChip(vista.chipTarjeta, forma == FormaPago.TARJETA);
            pintarBoton();
        });
        modelo.getCobrando().observe(this, c -> pintarBoton());
        modelo.getError().observe(this, mensaje -> {
            vista.textoError.setText(mensaje);
            vista.textoError.setVisibility(mensaje == null ? View.GONE : View.VISIBLE);
        });
        modelo.getCobrado().observe(this, evento -> {
            Long cobradoTotal = evento.tomar();
            FormaPago forma = modelo.getFormaPago().getValue();
            if (cobradoTotal != null && forma != null) {
                Toast.makeText(this, getString(R.string.cobrar_hecho, mesa, Formato.precio(cobradoTotal),
                        forma.getEtiqueta().toLowerCase(Locale.ROOT)), Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void pintarVisita(Visita visita) {
        cerrada = visita == null || visita.getEstado() == null || visita.getEstado().esFinal();
        if (visita != null && visita.getEstado() == EstadoVisita.CUENTA_PEDIDA) {
            vista.espera.setText(ObtenerCuentasPorCobrar.textoEspera(visita, System.currentTimeMillis()));
            vista.espera.setVisibility(View.VISIBLE);
        } else {
            vista.espera.setVisibility(View.GONE);
        }
        vista.avisoSinPedir.setVisibility(visita != null && visita.getEstado() == EstadoVisita.ACTIVA
                ? View.VISIBLE : View.GONE);
        if (cerrada && !Boolean.TRUE.equals(modelo.getCobrando().getValue())) {
            vista.textoError.setText(R.string.cobrar_ya_cerrada);
            vista.textoError.setVisibility(View.VISIBLE);
        }
        pintarBoton();
    }

    /** Cada orden con su total; las canceladas y las no entregadas se ven pero no se suman. */
    private void pintarOrdenes(List<Orden> lista) {
        vista.lineas.removeAllViews();
        for (Orden o : lista) {
            ItemLineaCuentaBinding linea = ItemLineaCuentaBinding.inflate(getLayoutInflater(), vista.lineas, true);
            linea.numero.setText(getString(R.string.cobrar_orden, Formato.numeroOrden(o.getNumero()))
                    + Tiempos.sufijo(o.getTiempo()));
            linea.resumen.setText(o.resumenItems());
            linea.total.setText(Formato.precio(o.getTotalCentavos()));
            boolean seCobra = o.getEstado() == EstadoOrden.ENTREGADA;
            if (!seCobra) {
                linea.nota.setVisibility(View.VISIBLE);
                linea.nota.setText(o.getEstado() == EstadoOrden.CANCELADA
                        ? R.string.cobrar_cancelada : R.string.cobrar_pendiente);
                linea.total.setPaintFlags(linea.total.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                linea.total.setTextColor(ContextCompat.getColor(this, R.color.texto_secundario));
            }
        }
        total = ReglasVisita.totalACobrar(lista);
        vista.total.setText(Formato.precio(total));
        pintarBoton();
    }

    private void pintarBoton() {
        boolean ocupado = Boolean.TRUE.equals(modelo.getCobrando().getValue());
        vista.btnCobrar.setText(ocupado ? getString(R.string.cobrar_cobrando)
                : getString(R.string.cobrar_boton, Formato.precio(total)));
        vista.btnCobrar.setEnabled(!ocupado && !cerrada && total > 0);
    }

    private void pintarChip(TextView chip, boolean seleccionado) {
        chip.setSelected(seleccionado);
        if (seleccionado) {
            chip.setBackgroundResource(R.drawable.bg_chip_seleccionado);
            chip.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, color)));
            chip.setTextColor(ContextCompat.getColor(this, R.color.white));
        } else {
            chip.setBackgroundResource(R.drawable.bg_chip);
            chip.setBackgroundTintList(null);
            chip.setTextColor(ContextCompat.getColor(this, R.color.texto_secundario));
        }
    }

    private void confirmar() {
        FormaPago forma = modelo.getFormaPago().getValue();
        if (forma == null) {
            modelo.cobrar(); // el caso de uso responde "Elige cómo pagó el cliente"
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.cobrar_confirmar_titulo)
                .setMessage(getString(R.string.cobrar_confirmar_mensaje, mesa, Formato.precio(total),
                        forma.getEtiqueta().toLowerCase(Locale.ROOT)))
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(getString(R.string.cobrar_boton, Formato.precio(total)), (d, w) -> modelo.cobrar())
                .show();
    }
}
