#include <cstdlib>
#include <stdio.h>
#include <iostream>
#include "igvEscena3D.h"

#include <igvTextura.h>

#include "igvMaterial.h"
#include "igvFuenteLuz.h"
#include <math.h>

// Métodos constructores

/**
 * Constructor por defecto
 */
igvEscena3D::igvEscena3D ():angulo_cabeza_y(0),angulo_cola_x(0),angulo_segmento_z(0)
{  // TODO: Apartado C: inicializar los atributos para el control de los grados de libertad del modelo
    inicializarPinchos();
}

/**
 * Destructor
 */
igvEscena3D::~igvEscena3D ()
{
}

/**
 * Método para pintar los ejes coordenados llamando a funciones de OpenGL
 */
void igvEscena3D::pintar_ejes()
{	GLfloat rojo[] = { 1,0,0,1.0 };
   GLfloat verde[] = { 0, 1, 0, 1.0 };
   GLfloat azul[] = { 0, 0, 1, 1.0 };

   glMaterialfv ( GL_FRONT, GL_EMISSION, rojo );
   glBegin ( GL_LINES );
   glVertex3f ( 1000, 0, 0 );
   glVertex3f ( -1000, 0, 0 );
   glEnd ();

   glMaterialfv ( GL_FRONT, GL_EMISSION, verde );
   glBegin ( GL_LINES );
   glVertex3f ( 0, 1000, 0 );
   glVertex3f ( 0, -1000, 0 );
   glEnd ();

   glMaterialfv ( GL_FRONT, GL_EMISSION, azul );
   glBegin ( GL_LINES );
   glVertex3f ( 0, 0, 1000 );
   glVertex3f ( 0, 0, -1000 );
   glEnd ();
}

// Métodos públicos

// TODO: Apartado B: Métodos para visualizar cada parte del modelo
//Métodos para dibujar e interactuar con la serpiente-----------------------------------------
void igvEscena3D::dibujarSerpiente() {
 igvMaterial material(igvColor(0.1, 0.1, 0.1),
                     igvColor(0.0, 0.5, 0.0),
                     igvColor(0.3, 0.3, 0.3),
                     100);
 material.aplicar();

 glPushMatrix();
 dibujarCabeza();
 dibujarPrimerSegmento();
 glPopMatrix();
}
void igvEscena3D::dibujarCilindroConGLU() {
 GLUquadric *quadric = gluNewQuadric();
 glPushMatrix();
 glTranslatef(0.0f, 0.0f, 0.0f);
 gluCylinder(quadric, 0.8, 0.8, 3.0f, 30, 30);
 glPopMatrix();

 gluDeleteQuadric(quadric); // Libera memoria
}
void igvEscena3D::dibujarCabeza() {
  glPushMatrix();
   glRotatef(angulo_cabeza_y, 0.0f, 1.0f, 0.0f);
   glRotatef (45.0f, 1.0f, 0.0f, 0.0f);
   glScalef(1,1.5,2.5);
   glutSolidOctahedron();
   //dibujarPrimerSegmento();
  glPopMatrix();
}
void igvEscena3D::dibujarPrimerSegmento() {
   glPushMatrix();
    glTranslatef( 0, 0, -1 );
    glutSolidSphere(1, 360.0, 180.0);
    glTranslatef( 0, 0, -3.5 );
    dibujarCilindroConGLU();
    glRotatef(-20,1,0,0);
    dibujarSegundoSegmento();
   glPopMatrix();
}
void igvEscena3D::dibujarSegundoSegmento() {
 glPushMatrix();
  glutSolidSphere(1, 360.0, 180.0);
  glTranslatef( 0, 0, -3.5 );
  dibujarCilindroConGLU();
  dibujarTercerSegmento();
 glPopMatrix();
}
void igvEscena3D::dibujarTercerSegmento() {
 glPushMatrix();
  glRotatef(angulo_segmento_z, 0.0f, 0.0f, 1.0f);
  glutSolidSphere(1, 360.0, 180.0);
  glTranslatef( 0, -2, -2 );
  glRotatef (-45.0, 1.0, 0.0, 0.0);
  dibujarCilindroConGLU();
  dibujarCuartoSegmento();
 glPopMatrix();
}
void igvEscena3D::dibujarCuartoSegmento() {
 glPushMatrix();
  glutSolidSphere(1, 360.0, 180.0);
  glTranslatef( 0, 0, -3 );
  dibujarCilindroConGLU();
  dibujarQuintoSegmento();
 glPopMatrix();
}
void igvEscena3D::dibujarQuintoSegmento() {
 glPushMatrix();
  glutSolidSphere(1, 360.0, 180.0);
  glTranslatef( 0, 2, -2 );
  glRotatef(45.0, 1.0, 0.0, 0.0);
  dibujarCilindroConGLU();
  dibujarCola();
 glPopMatrix();
}
void igvEscena3D::dibujarCola() {
 glPushMatrix();
  glRotatef(angulo_cola_x, 1.0f, 0.0f, 0.0f);
  glutSolidSphere(1, 360.0, 180.0);
  glTranslatef( 0, 0, -0.9 );
  glRotatef(180, 0.0, 1.0, 0.0);
  glutSolidCone(0.8,5,360,180.0);
 glPopMatrix();
}
// TODO: Apartado C: añadir aquí los métodos para modificar los grados de libertad del modelo
void igvEscena3D::rotarCabezaY(float angulo) {
 angulo_cabeza_y += angulo;
 if (angulo_cabeza_y > angulo_cabeza_y_max) {
  angulo_cabeza_y = angulo_cabeza_y_max;
 } else if (angulo_cabeza_y < angulo_cabeza_y_min) {
  angulo_cabeza_y = angulo_cabeza_y_min;
 }
}

