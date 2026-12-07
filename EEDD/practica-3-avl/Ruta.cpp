//
// Created by admin on 17/10/2023.
//

#include "Ruta.h"

/**
 * @brief Constructor por defecto de la clase ruta
 * @post inicializa aerolinea a "" y los punteros a nullptr
 */
Ruta::Ruta(): compania(nullptr),origen(nullptr),destino(nullptr) {

}
/**
 * @brief constructor parametrizado de la clase ruta
 * @param[in] aero
 * @param[in] ori
 * @param[in] dest
 */
Ruta::Ruta(Aerolinea *comp, Aeropuerto *ori, Aeropuerto *dest): compania(comp), origen(ori), destino(dest) {

}
/**
 * @brief constructor copia de la clase ruta
 * @param[in] obj que es el objeto desde el que se crea la nueva ruta
 */
Ruta::Ruta(const Ruta &obj): compania(obj.compania),origen(obj.origen),destino(obj.destino) {

}
/**
 * @brief getAerolinea
 * @post devuelve el valor del atributo aerolinea
 * @return aerolinea
 */
Aerolinea *Ruta::getAerolinea() const{
    return compania;
}
/**
 * @brief setAerolinea
 * @post asigna un valor al atributo aerolinea
 * @param[in] _aero
 */
void Ruta::setAerolinea(Aerolinea *comp) {
    compania=comp;
}
/**
 * @brief getOrigen
 * @post devuelve el valor de el atributo origen
 * @return origen
 */
Aeropuerto *Ruta::getOrigen() const{
    return origen;
}
/**
 * @brief setOrigen
 * @post asigna un valor al atributo origen
 * @param[in] ori
 */
void Ruta::setOrigen(Aeropuerto *ori) {
    origen=ori;
}
/**
 * @brief getDestino
 * @post devuelve el valor de el atributo destino
 * @return destino
 */
Aeropuerto *Ruta::getDestino() const {
    return destino;
}
/**
 * @brief setDestino
 * @post asigna un valor al atributo destino
 * @param[in] dest
 */
void Ruta::setDestino(Aeropuerto *dest) {
    destino=dest;
}
/**
 * @brief destructor de la clase ruta
 */
Ruta::~Ruta() {}