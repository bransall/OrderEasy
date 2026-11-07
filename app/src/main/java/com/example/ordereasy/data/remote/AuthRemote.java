package com.example.ordereasy.data.remote;

import android.content.Context;

import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/** Acceso a Firebase Authentication. */
public class AuthRemote {

    /** Segunda instancia de Firebase, usada solo para crear cuentas del personal. */
    private static final String APP_REGISTRO = "registroPersonal";

    private final Context context;
    private final FirebaseAuth auth;

    public AuthRemote(Context context, FirebaseAuth auth) {
        this.context = context.getApplicationContext();
        this.auth = auth;
    }

    public FirebaseUser usuarioActual() {
        return auth.getCurrentUser();
    }

    public Task<AuthResult> iniciarAnonimo() {
        return auth.signInAnonymously();
    }

    public Task<AuthResult> iniciarConCorreo(String correo, String password) {
        return auth.signInWithEmailAndPassword(correo, password);
    }

    public void cerrarSesion() {
        auth.signOut();
    }

    /**
     * Crea la cuenta de un empleado y devuelve su uid.
     * Si se creara con la instancia normal, Firebase iniciaría sesión con la cuenta nueva y el
     * admin quedaría desconectado. Por eso se crea en una instancia aparte y luego se cierra.
     */
    public Task<String> crearCuenta(String correo, String password) {
        FirebaseAuth authRegistro = FirebaseAuth.getInstance(appRegistro());
        return authRegistro.createUserWithEmailAndPassword(correo, password)
                .continueWith(tarea -> {
                    if (!tarea.isSuccessful()) {
                        throw tarea.getException();
                    }
                    String uid = tarea.getResult().getUser().getUid();
                    authRegistro.signOut();
                    return uid;
                });
    }

    private FirebaseApp appRegistro() {
        try {
            return FirebaseApp.getInstance(APP_REGISTRO);
        } catch (IllegalStateException noExiste) {
            return FirebaseApp.initializeApp(context, FirebaseApp.getInstance().getOptions(), APP_REGISTRO);
        }
    }
}
