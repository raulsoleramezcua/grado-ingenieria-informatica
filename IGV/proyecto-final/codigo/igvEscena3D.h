#ifndef __IGVESCENA3D
#define __IGVESCENA3D

#if defined(__APPLE__) && defined(__MACH__)
#include <GLUT/glut.h>
#include <OpenGL/gl.h>
#include <OpenGL/glu.h>
#else

#include <GL/glut.h>
#include <vector>
#include "Pincho.h"
#include "igvFuenteLuz.h"
#include "igvMallaTriangulos.h"

#endif // defined(__APPLE__) && defined(__MACH__)

/**
 * Partes del modelo
 */
enum parte
{	basex   ///< Identifica la base del modelo
   , cuerpoinferior   ///< Identifica el cuerpo inferior del modelo
   , cuerposuperior   ///< Identifica el cuerpo superior del modelo
   , brazo   ///< Identifica el brazo del modelo
};

/**
 * Los objetos de esta clase representan escenas 3D para su visualización
 */
class igvEscena3D
{  private:
      // Atributos
	   // TODO: Apartado C: añadir quí los atributos para el control de los grados de libertad del modelo
         float angulo_cabeza_y=0.0;   // Rotación de la cabeza en Y
         float angulo_cola_x;     // Flexión de la cola en X
         float angulo_segmento_z; // Rotación del segmento intermedio en Z
         bool tipoRotacion=false; //Controla la direccion de la animación de la serpiente
         //Grados de libertad serpiente
         const float angulo_cabeza_y_max = 20.0f;
         const float angulo_cabeza_y_min = -20.0f;
         const float angulo_cola_x_max = 45.0f;
         const float angulo_cola_x_min = -20.0f;
         const float angulo_segmento_z_max = 20.0f;
         const float angulo_segmento_z_min = -20.0f;
         //Atributos del proyecto
         float jugadorVelocidadY=0.0;//Velocidad con la que avanza hacia arriba
         bool saltando=false;//Con este atributo se controla si la esfera está saltando o no
         float fuerzaSalto=3.7f;//Fuerza de salto,cuando la esfera salta,esta será la velocidad inicial que tendrá en Y para ascender
         float jugadorPosY=0.0;//Posicion de la esfera en la coordenada Y
         const float gravedad=2.8f;
         std::vector<Pincho> pinchos; //Vector para dibujar los pinchos en la escena
         float alturaPincho=1.5;//Altura de los pinchos
         float anchoPincho=0.5;//Ancho de los pinchos
         std::vector<float> posInicialPinchosX;//Vector de posiciones x iniciales de los pinchos,utilizado para controlar las posiciones de estos con la esfera
         igvMallaTriangulos cuadrado1;//Malla de triangulos de la escena
         float alturaPinchoyCuadrado=2.2;//Altura de la otra versión de pinchos,ajustada para que el jugador pueda saltarlo(aunque no sea real visualmente)
         float radioEsfera=0.05;//Controlar la hitbox de la esfera(no es el valor real,está ajustado para que no sea muy complicado)
         float rotacionTextura=0.0;//Parámetro para animar el objeto con textura
	   // Otros atributos
      bool ejes = false;   ///< Indica si hay que dibujar los ejes coordenados o no
      bool animacionActiva=false;
        float posicionEscenario=0.0;

   public:
      // Constructores por defecto y destructor
      igvEscena3D();
      ~igvEscena3D();

      // método con las llamadas OpenGL para visualizar la escena
      void visualizar();

      // TODO: Apartado B: Métodos para visualizar cada parte del modelo
    void dibujarSerpiente();
    void dibujarCilindroConGLU();
    void dibujarCabeza();
    void dibujarPrimerSegmento();
    void dibujarSegundoSegmento();
    void dibujarTercerSegmento();
    void dibujarCuartoSegmento();
    void dibujarQuintoSegmento();
    void dibujarCola();
    void dibujarOctaedro();

      // TODO: Apartado C: añadir aquí los métodos para modificar los grados de libertad del modelo
    void rotarCabezaY(float angulo);
    void flexionarColaX(float angulo);
    void torsionarSegmentoZ(float angulo);


      bool get_ejes ();
      void set_ejes ( bool _ejes );
      bool getAnimacionActiva (){return animacionActiva;}
      void setAnimacionActiva ( bool _animacionActiva ){animacionActiva=_animacionActiva;}
      float getanguloCabezaY(){return angulo_cabeza_y;}
      float getanguloColaX(){return angulo_cola_x;}
      float getanguloSegmentoZ(){return angulo_segmento_z;}
      float getanguloCabezaY_max(){return angulo_cabeza_y_max;}
      float getanguloCabezaY_min(){return angulo_cabeza_y_min;}
      float getanguloCola_x_max(){return angulo_cola_x_max;}
      float getanguloCola_x_min(){return angulo_cola_x_min;}
      float getanguloSegmentoZ_max(){return angulo_segmento_z_max;}
      float getanguloSegmentoZ_min(){return angulo_segmento_z_min;}
      void dibujarEscenario();
      void actualizarEscenario(float velocidad);
      void dibujarEsfera();
      void saltar();
      void dibujarSuelo();
      void dibujarPincho();
      void dibujarPinchos();
      void comprobarColisiones();
      void inicializarPinchos();
      void crearFoco(float x,float y,float z);
      void comprobarColisionesPinchoV2();
      void animarSerpiente();
      void dibujarCilindroConTextura();
      void animarObjetoTextura();
   private:
      void pintar_ejes ();

};

#endif   // __IGVESCENA3D
