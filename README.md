# WatonesFlyBlocker

Plugin para servidores Paper que bloquea el vuelo dentro de regiones específicas de WorldGuard, pensado para zonas PvP en Watones Network pero usable en cualquier servidor.

El foco del plugin es ser simple y ligero, evitando comprobar permisos en cada movimiento del jugador gracias a un sistema de caché.

--------------------------------------------------
Características
--------------------------------------------------

- Bloquea el vuelo (fly) en regiones configuradas de WorldGuard.
- Mensaje configurable cuando se desactiva el vuelo.
- Permiso de bypass para staff o rangos especiales.
- Uso de caché para no llamar a sistemas de permisos (LuckPerms) en cada movimiento.
- Comando para recargar la configuración sin reiniciar el servidor.

--------------------------------------------------
Requisitos
--------------------------------------------------

- Servidor: Paper 1.21.4 (compatible con forks modernos).
- Java: 21.
- Plugins necesarios:
  - WorldGuard (depend).
- Plugins recomendados:
  - LuckPerms (softdepend) u otro sistema de permisos.

--------------------------------------------------
Instalación
--------------------------------------------------

1. Compila el plugin con Maven:

   mvn clean package

   El .jar se generará en:
   target/watonesflyblocker-1.0.jar

2. Copia el .jar a la carpeta plugins/ de tu servidor Paper.
3. Reinicia el servidor.
4. Se generará el archivo config.yml dentro de la carpeta del plugin.

--------------------------------------------------
Configuración
--------------------------------------------------

Archivo config.yml de ejemplo:

prefix: "&8[&aWatones&8]"
fly-disabled-message: "&cNo puedes volar en esta zona PvP."
blocked-regions:
  - pot
  - mace
  - crystal

- prefix: prefijo que se muestra al inicio de los mensajes del plugin.
- fly-disabled-message: mensaje cuando el jugador intenta volar en una región bloqueada.
- blocked-regions: lista de IDs de regiones de WorldGuard donde el vuelo estará deshabilitado.

Los IDs deben coincidir con los nombres de las regiones creadas en WorldGuard.

--------------------------------------------------
Comandos
--------------------------------------------------

/flyblockreload
- Descripción: Recarga la configuración YAML.
- Permiso: watonesflyblocker.reload

--------------------------------------------------
Permisos
--------------------------------------------------

watonesflyblocker.bypass
- Description: Permite volar en regiones bloqueadas (bypass del bloqueo).
- Default: op

watonesflyblocker.reload
- Description: Permite recargar la configuración del plugin.
- Default: op

Recomendación: asignar watonesflyblocker.bypass a rangos que deban poder volar incluso en zonas PvP, como owners o staff.

--------------------------------------------------
Notas de rendimiento
--------------------------------------------------

- El plugin cachea el resultado del permiso watonesflyblocker.bypass por jugador.
- No se consulta al sistema de permisos en cada PlayerMoveEvent, reduciendo carga sobre LuckPerms.
- Solo se calcula WorldGuard cuando el jugador puede volar (isFlying o allowFlight), evitando trabajo innecesario.

--------------------------------------------------
Desarrollo
--------------------------------------------------

- Proyecto construido con Maven.
- API principal: io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT.
- Integración con WorldGuard y WorldEdit vía dependencias provided.

Para clonar el proyecto:

git clone https://github.com/osccarJR/watonesflyblocker.git
cd watonesflyblocker
mvn clean package

--------------------------------------------------
Licencia
--------------------------------------------------

Uso interno en Watones Network.
Si quieres usar o modificar este plugin para otros proyectos, abre un issue o contáctame.
