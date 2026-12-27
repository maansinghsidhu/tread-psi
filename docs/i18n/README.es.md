# TreadPsi — Presión de neumáticos, desarrollo y registro de cera

**TreadPsi** (`com.northfield.treadpsi`) es un instrumento de telemetría ciclista de precisión desarrollado en Kotlin nativo, Jetpack Compose y Material 3. Diseñado para ciclistas de carretera, gravel, MTB y urbanos que buscan física exacta de presión de neumáticos, tablas de desarrollo y control de cera fundida sin cuentas obligatorias ni anuncios.

## Características principales

### Versión Gratuita (100% Sin Conexión, Sin Anuncios, Sin Registro Obligatorio)
- **Banco de presión de neumáticos**: Modela el reparto de pesos, expansión de la carcasa, geometría de huella de rueda (`700c`, `650b`, `29"`, `27.5"`, `26"`, `20"`), rigidez y límite de seguridad hookless ETRTO (`72,5 PSI / 5,0 Bar`).
- **Matriz de desarrollo y velocidad**: Tablas interactivas de platos y cassettes `1x` y `2x` con ratio, desarrollo en pulgadas, ganancia de Sheldon Brown y velocidad por cadencia.
- **Odómetro de cera para cadena**: Registro de kilometraje con multiplicadores de desgaste ambiental (`Seco`, `Polvo`, `Mojado`, `Barro`) y exportación CSV.
- **Widget de pantalla de inicio y acceso directo**: Presión activa y cuenta atrás de cera siempre a mano.

### TreadPsi Pro (Google Play Billing v8)
- **Lector IA de flanco y cassette** (`Gemini 2.5 Flash`): Importa una foto mediante el selector sin permisos de Android para autocompletar anchos ETRTO y dientes.
- **Garaje multi-bici ilimitado y rotación de doble cadena** (`Cadena A` ↔ `Cadena B`).
- **Chuleta PDF para el tubo superior**: Exporta pegatinas con presiones y desarrollos.
- **Sincronización opcional en la nube**: Inicio de sesión con Google y copia en Cloud Firestore.

## Privacidad y arquitectura
- **Cero permisos sensibles**: Usa el selector de fotos sin permisos de Android.
- **Almacenamiento local offline**: Room SQLite + Jetpack DataStore.
- **13 idiomas soportados**: Español, inglés, portugués de Brasil, francés, alemán, italiano, japonés, coreano, chino simplificado, hindi, indonesio, turco y árabe (RTL).

## Licencia y desarrollador
Licenciado bajo Apache-2.0 — **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).
Consulta [PRIVACY_POLICY.es.md](PRIVACY_POLICY.es.md) para más detalles.