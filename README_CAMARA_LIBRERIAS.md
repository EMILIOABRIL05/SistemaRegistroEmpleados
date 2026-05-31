# Camara, OpenCV y librerias

Este proyecto incluye reconocimiento facial como funcionalidad adicional. Sirve para identificar al empleado con una camara y cargar automaticamente su cedula en el modulo de asistencia.

## Camara integrada o externa

OpenCV abre las camaras por indice:

```java
new VideoCapture(0)
```

Valores comunes:

```text
0 = webcam integrada
1 = primera camara externa o virtual
2 = segunda camara externa o virtual
```

En esta maquina, la camara externa del celular funciono con indice `2`.

## Donde cambiar el indice de camara

Buscar `new VideoCapture(0)` en estos archivos:

```text
src/sistema/view/FrmRegistroRostro.java
src/sistema/view/FrmRegistroAsistencia.java
```

Para probar una camara externa, cambiar temporalmente:

```java
new VideoCapture(0)
```

por:

```java
new VideoCapture(1)
```

o:

```java
new VideoCapture(2)
```

## Archivos necesarios

Clasificador facial:

```text
recursos/clasificadores/haarcascade_frontalface_default.xml
```

Librerias en `lib/`:

```text
mysql-connector-j-8.0.33.jar
jasperreports-6.0.0.jar
commons-beanutils-1.9.4.jar
commons-collections-3.2.1.jar
commons-digester-2.1.jar
commons-logging-1.2.jar
groovy-2.4.5.jar
itextpdf-5.5.4.jar
itext-pdfa-5.5.4.jar
jcommon-1.0.23.jar
jfreechart-1.0.19.jar
opencv-4110.jar
opencv.jar
opencv-windows-x86_64.jar
javacpp.jar
javacpp-windows-x86_64.jar
openblas.jar
openblas-windows-x86_64.jar
```

## Nota sobre LBPH

El import `org.opencv.face.LBPHFaceRecognizer` puede compilar con algunas librerias, pero en esta configuracion fallo al ejecutar por dependencias nativas. Por eso el proyecto usa la version funcional de JavaCV:

```java
org.bytedeco.opencv.opencv_face.LBPHFaceRecognizer
```

## Archivos que no se suben

No se suben:

```text
recursos/rostros/*
recursos/modelos/*
recursos/usuarios/*
```

Esos archivos se generan localmente cuando cada integrante registra su rostro.