void igvEscena3D::flexionarColaX(float angulo) {
 angulo_cola_x += angulo;
 if (angulo_cola_x > angulo_cola_x_max) {
  angulo_cola_x = angulo_cola_x_max;
 } else if (angulo_cola_x < angulo_cola_x_min) {
  angulo_cola_x = angulo_cola_x_min;
 }
}

void igvEscena3D::torsionarSegmentoZ(float angulo) {
 angulo_segmento_z += angulo;
 if (angulo_segmento_z > angulo_segmento_z_max) {
  angulo_segmento_z = angulo_segmento_z_max;
 } else if (angulo_segmento_z < angulo_segmento_z_min) {
  angulo_segmento_z = angulo_segmento_z_min;
 }
}

/**
 * Método con las llamadas OpenGL para visualizar la escena
 */
void igvEscena3D::visualizar ()
{  // crear luces
   GLfloat luz0[4] = { 5.0, 5.0, 5.0, 1}; // luz puntual
   glLightfv ( GL_LIGHT0, GL_POSITION, luz0 ); // la luz se coloca aquí si permanece fija y no se mueve con la escena
   glEnable ( GL_LIGHT0 );

   // crear el modelo
   glPushMatrix (); // guarda la matriz de modelado

   // se pintan los ejes
   if ( ejes )
   { pintar_ejes (); }

   //glLightfv(GL_LIGHT0,GL_POSITION,luz0); // la luz se coloca aquí si se mueve junto con la escena (también habría que desactivar la de arriba).



   // TODO: Apartado B: aquí hay que añadir la visualización del árbol del modelo utilizando la pila de matrices de OpenGL
   //       se recomienda crear una método auxiliar que encapsule el código para la visualización
   //       del modelo, dejando aquí sólo la llamada a ese método, así como distintas funciones una para cada
   //       parte del modelo.
    igvMaterial material(igvColor(0.1, 0.1, 0.1), igvColor(0.8, 0.8, 0.2),
                         igvColor(1.0, 1.0, 1.0), 100);
    material.aplicar();
    dibujarEsfera();//Se visualiza la esfera
    igvMaterial material2(igvColor(0.3, 0.3, 0.3), igvColor(0.5, 0.5, 0.5),
                         igvColor(0.2, 0.2, 0.2), 30);
    material2.aplicar();
    glTranslatef(posicionEscenario, -2, 0);//Se visualiza el escenario desplazado en funcion del parámetro
    dibujarEscenario();//Se dibuja el escenario
    glPopMatrix ();
    animarSerpiente();//Método para animar la serpiente
    glPushMatrix();
     glTranslatef(posicionEscenario, 4.0, -2.0);
     glRotatef(-90.0, 1.0, 0.0, 0.0);
     glScalef(1.0, 1.0, 0.25);
     dibujarCilindroConTextura();//Método para dibujar un cilindro con textura
    glPopMatrix();
    animarObjetoTextura();
}

