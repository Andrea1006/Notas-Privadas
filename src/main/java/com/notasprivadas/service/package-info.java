/**
 * Capa de servicios que contiene la lógica de negocio de la aplicación.
 * 
 * Los servicios implementan:
 * - Lógica de autenticación y autorización
 * - Gestión de notas con control de propiedad
 * - Protección contra ataques de fuerza bruta (lockout)
 * - Generación y validación de tokens JWT
 * - Operaciones administrativas
 * 
 * Servicios principales:
 * - LoginAttemptService: Gestión de intentos fallidos y lockout
 * - AuthService: Registro, login y gestión de sesiones/JWT
 * - NotesService: CRUD de notas con verificación de ownership
 * - AdminService: Operaciones administrativas
 * 
 * @see com.notasprivadas.service.LoginAttemptService
 */
package com.notasprivadas.service;
