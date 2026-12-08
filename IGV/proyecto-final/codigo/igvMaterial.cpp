#include "igvMaterial.h"
#include <GL/gl.h>
#include <GL/glu.h>
// Métodos constructores

/**
 * Constructor de copia
 * @param p Material del que se copian las propiedades
 */
igvMaterial::igvMaterial ( const igvMaterial &p ): Ka ( p.Ka ), Kd ( p.Kd )
                                                   , Ks ( p.Ks ), Ns ( p.Ns )
{}

/**
 * Constructor parametrizado
 * @param _Ka Valor para el coeficiente de reflexión ambiental
 * @param _Kd Valor para el coeficiente de reflexión difusa
 * @param _Ks Valor para el coeficiente de reflexión especular
 * @param _Ns Valor para el exponente de Phong
 */
igvMaterial::igvMaterial ( igvColor _Ka, igvColor _Kd, igvColor _Ks, double _Ns ):
                         Ka ( _Ka ), Kd ( _Kd ), Ks ( _Ks ), Ns ( _Ns )
{}

// Métodos públicos

/**
 * Método para aplicar las propiedades del material llamando a las funciones
 * de OpenGL
 */
void igvMaterial::aplicar ()
{

// TODO: APARTADO B
// Aplicar los valores de los atributos del objeto igvMaterial:
// - coeficiente de reflexión de la luz ambiental
    glMaterialfv(GL_FRONT, GL_AMBIENT, Ka.cloneToFloatArray());
// - coeficiente de reflexión difuso
    glMaterialfv(GL_FRONT, GL_DIFFUSE, Kd.cloneToFloatArray());
// - coeficiente de reflexión especular
    glMaterialfv(GL_FRONT, GL_SPECULAR, Ks.cloneToFloatArray());
// - exponente de Phong
    GLfloat phong = Ns;
    glMaterialfv(GL_FRONT, GL_SHININESS, &phong);
// establecer como color de emisión (0.0, 0.0, 0.0) (el objeto no es una fuente de luz)
    GLfloat color[3] = { 0.0, 0.0, 0.0 };
    glMaterialfv(GL_FRONT, GL_EMISSION, color);


}

/**
 * Cambia las propiedades del material
 * @param _Ka Valor para el coeficiente de reflexión ambiental
 * @param _Kd Valor para el coeficiente de reflexión difusa
 * @param _Ks Valor para el coeficiente de reflexión especular
 * @param _Ns Valor para el exponente de Phong
 * @pre Se asume que los parámetros tienen valores válidos
 * @post Las propiedades del material cambian
 */
void igvMaterial::set ( igvColor _Ka, igvColor _Kd, igvColor _Ks, double _Ns )
{  Ka = _Ka;
   Kd = _Kd;
   Ks = _Ks;
   Ns = _Ns;
}



