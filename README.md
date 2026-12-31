# DOCHabits

Aplicación Android 100% local (Room + DataStore) para seguimiento de hábitos diarios y ejercicios SERMEF con gamificación 16 bits.

## Generar un artefacto o una Release desde GitHub

El repositorio incluye el flujo de GitHub Actions `.github/workflows/android-build-release.yml`.

### 1. Generar un artefacto descargable (APK / AAB)
- **Automático:** cada `push` o `pull_request` a `main`/`master` compila el APK + AAB y los sube en **Actions → Artifacts**.
- **Manual:** entra en **Actions → Android Build & Release → Run workflow**, elige `release` (APK + AAB) o `debug` (APK) y ejecuta el flujo.

### 2. Publicar una GitHub Release
Tienes dos opciones:
1. **Con etiqueta Git (recomendado):**
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```
   Esto compila `DOCHabits-v1.0.0.apk`, `DOCHabits-v1.0.0.aab` y `SHA256SUMS.txt`, y crea la Release automáticamente.
2. **Desde la interfaz web de GitHub:**
   Ve a **Actions → Android Build & Release → Run workflow**, marca **Publicar además como GitHub Release**, escribe la etiqueta (por ejemplo `v1.0.0`) y pulsa **Run workflow**.

### 3. Firma de producción (opcional)
Sin configurar nada extra, el workflow compila y firma el APK automáticamente reutilizando el certificado consistente del repositorio (`debug.keystore.base64`), por lo que puedes instalar y actualizar el APK directamente en tu móvil sin perder datos.

Si más adelante quieres firmar con tu propia clave de Google Play (con alias `upload`), añade estos 3 secretos en **Settings → Secrets and variables → Actions**:
- `KEYSTORE_BASE64`: contenido de tu archivo `.jks` codificado en Base64 (`base64 -w 0 my-upload-key.jks`)
- `STORE_PASSWORD`: contraseña del keystore
- `KEY_PASSWORD`: contraseña de la clave `upload`
