#ifndef __IGVESCENA3D
#define __IGVESCENA3D

#if defined(__APPLE__) && defined(__MACH__)
#include <GLUT/glut.h>
#include <OpenGL/gl.h>
#include <OpenGL/glu.h>
#else

#include <GL/glut.h>

#endif // defined(__APPLE__) && defined(__MACH__)


/**
 * Los objetos de esta clase representan escenas 3D para su visualización
 */
class igvEscena3D
{  private:
      // Atributos
      float rDifuso=0.5;
      float rEspecular=0.5;
      int phong=120;
      bool ejes = true;   ///< Indica si hay que dibujar los ejes coordenados o no
      float xFoco=3.0;
      float yFoco=1.0;
   public:

      // Constructores por defecto y destructor
      igvEscena3D () = default;
      ~igvEscena3D () = default;

      // Métodos
      // método con las llamadas OpenGL para visualizar la escena
      void visualizar ();

      bool get_ejes ();

      void set_ejes ( bool _ejes );

      void aumentarRdifuso(){
          rDifuso+=0.1;
      }
      void decrementarRdifuso(){
          rDifuso-=0.1;
      }
      void aumentarRespecular(){
          rEspecular+=0.1;
      }
      void decrementarRespecular(){
          rEspecular-=0.1;
      }
      void aumentarPhong(){
          phong+=10;
      }
      void disminuirPhong(){
          phong-=10;
      }
      void aumentarxFoco(){
          xFoco+=0.2;
      }
      void disminuirxFoco(){
          xFoco-=0.2;
      }
      void aumentaryFoco(){
          yFoco+=0.2;
      }
      void disminuiryFoco(){
          yFoco-=0.2;
      }
   private:
      void pintar_ejes ();
      void pintar_quad (float div_x,float div_z);
};

#endif   // __IGVESCENA3D
