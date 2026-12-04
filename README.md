# GPS 360 – Versión 2.0

## 1. Nombre de la aplicación

**GPS 360 – Aplicación móvil para el registro y seguimiento de trayectos**

## 2. Descripción del proyecto

GPS 360 es una aplicación móvil desarrollada para dispositivos Android, cuyo objetivo principal es permitir al usuario registrar, visualizar y consultar los trayectos que realiza mediante el uso del GPS del dispositivo.

En esta versión 2.0 se realizaron diferentes mejoras en el diseño visual, la organización de las pantallas y el funcionamiento de la aplicación. También se trabajó en el almacenamiento de la información de los recorridos mediante una conexión con una base de datos MySQL, utilizando servicios desarrollados en PHP y consumidos desde Android mediante Retrofit.

La finalidad de esta actualización fue mejorar la experiencia del usuario, facilitar el registro de recorridos y permitir que la información de cada trayecto se conserve para futuras consultas.

## 3. Integrantes del equipo y distribución del trabajo

El desarrollo de GPS 360 versión 2.0 se realizó de manera colaborativa, distribuyendo las actividades entre los integrantes del equipo de la siguiente manera:

### José Eduardo
**Módulo de diseño e interfaz de usuario**

- Apoyo en la organización y mejora visual de las pantallas.
- Ajustes en los elementos gráficos de la aplicación.
- Revisión de la presentación de los menús y opciones.
- Apoyo en la integración de los cambios visuales.

### Ángel Daniel
**Módulo de GPS y registro de trayectos**

- Trabajo en las funciones relacionadas con la captura de trayectos.
- Apoyo en la visualización del mapa y los recorridos.
- Revisión del funcionamiento de la ubicación mediante GPS.
- Apoyo en las funciones de inicio, pausa y reanudación de los trayectos.

### Zuriel Hernández
**Módulo de integración, almacenamiento y consulta de información**

- Modificación y revisión de la actividad de captura de trayectos.
- Integración de los servicios de conexión con el servidor mediante Retrofit.
- Trabajo con los servicios PHP y la base de datos MySQL.
- Implementación del guardado de la distancia recorrida y duración de cada trayecto.
- Revisión de la información mostrada en el historial de trayectos.
- Pruebas de funcionamiento y corrección de errores.

## 4. Mejoras implementadas en la versión 2.0

En comparación con la versión anterior, se realizaron las siguientes mejoras:

### 4.1. Mejoras en el diseño visual

- Se actualizaron diferentes elementos de la interfaz para conseguir una apariencia más organizada y agradable.
- Se mejoró la presentación de las opciones del menú principal.
- Se ajustaron los elementos que se mostraban transparentes para mejorar su visibilidad.
- Se trabajó en la organización de las pantallas y sus componentes.
- Se buscó mantener una navegación más sencilla para el usuario.

### 4.2. Mejoras en el inicio de sesión

- Se realizaron ajustes visuales en la pantalla de inicio de sesión.
- Se mejoró la presentación de los campos y opciones disponibles.
- Se conservaron las funciones que ya estaban implementadas para el acceso a la aplicación.

### 4.3. Mejoras en el registro de trayectos

- Se trabajó en el funcionamiento de la captura de recorridos mediante GPS.
- Se mantuvo la visualización del mapa durante el registro.
- Se conservó el cronómetro para medir el tiempo del recorrido.
- Se mantuvieron las opciones para pausar y reanudar un trayecto.
- Se mejoró el proceso para finalizar y guardar un recorrido.

### 4.4. Almacenamiento de información

- Se integró el guardado de información del trayecto en el servidor.
- Se conectó la aplicación con los servicios PHP mediante Retrofit.
- Se trabajó con la base de datos MySQL para almacenar los datos de los recorridos.
- Se agregó el almacenamiento de la distancia recorrida en kilómetros.
- Se agregó el almacenamiento de la duración total del trayecto.
- Se mejoró el proceso de actualización de los datos al finalizar un recorrido.

