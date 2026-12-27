# AmpForge (`com.northfield.ampforge`)

**AmpForge** es un compañero de comercio eléctrico profesional fuera de línea diseñado específicamente para electricistas comerciales, estimadores e inspectores. Construido estrictamente según los estándares del **Código Eléctrico Nacional (NEC 2023 y 2026)**, AmpForge elimina las engorrosas tablas de búsqueda y el desorden del teclado con una interfaz de plano industrial de alto contraste y un lienzo interactivo de empaque de conduit de sección transversal.

---

## 🌟 Características Principales

1. **Motor Determinista NEC Capítulo 9**: Cálculo exacto de los porcentajes de relleno de sección transversal de conductores mixtos (40% para 3+ cables, 31% para 2 cables, 53% para 1 cable) haciendo referencia a la Tabla 1, Tabla 4, Tabla 5, Tabla 8 y el Anexo C.
2. **Alerta de Peligro de Relación de Atascamiento en Vivo**: Detección inmediata y marcado de relaciones de atascamiento en canalizaciones ($D/d$ entre 2.8 y 3.2).
3. **Desclasificación Ambiental y de Agrupamiento**: Calculadora de factores de corrección por temperatura y agrupamiento según la Tabla 310.15 del NEC.
4. **Calculadora de Caída de Tensión de Alimentadores de Precisión**: Cálculo de caída de tensión CA/CD monofásica y trifásica utilizando parámetros de impedancia exactos de la Tabla 9 del Capítulo 9 ($R\cos\theta + X\sin\theta$) para conductores de Cobre y Aluminio en canalizaciones de PVC, EMT y acero rígido.
5. **Lienzo Interactivo de Empaque de Conduit (`Canvas`)**: Representación escalada de secciones transversales de círculos de conductores THHN/XHHW dentro de las paredes de la canalización.
6. **Superpoderes Nativos de Android**: Mosaico de Configuración Rápida para verificaciones de llenado de conduit con un toque y Widget de Pantalla de Inicio Glance que muestra el estado de la canalización anclada.
7. **Monetización de Dos Niveles y Privacidad**:
   - **Nivel Gratuito**: 100% capaz de funcionar sin conexión, sin muros de inicio de sesión, sin anuncios, calculadoras completas de llenado de conduit y caída de tensión.
   - **Nivel Pro**: Extracción de horarios de paneles con Firebase AI Logic, presentaciones PDF para clientes/inspectores y sincronización segura en la nube Cloud Firestore multi-dispositivo.

---

## 📋 Resumen de Cobertura NEC

| Sección / Tabla NEC | Alcance y Norma de Ingeniería |
|--------------------|--------------------------------|
| **Capítulo 9 Tabla 1** | Porcentaje máximo de sección transversal de conduit y tubería para llenado con conductores (1 cable 53%, 2 cables 31%, 3+ cables 40%). |
| **Capítulo 9 Tabla 4** | Dimensiones y porcentaje de llenado para canalizaciones EMT, IMC, RMC y PVC. |
| **Capítulo 9 Tabla 5** | Dimensiones de conductores aislados y cables de artefactos (THHN, THWN-2, XHHW-2). |
| **Capítulo 9 Tabla 8** | Propiedades de los conductores (resistencia CC a 75°C para cobre y aluminio desnudo y revestido). |
| **Capítulo 9 Tabla 9** | Resistencia de CA y reactancia para cables de 600V en canalizaciones. |
| **Tabla 310.15(C)(1)** | Factores de ajuste para más de tres conductores portadores de corriente en una canalización o cable. |

---

## 🛠️ Comandos de Compilación yContribución

AmpForge está construido con **Kotlin, Jetpack Compose, Material 3 y Room**, apuntando a `compileSdk 35` y `minSdk 26`.

- **Ejecutar Pruebas Unitarias JVM y Robolectric**:
  ```bash
  ./gradlew testDebugUnitTest
  ```
- **Ensamblar APK de Depuración FOSS**:
  ```bash
  ./gradlew assembleFossDebug
  ```
- **Ensamblar AAB de Versión Google Play**:
  ```bash
  ./gradlew bundlePlayRelease
  ```

---

## 🔒 Garantía de Privacidad

AmpForge requiere **cero permisos confidenciales de tiempo de ejecución**. Todos los cálculos de conduit locales y las hojas de trabajo de la base de datos Room permanecen estrictamente en el dispositivo. La copia de seguridad en la nube y las funciones de IA de Firebase son estrictamente opcionales en Configuración.

---

## 📄 Licencia

Licenciado bajo la **Licencia Apache 2.0**. Copyright © 2026 Northfield Software LTD. Consulte [LICENSE](file:///D:/App_Factory/apps/ampforge/LICENSE) para obtener más detalles.