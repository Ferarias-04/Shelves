/**
 * Funciones de extensión para validar los campos de Login y Registro.
 * Se llaman directamente sobre el texto, por ejemplo: email.esEmailValido().
 * Las usan los dos ViewModel, así ambas pantallas validan con las mismas reglas.
 */
package com.shelves.app

/** Usuario: de 3 a 20 caracteres; solo letras, números, punto o guion bajo. */
fun String.esUsuarioValido(): Boolean =
    Regex("^[A-Za-z0-9._]{3,20}$").matches(trim())

/**
 * Email con formato correcto: algo@dominio.ext (por ejemplo, algo@gmail.com).
 * - Antes de la @: letras, números y los signos . _ % + - (sin empezar ni acabar en punto
 *   y sin dos puntos seguidos).
 * - Después de la @: el dominio y una extensión de al menos 2 letras (.com, .es, .cat...).
 *
 * No se usa Patterns.EMAIL_ADDRESS de Android porque acepta cosas como "algo@gmail.c"
 * o "algo@gmail.123".
 */
fun String.esEmailValido(): Boolean =
    Regex("^[A-Za-z0-9_%+-]+(\\.[A-Za-z0-9_%+-]+)*@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")
        .matches(trim())

/** Contraseña: mínimo 8 caracteres, con al menos una letra y un número. */
fun String.esPasswordValida(): Boolean =
    length >= 8 && any { it.isLetter() } && any { it.isDigit() }

/** Nombre o apellido: letras (con tildes), espacios, apóstrofo o guion; de 2 a 40 caracteres. */
fun String.esNombreValido(): Boolean =
    Regex("^[\\p{L} '-]{2,40}$").matches(trim())