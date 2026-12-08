#include <cstdlib>
#include <stdio.h>
#include <GL/gl.h>
#include <GL/glu.h>
#include <GL/glut.h>

#include "igvEscena3D.h"
#include "igvFuenteLuz.h"
#include "igvMaterial.h"
#include "igvTextura.h"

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

/**
 * Método para pintar un cuadrilátero en la escena
 */
void igvEscena3D::pintar_quad (float div_x,float div_z)
{  float ini_x = 0.0;
    float ini_z = 0.0;
    float tam_x = 5.0;
    float tam_z = 5.0;

    float longX= tam_x / div_x;
    float longZ= tam_z / div_z;

    glNormal3f(0, 1, 0);
    for (int i = 0; i < div_x; i++) {
        for (int j = 0; j < div_z; j++) {
            glBegin(GL_QUADS);
            glTexCoord2f((ini_x + i * longX) / tam_x, (ini_z + j * longZ) / tam_z);
            glVertex3f(ini_x + i * longX, 0.0f, ini_z + j * longZ);

            glTexCoord2f((ini_x + i * longX) / tam_x, (ini_z + (j + 1) * longZ) / tam_z);
            glVertex3f(ini_x + i * longX, 0.0f, ini_z + (j + 1) * longZ);

            glTexCoord2f((ini_x + (i + 1) * longX) / tam_x, (ini_z + (j + 1) * longZ) / tam_z);
            glVertex3f(ini_x + (i + 1) * longX, 0.0f, ini_z + (j + 1) * longZ);

            glTexCoord2f((ini_x + (i + 1) * longX) / tam_x, (ini_z + j * longZ) / tam_z);
            glVertex3f(ini_x + (i + 1) * longX, 0.0f, ini_z + j * longZ);
            glEnd();
        }
    }
}
// Métodos públicos

/**
 * Método con las llamadas OpenGL para visualizar la escena
 */
void igvEscena3D::visualizar ()
{  // crear el modelo
   glPushMatrix (); // guarda la matriz de modelado

   if ( ejes )
   {  pintar_ejes (); // se pintan los ejes
   }

   // luces se aplican antes de las transformaciones a la escena para que permanezcan fijas

   // TODO: APARTADO A: Define y aplica la luz puntual especificada en el guión de prácticas
    igvFuenteLuz luzPuntual(GL_LIGHT0, igvPunto3D(1.0, 1.0, 1.0), igvColor(0.0, 0.0, 0.0, 1.0), igvColor(1.0, 1.0, 1.0, 1.0),
                     igvColor(1.0, 1.0, 1.0, 1.0), 1.0, 0.0, 0.0);
    luzPuntual.aplicar();

   // TODO: APARTADO E: Define y aplica la luz tipo foco especificada en el guión de prácticas
    igvFuenteLuz luzFocal(GL_LIGHT1, igvPunto3D(xFoco, yFoco, 1.0), igvColor(1.0, 1.0, 1.0, 1.0),
                      igvColor(0.5, 1.0, 0.0, 1.0), igvColor(1.0, 0.0, 1.0, 1.0), 1.0, 0.0, 0.0,
                      igvPunto3D(0.0, -1.0, 0.0), 40.0, 0.0);
    luzFocal.aplicar();

   /* TODO: Apartado B: definir y aplicar las propiedades de material indicadas en el guión de prácticas */
   /*
    igvMaterial material(igvColor(0.15, 0.0, 0.0), igvColor(0.5, 0.0, 0.0),
                         igvColor(0.5, 0.0, 0.0), 120);
    material.aplicar();
    */
   /* TODO: Apartado D: sustituir los valores correspondientes a la componente R del coeficiende difuso,
                  la componente R del coeficiente especular y el exponente de Phong, por el valor
                         del atributo correspondiente de la clase igvEscena */
    igvMaterial material(igvColor(0.15, 0.0, 0.0), igvColor(rDifuso, 0.0, 0.0),
                         igvColor(rEspecular, 0.0, 0.0), phong);
    material.aplicar();

   /* TODO: Apartado F: Añade aquí la creación del objeto textura y su aplicación */
    char fichero[] = "../map.png";
    igvTextura textura(fichero);

    textura.aplicar();
   pintar_quad (50,50);

   glPopMatrix (); // restaura la matriz de modelado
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
