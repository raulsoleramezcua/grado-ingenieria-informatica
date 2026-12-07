//
// Created by Raúl on 11/11/2023.
//

#include "Vuelo.h"
#include "Aerolinea.h"
/**
 * @brief constructor por defecto de la clase Vuelo
 */
Vuelo::Vuelo() {

}
/**
 * @brief constructor copia de la clase Vuelo
 * @param[in] orig
 */
Vuelo::Vuelo(const Vuelo &orig):NumVuelo(orig.NumVuelo),Avion(orig.Avion),datoMeteo(orig.datoMeteo),fecha(orig.fecha),airpOrigen(orig.airpOrigen),airpDestino(orig.airpDestino),linkAeroli(orig.linkAeroli) {

}
/**
 * @brief constructor parametrizado de la clase Vuelo
 * @param[in] _numVuelo
 * @param[in] _avion
 * @param[in] _datoMeteo
 * @param[in] _fecha
 * @param[in] _airpOrigen
 * @param[in] _airpDestino
 * @param[in] _linkAeroli
 */
Vuelo::Vuelo(const std::string &_numVuelo, const std::string &_avion, const std::string &_datoMeteo,
             const Fecha &_fecha, Aeropuerto *_airpOrigen, Aeropuerto *_airpDestino, Aerolinea *_linkAeroli):NumVuelo(_numVuelo),Avion(_avion),datoMeteo(_datoMeteo),
                                                                                                            fecha(_fecha),airpOrigen(_airpOrigen),airpDestino(_airpDestino),
                                                                                                            linkAeroli(_linkAeroli)
             {

}
/**
 * @brief getAerolinea
 * @post devuelve la aerolinea asociada a ese vuelo
 * @return linkAeroli,que es el atributo que asocia la aerolínea con el vuelo
 */
Aerolinea *Vuelo::getAerolinea() const{
    return linkAeroli;
}
/**
 * @brief getAeropuertoOrig
 * @return airpOrigen,el aeropuerto de origen del vuelo
 */
Aeropuerto *Vuelo::getAeropuertoOrig() const{
    return airpOrigen;
}
/**
 * @brief getAeropuertoDest
 * @return airpDestino,el aeropuerto de destino del vuelo
 */
Aeropuerto *Vuelo::getAeropuertoDest() const {
    return airpDestino;
}
/**
 * @brief getNumVuelo
 * @return NumVuelo,que es el numero de vuelo
 */
std::string Vuelo::getNumVuelo() const {
    return NumVuelo;
}
/**
 * @brief getAvion
 * @return Avion
 */
std::string Vuelo::getAvion() const {
    return Avion;
}
/**
 * @brief getdatoMeteo
 * @return datoMeteo,que es la meteorologia que hizo ese dia en el momento del vuelo
 */
std::string Vuelo::getdatoMeteo() const {
    return datoMeteo;
}
/**
 * @brief getFecha
 * @return fecha,el dia del vuelo
 */
Fecha Vuelo::getFecha() const {
    return fecha;
}