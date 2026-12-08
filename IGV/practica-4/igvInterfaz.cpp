#include <cstdlib>
#include <stdio.h>

#include "igvInterfaz.h"

// Aplicación del patrón de diseño Singleton
igvInterfaz *igvInterfaz::_instancia = nullptr;

// Métodos públicos ----------------------------------------

/**
 * Método para acceder al objeto único de la clase, en aplicación del patrón de
 * diseño Singleton
 * @return Una referencia al objeto único de la clase
 */
igvInterfaz &igvInterfaz::getInstancia ()
{  if ( !_instancia )
   {  _instancia = new igvInterfaz;
   }

   return *_instancia;
}

/**
 * Crea el mundo que se visualiza en la ventana
 */
void igvInterfaz::crear_mundo ()
{  // inicia la cámara
   _instancia->camara.set ( IGV_PARALELA, { 6.0, 4.0, 8 }, { 0, 0, 0 }
                            , { 0, 1.0, 0 }, -1 * 4.5, 1 * 4.5, -1 * 4.5, 1 * 4.5
                            , 1, 200 );
}

/**
 * Inicializa todos los parámetros para crear una ventana de visualización
 * @param argc Número de parámetros por línea de comandos al ejecutar la
 *             aplicación
 * @param argv Parámetros por línea de comandos al ejecutar la aplicación
 * @param _ancho_ventana Ancho inicial de la ventana de visualización
 * @param _alto_ventana Alto inicial de la ventana de visualización
 * @param _pos_X Coordenada X de la posición inicial de la ventana de
 *               visualización
 * @param _pos_Y Coordenada Y de la posición inicial de la ventana de
 *               visualización
 * @param _titulo Título de la ventana de visualización
 * @pre Se asume que todos los parámetros tienen valores válidos
 * @post Cambia el alto y ancho de ventana almacenado en el objeto
 */
void igvInterfaz::configura_entorno ( int argc, char **argv, int _ancho_ventana
                                      , int _alto_ventana, int _pos_X, int _pos_Y
                                      , std::string _titulo )
{  // inicialización de las variables de la interfaz
   ancho_ventana = _ancho_ventana;
   alto_ventana = _alto_ventana;

   // inicialización de la ventana de visualización
   glutInit ( &argc, argv );
   glutInitDisplayMode ( GLUT_RGB | GLUT_DOUBLE | GLUT_DEPTH );
   glutInitWindowSize ( _ancho_ventana, _alto_ventana );
   glutInitWindowPosition ( _pos_X, _pos_Y );
   glutCreateWindow ( _titulo.c_str () );

   glEnable ( GL_DEPTH_TEST ); // activa el ocultamiento de superficies por z-buffer
   glClearColor ( 1.0, 1.0, 1.0, 0.0 ); // establece el color de fondo de la ventana

   glEnable ( GL_LIGHTING ); // activa la iluminacion de la escena
   glEnable ( GL_NORMALIZE ); // normaliza los vectores normales para calculo iluminacion

   glEnable ( GL_TEXTURE_2D ); // activa el uso de texturas

   crear_mundo (); // crea el mundo a visualizar en la ventana
}

/**
 * Método para visualizar la escena y esperar a eventos sobre la interfaz
 */
void igvInterfaz::inicia_bucle_visualizacion ()
{  glutMainLoop (); // inicia el bucle de visualización de GLUT
}

/**
 * Método para el control de eventos de teclado producidos exclusivamente
 * por las teclas de función (F1...F12) y de dirección (flechas, insert, avanzar
 * y retroceder página, e inicio y fin)
 * @param key Código que identifica a la tecla pulsada
 * @param x Coordenada X de la posición del cursor en la ventana al pulsar la
 *        tecla
 * @param y Coordenada Y de la posición del cursor en la ventana al pulsar la
 *        tecla
 */
void igvInterfaz::specialFunc ( int key, int x, int y )
{  // TODO: Apartado E: manejo de las teclas especiales del teclado para mover la posición del foco


   glutPostRedisplay (); // renueva el contenido de la ventana de vision
}

/**
 * Método para control de eventos del teclado
 * @param key Código de la tecla pulsada
 * @param x Coordenada X de la posición del cursor del ratón en el momento del
 *          evento de teclado
 * @param y Coordenada Y de la posición del cursor del ratón en el momento del
 *          evento de teclado
 * @pre Se asume que todos los parámetros tienen valores válidos
 * @post Los atributos de la clase pueden cambiar, dependiendo de la tecla pulsada
 */
