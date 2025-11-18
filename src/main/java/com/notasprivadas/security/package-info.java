/**
 * Paquete de componentes de seguridad para autenticación y autorización.
 * 
 * <p>Contiene:</p>
 * <ul>
 *   <li>JwtTokenProvider: Generación y validación de tokens JWT</li>
 *   <li>Filtros de seguridad: JwtAuthenticationFilter, SecurityHeadersFilter (a implementar)</li>
 *   <li>Configuraciones de seguridad personalizadas</li>
 * </ul>
 * 
 * <p>Este paquete implementa las medidas de seguridad del sistema incluyendo:</p>
 * <ul>
 *   <li>Autenticación stateless con JWT</li>
 *   <li>Validación de tokens y extracción de claims</li>
 *   <li>Cabeceras de seguridad HTTP (CSP, HSTS, etc.)</li>
 * </ul>
 */
package com.notasprivadas.security;
