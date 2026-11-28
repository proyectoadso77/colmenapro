/*
 * Validación en vivo del formulario de registro (/registro).
 * Usa las mismas reglas que RegistroForm en el servidor, que sigue validando
 * todo al enviar. Sin JavaScript el formulario funciona igual que antes.
 *
 * - Cada campo se valida con "input" (mientras escribe) y "blur" (al salir),
 *   pero solo muestra mensajes después de que la persona empieza a escribir en él.
 * - El usuario se consulta en /registro/disponible 500 ms después de dejar de escribir.
 * - El botón de enviar queda deshabilitado hasta que todo esté bien.
 */
(function () {
    'use strict';

    var form = document.getElementById('form-registro');
    if (!form) { return; }

    var boton = document.getElementById('btn-registro');
    var urlDisponible = form.getAttribute('data-disponible');

    var SOLO_LETRAS = /^[\p{L} ]+$/u;
    var USUARIO_CARACTERES = /^[a-z0-9._]+$/;
    var USUARIO = /^(?=.*[a-z])(?=.*\d)[a-z][a-z0-9._]{3,19}$/;   // la misma de RegistroForm
    var LETRA = /\p{L}/u;
    var NUMERO = /\d/;

    var campos = {
        nombre: document.getElementById('nombre'),
        username: document.getElementById('username'),
        clave: document.getElementById('clave'),
        confirmarClave: document.getElementById('confirmarClave')
    };

    // Campos en los que la persona ya empezó a escribir (solo ahí se muestran mensajes)
    var tocado = {};
    // Estado de la consulta de disponibilidad del usuario
    var disponible = { valor: '', estado: 'nada' };   // nada | revisando | libre | ocupado | sin-respuesta
    var espera = null;
    var consulta = 0;

    /* ---------- Reglas (devuelven el mensaje de error, o null si está bien) ---------- */

    function errorNombre(v) {
        if (v.trim() === '') { return 'Escribe tu nombre'; }
        if (v.length < 3 || v.length > 80) { return 'El nombre debe tener entre 3 y 80 caracteres'; }
        if (!SOLO_LETRAS.test(v)) { return 'El nombre solo puede tener letras y espacios'; }
        return null;
    }

    function errorUsuarioFormato(v) {
        if (v.trim() === '') { return 'Escribe un nombre de usuario'; }
        // Un mensaje según lo que falte, en este orden
        if (!USUARIO_CARACTERES.test(v)) { return 'Usa solo minúsculas, números, punto o guion bajo'; }
        if (!/^[a-z]/.test(v)) { return 'Debe empezar con una letra'; }
        if (v.length < 4 || v.length > 20) { return 'El usuario debe tener entre 4 y 20 caracteres'; }
        if (!/\d/.test(v)) { return 'Agrega al menos un número'; }
        if (!USUARIO.test(v)) { return 'Empieza con una letra e incluye letras y números'; }
        return null;
    }

    function reglasClave(v) {
        return { largo: v.length >= 8 && v.length <= 72, letra: LETRA.test(v), numero: NUMERO.test(v) };
    }

    function errorClave(v) {
        if (v === '') { return 'Escribe una contraseña'; }
        var r = reglasClave(v);
        if (!r.largo) { return v.length > 72 ? 'La contraseña puede tener hasta 72 caracteres' : 'La contraseña debe tener al menos 8 caracteres'; }
        if (!r.letra || !r.numero) { return 'La contraseña debe tener al menos una letra y un número'; }
        return null;
    }

    function errorConfirmar(v) {
        if (v === '') { return 'Confirma tu contraseña'; }
        if (v !== campos.clave.value) { return 'Las contraseñas no coinciden'; }
        return null;
    }

    /* ---------- Mostrar el resultado en la pantalla ---------- */

    // Muestra el mensaje debajo del campo: rojo con error, verde si está bien.
    function pintar(nombre, error, textoBien) {
        var input = campos[nombre];
        var msg = document.getElementById(nombre + '-vivo');
        var errorServidor = document.getElementById(nombre + '-error');
        if (errorServidor) { errorServidor.hidden = true; }   // el error del último envío ya no aplica
        input.classList.remove('con-error', 'con-ok');
        msg.classList.remove('mal', 'bien');
        if (error) {
            input.classList.add('con-error');
            input.setAttribute('aria-invalid', 'true');
            msg.classList.add('mal');
            msg.textContent = error;
        } else if (textoBien) {
            input.classList.add('con-ok');
            input.setAttribute('aria-invalid', 'false');
            msg.classList.add('bien');
            msg.textContent = textoBien;
        } else {
            // Sin veredicto todavía (por ejemplo, revisando la disponibilidad)
            input.removeAttribute('aria-invalid');
            msg.textContent = '';
        }
    }

    function pintarReglas(v) {
        var r = reglasClave(v);
        ['largo', 'letra', 'numero'].forEach(function (clave) {
            var li = document.querySelector('#clave-ayuda [data-regla="' + clave + '"]');
            var cumple = clave === 'largo' ? v.length >= 8 : r[clave];
            li.classList.toggle('cumple', cumple);
            li.querySelector('.marca').textContent = cumple ? '✓' : '○';
            li.querySelector('.sr-only').textContent = cumple ? ' (cumplido)' : ' (pendiente)';
        });
    }

    /* ---------- Validación de cada campo ---------- */

    function validarNombre() {
        if (tocado.nombre) { pintar('nombre', errorNombre(campos.nombre.value), 'Nombre válido'); }
    }

    function validarUsuario(conRetraso) {
        var v = campos.username.value;
        var error = errorUsuarioFormato(v);
        if (error) {
            clearTimeout(espera);
            disponible = { valor: v, estado: 'nada' };
            if (tocado.username) { pintar('username', error); }
            return;
        }
        if (disponible.valor === v && disponible.estado !== 'nada') {
            mostrarDisponibilidad();
            return;
        }
        disponible = { valor: v, estado: 'revisando' };
        if (tocado.username) { pintar('username', null, null); }
        clearTimeout(espera);
        espera = setTimeout(function () { revisarDisponible(v); }, conRetraso ? 500 : 0);
    }

    function revisarDisponible(v) {
        var mia = ++consulta;
        if (tocado.username) {
            var msg = document.getElementById('username-vivo');
            msg.classList.remove('mal', 'bien');
            msg.textContent = 'Revisando disponibilidad…';
        }
        fetch(urlDisponible + '?usuario=' + encodeURIComponent(v), { headers: { 'Accept': 'application/json' } })
            .then(function (r) { if (!r.ok) { throw new Error(r.status); } return r.json(); })
            .then(function (libre) { terminar(mia, v, libre === true ? 'libre' : 'ocupado'); })
            .catch(function () { terminar(mia, v, 'sin-respuesta'); });
    }

    function terminar(mia, v, estado) {
        // Si siguió escribiendo, esta respuesta ya es vieja
        if (mia !== consulta || campos.username.value !== v) { return; }
        disponible = { valor: v, estado: estado };
        mostrarDisponibilidad();
        actualizarBoton();
    }

    function mostrarDisponibilidad() {
        if (!tocado.username) { return; }
        if (disponible.estado === 'libre') {
            pintar('username', null, 'Usuario disponible');
        } else if (disponible.estado === 'ocupado') {
            pintar('username', 'Este usuario ya existe');
        } else if (disponible.estado === 'sin-respuesta') {
            pintar('username', null, 'No se pudo revisar si está disponible; se revisará al enviar');
        }
    }

    function validarClave() {
        pintarReglas(campos.clave.value);
        if (tocado.clave) { pintar('clave', errorClave(campos.clave.value), 'La contraseña cumple los requisitos'); }
        validarConfirmar();   // si cambia la contraseña, la confirmación se vuelve a revisar
    }

    function validarConfirmar() {
        if (tocado.confirmarClave) {
            pintar('confirmarClave', errorConfirmar(campos.confirmarClave.value), 'Las contraseñas coinciden');
        }
    }

    /* ---------- Botón de enviar ---------- */

    function todoBien() {
        var usuarioOk = !errorUsuarioFormato(campos.username.value)
            && disponible.valor === campos.username.value
            && (disponible.estado === 'libre' || disponible.estado === 'sin-respuesta');
        return !errorNombre(campos.nombre.value) && usuarioOk
            && !errorClave(campos.clave.value) && !errorConfirmar(campos.confirmarClave.value);
    }

    function actualizarBoton() {
        boton.disabled = !todoBien();
    }

    /* ---------- Eventos ---------- */

    var validadores = {
        nombre: validarNombre,
        username: function () { validarUsuario(true); },
        clave: validarClave,
        confirmarClave: validarConfirmar
    };

    Object.keys(campos).forEach(function (nombre) {
        var input = campos[nombre];
        input.addEventListener('input', function () {
            tocado[nombre] = true;
            validadores[nombre]();
            actualizarBoton();
        });
        input.addEventListener('blur', function () {
            if (nombre === 'username') { validarUsuario(false); } else { validadores[nombre](); }
            actualizarBoton();
        });
    });

    form.addEventListener('submit', function (e) {
        if (!todoBien()) { e.preventDefault(); }
    });

    // Al cargar (por ejemplo, de vuelta con errores del servidor) no se muestran mensajes
    // nuevos: solo se revisa en silencio el usuario ya escrito y se deshabilita el botón.
    pintarReglas(campos.clave.value);
    if (!errorUsuarioFormato(campos.username.value)) { validarUsuario(false); }
    actualizarBoton();
})();