void igvInterfaz::keyboardFunc ( unsigned char key, int x, int y )
{  switch ( key )
   {  case 'd': // TODO: Apartado D: aumentar en 0.1 la componente R del coeficiente difuso del material
        _instancia->escena.aumentarRdifuso();
         break;
      case 'D': // TODO: Apartado D: disminuir en 0.1 la componente R del coeficiente difuso del material
        _instancia->escena.decrementarRdifuso();
         break;
      case 's': // TODO: Apartado D: aumentar en 0.1 la componente R del coeficiente especular del material
        _instancia->escena.aumentarRespecular();
         break;
      case 'S': // TODO: Apartado D: disminuir en 0.1 la componente R del coeficiente especular del material
        _instancia->escena.decrementarRespecular();
         break;
      case 'p': // TODO: Apartado D: aumentar en 10 el exponente de Phong del material
        _instancia->escena.aumentarPhong();
         break;
      case 'P': // TODO: Apartado D: disminuir en 10 el exponente de Phong del material
        _instancia->escena.disminuirPhong();
         break;
      case 'e': // activa/desactiva la visualización de los ejes
         _instancia->escena.set_ejes ( !_instancia->escena.get_ejes () );
         break;
       case 'x':
           _instancia->escena.disminuirxFoco();
           break;
       case 'X':
           _instancia->escena.aumentarxFoco();
           break;
       case 'y':
           _instancia->escena.disminuiryFoco();
           break;
       case 'Y':
           _instancia->escena.aumentaryFoco();
           break;
      case 27: // tecla de escape para SALIR
         exit ( 1 );
         break;
   }
   glutPostRedisplay (); // renueva el contenido de la ventana de vision
}

/**
 * Método que define la cámara de visión y el viewport. Se llama automáticamente
 * cuando se cambia el tamaño de la ventana.
 * @param w Nuevo ancho de la ventana
 * @param h Nuevo alto de la ventana
 * @pre Se asume que todos los parámetros tienen valores válidos
 */
void igvInterfaz::reshapeFunc ( int w, int h )
{  // dimensiona el viewport al nuevo ancho y alto de la ventana
   // guardamos valores nuevos de la ventana de visualización
   _instancia->set_ancho_ventana ( w );
   _instancia->set_alto_ventana ( h );

   // establece los parámetros de la cámara y de la proyección
   _instancia->camara.aplicar ();
}

/**
 * Método para visualizar la escena
 */
void igvInterfaz::displayFunc ()
{  glClear ( GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT ); // borra la ventana y el z-buffer

   // se establece el viewport
   glViewport ( 0, 0, _instancia->get_ancho_ventana (), _instancia->get_alto_ventana () );

   // establece los parámetros de la cámara y de la proyección
   _instancia->camara.aplicar ();

   //visualiza la escena
   _instancia->escena.visualizar ();

   // refresca la ventana
   glutSwapBuffers (); // se utiliza, en vez de glFlush(), para evitar el parpadeo
}

/**
 * Método para inicializar los callbacks GLUT
 */
void igvInterfaz::inicializa_callbacks ()
{  glutKeyboardFunc ( keyboardFunc );
   glutReshapeFunc ( reshapeFunc );
   glutDisplayFunc ( displayFunc );
   glutSpecialFunc ( specialFunc );
}

/**
 * Método para consultar el ancho de la ventana de visualización
 * @return El valor almacenado como ancho de la ventana de visualización
 */
int igvInterfaz::get_ancho_ventana ()
{  return ancho_ventana;
}

/**
 * Método para consultar el alto de la ventana de visualización
 * @return El valor almacenado como alto de la ventana de visualización
 */
int igvInterfaz::get_alto_ventana ()
{  return alto_ventana;
}

/**
 * Método para cambiar el ancho de la ventana de visualización
 * @param _ancho_ventana Nuevo valor para el ancho de la ventana de visualización
 * @pre Se asume que el parámetro tiene un valor válido
 * @post El ancho de ventana almacenado en la aplicación cambia al nuevo valor
 */
void igvInterfaz::set_ancho_ventana ( int _ancho_ventana )
{  ancho_ventana = _ancho_ventana;
}

/**
 * Método para cambiar el alto de la ventana de visualización
 * @param _alto_ventana Nuevo valor para el alto de la ventana de visualización
 * @pre Se asume que el parámetro tiene un valor válido
 * @post El alto de ventana almacenado en la aplicación cambia al nuevo valor
 */
void igvInterfaz::set_alto_ventana ( int _alto_ventana )
{  alto_ventana = _alto_ventana;
}
