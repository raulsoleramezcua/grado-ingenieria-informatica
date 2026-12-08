#include <cstdlib>
#include <stdio.h>

#include "igvInterfaz.h"

// Aplicación del patrón de diseño Singleton
igvInterfaz* igvInterfaz::_instancia = nullptr;

// Métodos públicos ----------------------------------------

/**
 * Método para acceder al objeto único de la clase, en aplicación del patrón de
 * diseño Singleton
 * @return Una referencia al objeto único de la clase
 */
igvInterfaz& igvInterfaz::getInstancia ()
{  if ( !_instancia )
   {  _instancia = new igvInterfaz;
   }

   return *_instancia;
}

/**
 * Crea el mundo que se visualiza en la ventana
 */
void igvInterfaz::crear_mundo ()
{  //inicia la cámara
 camara.set(IGV_PARALELA, {2, 2, 10}, {0, 2, 0}, {0, 1, 0}, -5, 5, -5, 5, 1, 1000);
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

   crear_mundo (); // crea el mundo a visualizar en la ventana
}

/**
 * Método para visualizar la escena y esperar a eventos sobre la interfaz
 */
void igvInterfaz::inicia_bucle_visualizacion ()
{  glutMainLoop (); // inicia el bucle de visualización de GLUT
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
   {

       case ' ':
        _instancia->escena.saltar();
      break;
      case 27:
         exit ( 1 );
      break;
   }
   glutPostRedisplay ();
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
   // guardamos valores nuevos de la ventana de visualizacion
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
   glViewport ( 0, 0, _instancia->get_ancho_ventana ()
                , _instancia->get_alto_ventana () );


   _instancia->camara.aplicar ();
 glPushMatrix();
 glRotatef(_instancia->angulo_rotacion, 0.0f, 1.0f, 0.0f); // Rota la escena en el eje Y

 _instancia->escena.visualizar();
 glPopMatrix();
    //Ventana esquina superior derecha,es el minimapa para el juego,se ve un poco más que en la ventana principal
    glViewport(0/4, 3*_instancia->get_alto_ventana()/4, _instancia->get_ancho_ventana() / 4, _instancia->get_alto_ventana() / 4);
    _instancia->miniVentana.set(IGV_PARALELA, {2, 2, 10}, {0, 2, 0}, {0, 1, 0}, -10, 10, -10, 10, 1, 1000);
    _instancia->miniVentana.aplicar();
    _instancia->escena.visualizar();

   // refresca la ventana
   glutSwapBuffers ();
}

/**
 * Método para animar la escena
 */
void igvInterfaz::idleFunc() {
 float velocidad = 0.1f;//determina a que velocidad se mueve el escenario(mas alto el valor más rápido)
 _instancia->escena.actualizarEscenario(velocidad);
 if(_instancia->boton_retenido) {
  _instancia->escena.saltar();
 }
 glutPostRedisplay();
}


/**
 * Método para inicializar los callbacks GLUT
 */
void igvInterfaz::inicializa_callbacks ()
{  glutKeyboardFunc ( keyboardFunc );
   glutReshapeFunc ( reshapeFunc );
   glutDisplayFunc ( displayFunc );
   glutIdleFunc ( idleFunc );
   glutMouseFunc( mouseFunc );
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
/**
 * Método para el control de los clics con el ratón
 * @param boton Identifica el botón que se ha pulsado. Puede ser
 *        GLUT_LEFT_BUTTON, GLUT_MIDDLE_BUTTON o GLUT_RIGHT_BUTTON
 * @param estado Describe si el botón se ha pulsado (GLUT_DOWN) o soltado
 *        (GLUT_UP)
 * @param x Coordenada X del píxel de la ventana donde se ha hecho clic
 * @param y Coordenada Y del píxel de la ventana donde se ha hecho clic
 * @post Se actualiza el estado de la interfaz
 */
void igvInterfaz::mouseFunc ( GLint boton, GLint estado, GLint x, GLint y ) {
 if (boton == GLUT_LEFT_BUTTON) {
  if (estado == GLUT_DOWN) {
   _instancia->boton_retenido=true;
   _instancia->escena.saltar();
   glutPostRedisplay();
  }else if(estado==GLUT_UP){
   _instancia->boton_retenido=false;
  }
 }
}
