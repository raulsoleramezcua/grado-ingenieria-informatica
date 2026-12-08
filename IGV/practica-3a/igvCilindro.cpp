#include "igvCilindro.h"
#include <cmath>
/**
 * Constructor por defecto
 */
igvCilindro::igvCilindro() :igvMallaTriangulos()
{
}

/**
 * Constructor parametrizado
 * @param r Radio de la base del cilindro
 * @param a Altura del cilindro
 * @param divU Número de divisiones laterales
 * @param divV Número de divisiones en altura
 * @pre Se asume que los parámetros tienen valores válidos
 * @post Se crea una nueva malla de triángulos que representa la cara lateral de
 *       un cilindro con altura a y radio r
 */
igvCilindro::igvCilindro(float r, float a, int divU, int divV)
{	// TODO: Apartado B: Construir la malla de triángulos para representar el cilindro
 num_vertices = (divU + 1) * (divV + 1); // Número de vértices
 vertices = new float[num_vertices * 3];  // Array de vértices (x, y, z)
 num_triangulos = divU * divV * 2;       // Número de triángulos
 triangulos = new unsigned int[num_triangulos * 3]; // Array de triángulos

 int index = 0;
 for (int i = 0; i <= divV; i++) {
  float y = (i * a) / divV; // Altura actual
  for (int j = 0; j <= divU; j++) {
   float theta = (2.0f * M_PI * j) / divU; // Ángulo en radianes
   float x = r * cos(theta);               // Coordenada x
   float z = r * sin(theta);               // Coordenada z
   vertices[index++] = x;
   vertices[index++] = y;
   vertices[index++] = z;
  }
 }

 index = 0;
 for (int i = 0; i < divV; i++) {
  for (int j = 0; j < divU; j++) {
   int v1 = i * (divU + 1) + j;
   int v2 = v1 + divU + 1;
   triangulos[index++] = v1;
   triangulos[index++] = v2;
   triangulos[index++] = v1 + 1;

   triangulos[index++] = v1 + 1;
   triangulos[index++] = v2;
   triangulos[index++] = v2 + 1;
  }
 }

	// TODO: Apartado C: Añadir el vector de normales
 normales = new float[num_vertices * 3];
 for (int i = 0; i <= divV; i++) {
  for (int j = 0; j <= divU; j++) {
   float theta = (2.0f * M_PI * j) / divU;
   int index = (i * (divU + 1) + j) * 3;
   normales[index] = cos(theta);
   normales[index + 1] = 0.0f;
   normales[index + 2] = sin(theta);
  }
 }

}

/**
 * Destructor
 */
igvCilindro::~igvCilindro()
{
}