### 4.5. Mejoras en el historial de trayectos

- Se trabajó en la consulta de los trayectos registrados.
- Se mejoró la obtención de información desde el servidor.
- Se incorporaron los datos de distancia y duración para complementar la información de cada recorrido.
- Se buscó que el usuario pudiera consultar los recorridos que ha realizado.

### 4.6. Organización y trabajo colaborativo

- Se utilizó Git y GitHub para compartir el proyecto entre los integrantes.
- Se organizaron los cambios para facilitar el trabajo en equipo.
- Se realizaron pruebas para verificar que las modificaciones no afectaran las funciones existentes.
- Se revisó la integración de los módulos para mantener el funcionamiento general de la aplicación.

## 5. Tecnologías utilizadas

| Tecnología | Uso dentro del proyecto |
|---|---|
| Android Studio | Desarrollo de la aplicación móvil. |
| Java | Lenguaje de programación principal. |
| XML | Diseño de las interfaces. |
| PHP | Desarrollo de servicios para la comunicación con el servidor. |
| MySQL | Almacenamiento de la información de los trayectos. |
| Retrofit | Comunicación entre Android y los servicios PHP. |
| OSMDroid | Visualización de mapas y recorridos. |
| GPS | Obtención de la ubicación del dispositivo. |
| Git y GitHub | Control de versiones y trabajo colaborativo. |

## 6. Capturas de pantalla de la aplicación

En esta sección se muestran algunas imágenes de las pantallas principales y de las mejoras realizadas en GPS 360 versión 2.0.

### 6.1. Pantalla de inicio de sesión

<img width="702" height="1600" alt="image" src="https://github.com/user-attachments/assets/1c4b6f53-33d6-403c-bf2b-b584a9181860" />


### 6.2. Menú principal

<img width="702" height="1600" alt="image" src="https://github.com/user-attachments/assets/7d710ab4-c43d-4b03-9a0f-61e2a03d0b7d" />


### 6.3. Pantalla de captura de trayectos
<img width="702" height="1600" alt="image" src="https://github.com/user-attachments/assets/37c10bb1-a837-48c4-aa74-e1b075356474" />


### 6.4. Registro de trayecto en funcionamiento

<img width="702" height="1600" alt="image" src="https://github.com/user-attachments/assets/d77037aa-ce94-47c4-9fd3-c3bba0232be7" />

### 6.5. Historial de trayectos

<img width="702" height="1600" alt="image" src="https://github.com/user-attachments/assets/21c27feb-3c25-47ed-ada2-019df26faac9" />

### 6.6. Pantalla de mapa y recorrido
<img width="702" height="1600" alt="image" src="https://github.com/user-attachments/assets/8b94ccba-b504-4818-8e9d-2ee98c9deb3c" />


## 7. Resultados obtenidos

Con el desarrollo de la versión 2.0 se logró mejorar la presentación de la aplicación y reforzar algunas de sus funciones principales.

Uno de los avances más importantes fue conseguir que los trayectos registrados conservaran información como la distancia recorrida y la duración total. Estos datos se envían al servidor y se almacenan en la base de datos, permitiendo su consulta posteriormente.

También se mejoró la interfaz de diferentes pantallas y se trabajó en la integración de los módulos para conseguir una aplicación más organizada y funcional.

## 8. Conclusión

El desarrollo de GPS 360 versión 2.0 permitió fortalecer los conocimientos del equipo en programación Android, conexión con bases de datos, desarrollo de servicios web y trabajo colaborativo mediante Git y GitHub.

Durante esta actualización se realizaron mejoras visuales y funcionales que permiten ofrecer una mejor experiencia al usuario al registrar y consultar sus trayectos.

El trabajo en equipo fue importante para integrar los diferentes módulos, solucionar errores y conseguir que las nuevas funciones trabajaran junto con las que ya existían en la versión anterior.

**GPS 360 versión 2.0 representa una mejora en el desarrollo del proyecto, con nuevas funcionalidades y una mejor organización de la aplicación.**
