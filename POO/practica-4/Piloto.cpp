/**
 * @file Piloto.cpp
 * @author Yoyapro Gramo
 *
 * @date Fecha estelar 20160309
 */

#include <stdexcept>
#include <sstream>

#include "Piloto.h"

using std::string;

int Piloto::_numPilotos = 0;

Piloto::Piloto ( ): Piloto ( "" )
{ }

Piloto::Piloto ( string nombre ): _nombre (nombre)
{
    _numPilotos++;
    _idP = _numPilotos;
}

Piloto::Piloto ( const Piloto& orig ): _nombre(orig._nombre),
                                       _nacionalidad(orig._nacionalidad),
                                       _numMisiones(orig._numMisiones),
                                       _fechaUltimaMision(orig._fechaUltimaMision),
                                       _incidenciasUltimaMision(orig._incidenciasUltimaMision),
                                       nave(orig.nave),
                                       ayudado_por(orig.ayudado_por)
{
    _numPilotos++;
    _idP = _numPilotos;
}

Piloto::~Piloto ( )
{ }

/**
 * @todo Aquí hay que añadir la comprobación del parámetro y lanzar la excepción
 *       correspondiente. El número de misiones no puede ser <= 0
 */
Piloto &Piloto::setNumMisiones ( int numMisiones )
{
    this->_numMisiones = numMisiones;
    return *this;
}

int Piloto::getNumMisiones ( ) const
{
    return _numMisiones;
}

Piloto &Piloto::setNacionalidad ( string nacionalidad )
{
    this->_nacionalidad = nacionalidad;
    return *this;
}

string Piloto::getNacionalidad ( ) const
{
    return _nacionalidad;
}

Piloto &Piloto::setNombre ( string nombre )
{
    this->_nombre = nombre;
    return *this;
}

string Piloto::getNombre ( ) const
{
    return _nombre;
}

int Piloto::getIdP ( ) const
{
    return _idP;
}

/**
 * @todo Si el número de misiones del piloto es 0, no puede tener incidencias;
 *       haz esta comprobación y lanza la excepción correspondiente
 */
Piloto &Piloto::setIncidenciasUltimaMision ( string incidenciasUltimaMision )
{
    this->_incidenciasUltimaMision = incidenciasUltimaMision;
    return *this;
}

string Piloto::getIncidenciasUltimaMision ( ) const
{
    return _incidenciasUltimaMision;
}

/**
 * @todo Si el número de misiones del piloto es 0, no puede tener fecha de
 *       última misión; haz esta comprobación y lanza la excepción
 *       correspondiente
 */
Piloto &Piloto::setFechaUltimaMision ( long fechaUltimaMision )
{
    this->_fechaUltimaMision = fechaUltimaMision;
    return *this;
}

/**
 * @todo Si el número de misiones del piloto es 0, no puede tener fecha de
 *       última misión; haz esta comprobación y lanza la excepción
 *       correspondiente
 */
long Piloto::getFechaUltimaMision ( ) const
{
    return _fechaUltimaMision;
}

string Piloto::toCSV () const
{
    std::stringstream aux;

    aux << _nombre << " ; "
        << _nacionalidad << " ; "
        << _numMisiones << " ; "
        << _fechaUltimaMision << " ; "
        << _incidenciasUltimaMision;

    return ( aux.str () );
}

Piloto& Piloto::operator = ( const Piloto& otro )
{
    if ( this != &otro )
    {
        _nombre = otro._nombre;
        _nacionalidad = otro._nacionalidad;
        _numMisiones = otro._numMisiones;
        _fechaUltimaMision = otro._fechaUltimaMision;
        _incidenciasUltimaMision = otro._incidenciasUltimaMision;
    }

    return ( *this );
}
Piloto &Piloto::setNave(StarFighter *nave) {
    this->nave=nave;
    return *this;
}
StarFighter *Piloto::getNave() const {
    return nave;
}
Piloto &Piloto::setDroide(Droide *ayudado_por) {
    if(ayudado_por->getAveriado()==false) {
        this->ayudado_por = ayudado_por;
        return *this;
    }
    else{
        throw std::invalid_argument("[Piloto::setDroide]: el "
                                    "droide esta averiado");
    }
}
Droide *Piloto::getDroide() const {
    return ayudado_por;
}
Informe Piloto::generaInforme(){
    Informe info;
    info.setFechaEstelar(_fechaUltimaMision);
    info.setIdPiloto(_idP);
    std::stringstream aux;
    aux << "Datos Piloto: " << toCSV();
    if (nave)
        aux << " IdNave: "<< nave->getIdSF();
    if (ayudado_por)
        aux <<" IdDroide: "<<ayudado_por->getIdD();
    aux << " Incidencias: " << _incidenciasUltimaMision;
    info.setDatosInforme(aux.str());
    return info;
}
