# Política de Privacidad — AmpForge

**Fecha de Vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contacto:** `maanindersinghsidhu@gmail.com`  
**ID de Aplicación:** `com.northfield.ampforge`

---

## 1. Arquitectura de Privacidad Local-First

AmpForge está diseñado como un compañero de ingeniería eléctrica **local-first** (primero local) para cálculos de llenado de conduit y caída de tensión de alimentadores NEC 2023 y NEC 2026:

- **Cero Cuenta Obligatoria:** Todas las calculadoras principales, ajustes preestablecidos de cables personalizados, exportaciones CSV/metrados y archivos de bases de datos Room funcionan localmente en su dispositivo sin crear una cuenta.
- **Sin Anuncios Comportamentales ni Rastreadores:** AmpForge contiene cero SDKs de publicidad, cero redes de anuncios de terceros y cero rastreo entre aplicaciones.
- **Cero Permisos Confidenciales en Tiempo de Ejecución:** AmpForge no solicita ubicación, contactos, micrófono, registro de llamadas ni sensores continuos en segundo plano.

---

## 2. Funciones Opcionales y Procesamiento de Datos

### A. Sincronización Opcional en la Nube para Equipos (Google Sign-In y Cloud Firestore)
Si decide iniciar sesión a través de **Configuración y Sincronización en la Nube**:
- La autenticación utiliza **Google Credential Manager** y **Firebase Authentication** (espacio de trabajo de Identity Platform aislado por inquilino `ampforge-xeet9`).
- Sus trabajos de conduit, trayectos de alimentadores y ajustes preestablecidos explícitamente sincronizados se almacenan en su ruta de usuario privada dentro de Cloud Firestore (base de datos `ampforge`).
- **Eliminación en la Aplicación:** Puede eliminar permanentemente tanto sus documentos en la nube sincronizados como su cuenta de Firebase Auth en cualquier momento usando **Eliminar Cuenta en la Nube y Datos Sincronizados** dentro de Configuración. Los archivos locales de la base de datos Room en este dispositivo se conservan a menos que desinstale la aplicación o borre el almacenamiento de la aplicación.

### B. Extractor Opcional de Tableros y Especificaciones por IA (Firebase AI Logic)
Cuando toca **Extraer y Auditar NEC 2026**:
- Solo el texto del horario del tablero y la imagen opcional de la hoja de estimador que adjunte explícitamente se transmiten a **Firebase AI Logic** (`gemini-2.5-flash`) para analizar calibres de cables, tamaños de canalizaciones y notas de desclasificación NEC.
- Si está sin conexión o sin configurar, AmpForge recurre inmediatamente a un analizador determinista local en el dispositivo sin llamadas de red.

### C. Facturación de Google Play
Las suscripciones dentro de la aplicación (`ampforge_pro_monthly`, `ampforge_pro_yearly`) y los desbloqueos de por vida (`ampforge_pro_lifetime`) son procesados exclusivamente por **Google Play**. Northfield Software LTD nunca recibe ni almacena los detalles de su tarjeta de pago o cuenta bancaria.

---

## 3. Retención de Datos y Contacto

Los registros de obras locales permanecen en su dispositivo bajo su control. Los registros de sincronización en la nube permanecen hasta que los elimine en Configuración o se ponga en contacto con `maanindersinghsidhu@gmail.com` para obtener asistencia.