/**
 * Método para consultar si hay que dibujar los ejes o no
 * @retval true Si hay que dibujar los ejes
 * @retval false Si no hay que dibujar los ejes
 */
bool igvEscena3D::get_ejes ()
{  return ejes;
}

/**
 * Método para activar o desactivar el dibujado de los _ejes
 * @param _ejes Indica si hay que dibujar los ejes (true) o no (false)
 * @post El estado del objeto cambia en lo que respecta al dibujado de ejes,
 *       de acuerdo al valor pasado como parámetro
 */
void igvEscena3D::set_ejes ( bool _ejes )
{  ejes = _ejes;
}


//Métodos del proyecto final-------------------------------------------------------------------------------------------------------------


/**
 * Método que dibuja todos los objetos que forman el escenario por ejemplo,el suelo,los pinchos,el foco,etc.
 */
void igvEscena3D::dibujarEscenario() {
 dibujarSuelo();
 glPushMatrix();
 glTranslatef(40.0,0.0,0.0);
 dibujarSuelo();
 glTranslatef(40.0,0.0,0.0);
 dibujarSuelo();
 glPopMatrix();
 dibujarPinchos();
 crearFoco(30.0,10.0,0.0);
 glPushMatrix();
 glTranslatef(15.0,1.5,0.0);
 //Tengo que cambiarle el material
 cuadrado1.crearCuadrado();
 cuadrado1.visualizar();
 glPopMatrix();
}

/**
 * Este método es llamado por idleFunc y es el responsable de actualizar la posicion del escenario,de la esfera y de comprobar las colisiones de esta con los pinchos
 * @param velocidad este parámetro es la velocidad a la que irá el juego
 */
void igvEscena3D::actualizarEscenario(float velocidad) {
 posicionEscenario-= 1.0f *velocidad;
 jugadorVelocidadY-=gravedad*velocidad;
 jugadorPosY+=jugadorVelocidadY*velocidad;
 if(jugadorPosY<0){
     jugadorPosY=0;
     jugadorVelocidadY=0;
     saltando=false;
 }
 comprobarColisiones();
}

/**
 * Método responsable de crear la esfera
 */
void igvEscena3D::dibujarEsfera() {
 glPushMatrix();
 glTranslatef(0.0,jugadorPosY,0.0);
 glutSolidSphere(0.5, 360.0, 180.0);
 glPopMatrix();
}

/**
 * Método que controla el salto de la esfera
 */
void igvEscena3D::saltar(){
    if(!saltando){
        jugadorVelocidadY=fuerzaSalto;
        saltando=true;
    }
}

/**
 * Dibuja el suelo
 */
void igvEscena3D::dibujarSuelo(){
    glPushMatrix();
    glScalef(40.0,3.0,1.0);
    glutSolidCube(1);
    glPopMatrix();
}

/**
 * Método encargado de dibujar todos los pinchos de la escena según las coordenadas especificadas en el vector de pinchos
 */
void igvEscena3D::dibujarPinchos(){
    igvMaterial material(igvColor(0.02, 0.02, 0.0), igvColor(0.1, 0.1, 0.1),
                         igvColor(0.5, 0.5, 0.5), 300);
    material.aplicar();
    for(int i=0;i<pinchos.size();i++){
        glPushMatrix();
        glTranslatef(pinchos[i].getX(),pinchos[i].getY(),0.0);
        glRotatef(-90.0,1.0,0.0,0.0);
        glutSolidCone(0.5,1.0,50,50);
        glPopMatrix();
    }
}

/**
 * Comprueba las colisiones entre la esfera y los pinchos
 */
void igvEscena3D::comprobarColisiones() {
 float espacio=anchoPincho+radioEsfera;
    for (int i = 0; i < pinchos.size(); i++) {
        float xPincho = posInicialPinchosX[i] + posicionEscenario;
        if(xPincho <= espacio && xPincho >= -espacio){
            if(jugadorPosY-alturaPincho<=-0.2)
                posicionEscenario=0.0;
        }
    }
    comprobarColisionesPinchoV2();
}

