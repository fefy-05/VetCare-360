# VetCare-360 – Módulo de usuarios y seguridad
Java 21, Maven, Spring Boot 3.3.5, MySQL. Abrir esta carpeta (pom.xml) en NetBeans.

## Instalación local
1. Ejecutar database.sql en MySQL Workbench.
2. Configurar DB_USER, DB_PASSWORD y opcionalmente DB_URL en el entorno de ejecución. Para Aiven usar la URL autorizada con SSL y credenciales nuevas; no subir secretos.
3. Para pruebas locales únicamente, configurar DEMO_ENABLED=true y DEMO_PASSWORD con una clave de al menos 12 caracteres elegida por el equipo.
4. Ejecutar `mvn spring-boot:run` o Run Project en NetBeans. Abrir http://localhost:8080.
5. Hibernate crea/actualiza las tablas existentes. No usar ddl-auto=update contra producción sin respaldo.

## Cuentas de prueba
admin@vetcare.test, recepcionista@vetcare.test, veterinario@vetcare.test, cliente@vetcare.test. Todas usan DEMO_PASSWORD al crearse; no se sobrescriben cuentas existentes. Desactivar DEMO_ENABLED después de crear cuentas. No habilitar en producción.

## Contrato para el equipo
ADMIN: usuarios, servicios, inventario, productos, proveedores; ADMIN y RECEPCIONISTA: propietarios, mascotas, citas, facturas; VETERINARIO: consultas y vacunas; ADMIN y VETERINARIO: expedientes. Todos pueden consultar catálogo, cambiar clave e idioma. CLIENTE no accede todavía a registros privados: Daniel y Stephanie deben implementar filtrado por propietario autenticado antes de habilitar rutas de cliente. Las rutas nuevas se deniegan por defecto. Agregar permisos y enlaces al integrar cada módulo. Cambios de rol requieren nuevo inicio de sesión; cerrar sesiones activas al revocar permisos antes de producción.

Internacionalización: usar `th:text="#{clave}"` y agregar claves a messages.properties, messages_es.properties y messages_en.properties. El selector ES/EN conserva idioma en sesión. Los mensajes de validación y errores de negocio existentes y vistas de otros módulos requieren traducción adicional.
## Pruebas funcionales
- Registro de cliente, login válido e inválido, cambio de clave, logout.
- Acceder con cada cuenta y verificar menú y acceso directo a rutas prohibidas (403).
- Cambiar rol desde admin y volver a iniciar sesión con la cuenta modificada.
- Cambiar ES/EN en login e inicio y comprobar persistencia al navegar.
- Verificar persistencia en MySQL después de reiniciar.


## Alcance
- HU-001 Registro de usuarios: formulario, validación de correo, duplicados y contraseña mínima.
- HU-002 Inicio de sesión: autenticación real con Spring Security y cierre de sesión.
- HU-003 Cambio de contraseña: contraseña actual, nueva, confirmación y validaciones.
- Interfaz Bootstrap 5 + Thymeleaf, persistencia MySQL/JPA y hash BCrypt.

## Requisitos
Java 21, Maven, MySQL 8+, Apache NetBeans con soporte Maven.

## Pruebas manuales
- Registro correcto y persistencia tras reinicio.
- Rechazo de correo duplicado, correo inválido y contraseña menor a 8 caracteres.
- Inicio de sesión correcto y rechazo de credenciales incorrectas.
- Acceso no autenticado a `/inicio` redirige a login.
- Cambio de contraseña correcto; rechazo de contraseña actual incorrecta o confirmación distinta.
- Cierre de sesión y comprobación de que la sesión anterior ya no permite entrar.

## Integración
Los nuevos usuarios se registran con el rol CLIENTE. La administración de usuarios permite actualizar roles y eliminar cuentas desde el perfil ADMIN. Los permisos se controlan mediante Spring Security, de acuerdo con las funciones asignadas a cada rol.
## Observaciones
Es una implementación de desarrollo, sin recuperación de contraseña por correo, verificación de email ni medidas completas de producción.
El módulo se ejecutó localmente desde NetBeans y se realizaron pruebas de autenticación, administración de usuarios, actualización de roles, eliminación de cuentas y restricciones de acceso. Las pruebas deberán repetirse después de integrar los cambios con la rama principal.