package com.aibnb.backend.presentation.form;

/** datos del formulario de registro de arrendador (la contrasena nunca se devuelve a la vista). */
public record RegistroForm(
        String nombres,
        String apellidos,
        String correo,
        Long tipoDocumentoId,
        String numeroDocumento,
        String telefono,
        String contrasena,
        String confirmarContrasena,
        Boolean aceptaTerminos) {

    public static RegistroForm vacio() {
        return new RegistroForm(null, null, null, null, null, null, null, null, false);
    }
}
