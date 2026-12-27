# Política de privacidad — TreadPsi

**Fecha de entrada en vigor:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Dirección registrada:** 89 Queens Head Road, Birmingham, Reino Unido  
**Correo de contacto:** maanindersinghsidhu@gmail.com  
**ID del paquete:** `com.northfield.treadpsi`

## 1. Compromiso de privacidad sin conexión
TreadPsi está diseñado para funcionar 100% sin conexión en su calculadora de presión, matriz de desarrollos y odómetro de cera.
- **Cero anuncios y SDKs de análisis:** TreadPsi no incluye SDKs publicitarios ni rastreadores de comportamiento.
- **Cero permisos de ejecución sensibles:** TreadPsi no solicita ubicación, contactos, micrófono, cámara ni almacenamiento amplio. Al importar una foto para el escáner IA opcional, usa el selector de fotos sin permisos de Android para acceder exclusivamente a la imagen elegida.

## 2. Datos almacenados localmente en tu dispositivo
Tus perfiles de bicicleta, pesos, geometría de llantas, dientes de transmisión, registros de cera y preferencias se guardan localmente en una base de datos Room SQLite y Jetpack DataStore. Puedes exportar tus datos en CSV o JSON o eliminar bicicletas y registros en cualquier momento.

## 3. Servicios opcionales Pro
Si decides utilizar las funciones opcionales de TreadPsi Pro:
- **Google Play Billing:** Las suscripciones se procesan directamente a través de Google Play. TreadPsi nunca ve ni almacena números de tarjetas de pago.
- **Lector IA de flanco y transmisión (Pro):** Las fotos seleccionadas se envían directamente a Firebase AI Logic (`gemini-2.5-flash`) únicamente para extraer las especificaciones de la bicicleta activa.
- **Sincronización en la nube opcional (Pro):** Si inicias sesión voluntariamente con Google en Ajustes, tus perfiles se cifran y almacenan en una base de datos Cloud Firestore aislada (`fleet-03-maani` / `tread-psi`) asociada exclusivamente a tu ID de usuario (`/users/{uid}/...`). Puedes cerrar sesión o detener la sincronización cuando desees.

## 4. Eliminación de datos y soporte
Para solicitar la eliminación de registros en la nube o realizar cualquier consulta de privacidad, contacta a **maanindersinghsidhu@gmail.com** o escribe a Northfield Software LTD, 89 Queens Head Road, Birmingham, Reino Unido.