/**
 * Método encargado de iniciar el vector de pinchos y el de coordenadas iniciales x de los mismos
 */
void igvEscena3D::inicializarPinchos() {
    pinchos.clear();
    posInicialPinchosX.clear();
    pinchos.emplace_back(5.0, 1.5, 0.0);
    pinchos.emplace_back(15.5,2.5,0.0);
    pinchos.emplace_back(20.0, 1.5, 0.0);
    pinchos.emplace_back(25.0,1.5,0.0);
    pinchos.emplace_back(25.5,1.5,0.0);
    pinchos.emplace_back(32.0,1.5,0.0);
    pinchos.emplace_back(32.5,1.5,0.0);
    posInicialPinchosX.push_back(5.0);
    posInicialPinchosX.push_back(15.5);
    posInicialPinchosX.push_back(20.0);
    posInicialPinchosX.push_back(25.0);
    posInicialPinchosX.push_back(25.5);
    posInicialPinchosX.push_back(32.0);
    posInicialPinchosX.push_back(32.5);
}

/**
 * Método para crear un foco en la escena
 * @param x Coordenada x del foco
 * @param y Coordenada y del foco
 * @param z Coordenada z del foco
 */
void igvEscena3D::crearFoco(float x,float y,float z){
    igvFuenteLuz foco1(GL_LIGHT1, igvPunto3D(x, y, z), igvColor(1.0, 1.0, 1.0, 1.0),
                       igvColor(1.0, 1.0, 1.0, 1.0), igvColor(1.0, 1.0, 1.0, 1.0), 1.0, 0.0, 0.0,
                       igvPunto3D(0.0, -1.0, 0.0), 90.0, 0.0);
    foco1.aplicar();
}

/**
 * Método para animar la serpiente en todo momento
 */
void igvEscena3D::animarSerpiente() {
    if(angulo_cabeza_y>=angulo_cabeza_y_max){
        tipoRotacion=false;
    }else if(angulo_cabeza_y<=angulo_cabeza_y_min){
        tipoRotacion=true;
    }
    if(tipoRotacion)
        angulo_cabeza_y+=0.25;
    else
        angulo_cabeza_y-=0.25;
    glPushMatrix();
    glTranslatef(posicionEscenario, -2, 0);
    glTranslatef(10.0,3.0,0.0);
    dibujarSerpiente();
    glPopMatrix();
}

/**
 * Método para comprobar las colisiones de la esfera con otro tipo de pincho que no es el normal
 */
void igvEscena3D::comprobarColisionesPinchoV2(){
    float xPincho = posInicialPinchosX[1] + posicionEscenario;
    if(xPincho <= anchoPincho && xPincho >= -anchoPincho){
        if(jugadorPosY-alturaPinchoyCuadrado<=-0.5)
            posicionEscenario=0.0;
    }
}

/**
 * Método que crea un cilindro con una textura cargada,es una modificacion del método dibujarCilindroConGLU usado para dibujar la serpiente
 */
void igvEscena3D::dibujarCilindroConTextura() {
 igvMaterial material2(igvColor(0.3, 0.3, 0.3), igvColor(0.5, 0.5, 0.5),
                         igvColor(0.2, 0.2, 0.2), 30);
 material2.aplicar();
 static igvTextura *textura=nullptr;
 textura=new igvTextura("../textura.png");
 GLUquadric *quadric = gluNewQuadric();
 glEnable(GL_TEXTURE_2D);
 textura->aplicar();
 gluQuadricTexture(quadric, GLU_TRUE);
 glPushMatrix();
 glTranslatef(2.0,6.0,0.0);
    glRotatef(rotacionTextura,0.0,0.0,1.0);
 gluCylinder(quadric, 0.8, 0.8, 3.0f, 30, 30);
 glPopMatrix();
 gluDeleteQuadric(quadric); // Libera memoria
 glDisable(GL_TEXTURE_2D);
}
/*
 * Función para animar el objeto con textura aplicada
 */
void igvEscena3D::animarObjetoTextura() {
    rotacionTextura+=1.0;
}