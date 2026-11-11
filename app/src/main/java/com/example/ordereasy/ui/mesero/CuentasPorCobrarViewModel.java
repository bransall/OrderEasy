package com.example.ordereasy.ui.mesero;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.ordereasy.OrderEasyApp;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.util.Resultado;

import java.util.List;

/** Estado de "Cuentas por cobrar". */
public class CuentasPorCobrarViewModel extends ViewModel {

    private final LiveData<Resultado<List<Visita>>> cuentas =
            OrderEasyApp.getInstancia().getContenedor().getObtenerCuentasPorCobrar().escuchar();

    public LiveData<Resultado<List<Visita>>> getCuentas() { return cuentas; }
}
