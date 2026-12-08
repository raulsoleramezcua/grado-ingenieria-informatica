#include <cstdlib>
#include <stdio.h>
#include <math.h>
#include "igvMallaTriangulos.h"

/**
 * Constructor parametrizado de una malla de triángulos sin normales en los
 * vértices
 * @param _num_vertices Número de vértices de la nueva malla
 * @param _vertices Dirección de memoria donde se encuentran almacenadas las
 *        coordenadas (formato X,Y,Z) de los vértices. Esta información se
 *        copia en la nueva malla
 * @param _num_triangulos Número de triángulos que forman la malla
 * @param _triangulos Índices (formato v1, v2, v3) a los vértices que forman
 *        cada triángulo. Esta información se copia en el nuevo objeto
 * @pre Se asume que todos los parámetros tienen valores válidos
 * @post La nueva malla almacenará copias de la información que se le pasa como
 *       parámetro
 */
igvMallaTriangulos::igvMallaTriangulos ( long int _num_vertices, float *_vertices
                                         , long int _num_triangulos
                                         , unsigned int *_triangulos ):
                                       num_vertices ( _num_vertices )
                                       , num_triangulos ( _num_triangulos )
{  vertices = new float[num_vertices * 3];
   for ( long int i = 0 ; i < ( num_vertices * 3 ) ; ++i )
   {  vertices[i] = _vertices[i];
   }

   triangulos = new unsigned int[num_triangulos * 3];
   for ( long int i = 0 ; i < ( num_triangulos * 3 ) ; ++i )
   {  triangulos[i] = _triangulos[i];
   }
}

/**
 * Destructor
 */
igvMallaTriangulos::~igvMallaTriangulos ()
{  if ( vertices )
   {  delete []vertices;
      vertices = nullptr;
   }

   if ( normales )
   {  delete []normales;
      normales = nullptr;
   }

   if ( triangulos )
   {  delete []triangulos;
      triangulos = nullptr;
   }
}

/**
 * Método con las llamadas OpenGL para visualizar la malla de triángulos
 */
void igvMallaTriangulos::visualizar ()
{
    glShadeModel ( GL_FLAT );
   // TODO: Apartado B
    glEnableClientState(GL_VERTEX_ARRAY);
    glVertexPointer(3, GL_FLOAT, 0, vertices);
    if(muestra_normales) {
       glEnableClientState(GL_NORMAL_ARRAY);
       glNormalPointer(GL_FLOAT, 0, normales);
    }
    if (modo_suave) {
        glShadeModel(GL_SMOOTH);
    } else {
        glShadeModel(GL_FLAT);
    }

    glDrawElements(GL_TRIANGLES, num_triangulos * 3, GL_UNSIGNED_INT, triangulos);
    if(muestra_normales)
      glDisableClientState(GL_NORMAL_ARRAY);

    glDisableClientState(GL_VERTEX_ARRAY);
}
void igvMallaTriangulos::setModoSuave(bool modo) {
   modo_suave = modo;
}
bool igvMallaTriangulos::getModoSuave() {
   return modo_suave;
}
void igvMallaTriangulos::setMuestraNormales(bool mostrar) {
   muestra_normales = mostrar;
}
bool igvMallaTriangulos::getMuestraNormales() {
   return muestra_normales;
}
void igvMallaTriangulos::crearCuadrado() {
    // Definir el número de vértices y triángulos
    num_vertices = 4;
    num_triangulos = 2;

    // Liberar datos previos si ya están inicializados
    if (vertices) delete[] vertices;
    if (triangulos) delete[] triangulos;
    if (normales) delete[] normales;

    // Crear los vértices
    vertices = new float[num_vertices * 3]{
            0.0f, 0.0f, 0.0f,  // Vértice 0
            1.0f, 0.0f, 0.0f,  // Vértice 1
            1.0f, 1.0f, 0.0f,  // Vértice 2
            0.0f, 1.0f, 0.0f   // Vértice 3
    };

    // Crear los triángulos
    triangulos = new unsigned int[num_triangulos * 3]{
            0, 1, 2,  // Primer triángulo
            0, 2, 3   // Segundo triángulo
    };

    // Crear normales por vértice
    normales = new float[num_vertices * 3]{}; // Inicializar a 0

    for (long int i = 0; i < num_triangulos; ++i) {
        unsigned int v0 = triangulos[i * 3 + 0];
        unsigned int v1 = triangulos[i * 3 + 1];
        unsigned int v2 = triangulos[i * 3 + 2];

        float* p0 = &vertices[v0 * 3];
        float* p1 = &vertices[v1 * 3];
        float* p2 = &vertices[v2 * 3];

        float u[3] = { p1[0] - p0[0], p1[1] - p0[1], p1[2] - p0[2] };
        float v[3] = { p2[0] - p0[0], p2[1] - p0[1], p2[2] - p0[2] };

        float normal[3] = {
                u[1] * v[2] - u[2] * v[1],
                u[2] * v[0] - u[0] * v[2],
                u[0] * v[1] - u[1] * v[0]
        };

        float length = sqrt(normal[0] * normal[0] + normal[1] * normal[1] + normal[2] * normal[2]);
        for (int j = 0; j < 3; ++j) normal[j] /= length;

        for (int j = 0; j < 3; ++j) {
            normales[v0 * 3 + j] += normal[j];
            normales[v1 * 3 + j] += normal[j];
            normales[v2 * 3 + j] += normal[j];
        }
    }

    for (long int i = 0; i < num_vertices; ++i) {
        float* n = &normales[i * 3];
        float length = sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
        for (int j = 0; j < 3; ++j) n[j] /= length;
    }
}



