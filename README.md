"""ServerGuard"""

Proyecto EVA2 - Aplicaciones Móviles para IoT.

Estudiante: Arturo Gutiérrez  
Carrera: Ingeniería en Ciberseguridad  


Descripción del proyecto

- ServerGuard es un sistema IoT que permite monitorear la temperatura y humedad de una sala de servidores mediante un ESP32 y una aplicación móvil Android.


Tecnologías utilizadas

- Android Studio.
- Kotlin.
- Arduino IDE.
- ESP32.
- Sensor DHT11.
- Firebase Authentication.
- Firebase Realtime Database.
- Comunicación WiFi.


Funcionalidades

- Inicio y cierre de sesión.
- Monitoreo de temperatura y humedad en tiempo real.
- Alerta automática cuando la temperatura alcanza los 30 °C o la humedad alcanza el 70 %.
- Encendido remoto del LED.
- Retorno al modo automático.
- Sincronización entre dispositivos Android.


Seguridad

- Se implementó autenticación mediante correo y contraseña, reglas de acceso a Firebase y validación de los tipos de datos.

- Las medidas implementadas consideran recomendaciones de la norma ISO 27400.

- Como mejora futura, se contempla implementar la validación del certificado TLS en el ESP32 y mejorar el almacenamiento de credenciales.

- Por motivos de seguridad, las credenciales personales fueron retiradas del código publicado.


Pruebas de funcionamiento

- El proyecto fue probado utilizando un circuito físico con ESP32, un emulador Android y un teléfono Samsung Galaxy A56, comprobando el funcionamiento del monitoreo y del control remoto.
