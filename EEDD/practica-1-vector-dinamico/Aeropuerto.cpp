//
// Created by Raúl on 28/09/2023.
//
#include <iostream>
#include "Aeropuerto.h"
/**
 * @brief constructor por defecto
 * @post inicializa todos los string a "",en el caso de posicion llama al constructor por defecto de UTM
 */
Aeropuerto::Aeropuerto():
    id(""),ident(""),tipo(""),nombre(""), posicion(UTM()),continente(""),iso_pais("")
{

}
/**
 * @brief constructor copia
 * @post crea un nuevo objeto a partir de otro ya existente
 * @param[in]objorig
 */
Aeropuerto::Aeropuerto(const Aeropuerto &objorig): id(objorig.id), ident(objorig.ident), tipo(objorig.tipo), nombre(objorig.nombre), posicion(objorig.posicion), continente(objorig.continente), iso_pais(objorig.iso_pais){
}
/**
 * @brief constructor parametrizado
 * @post crea un objeto a partir de los parámetros dados
 * @param i
 * @param ide
 * @param ti
 * @param nom
 * @param lat
 * @param longi
 * @param cont
 * @param ipais
 */
Aeropuerto::Aeropuerto(const std::string &i, const std::string &ide, const std::string &ti, const std::string &nom,
                       const float &lat,const float &longi, const std::string &cont, const std::string &ipais):
                       id(i),ident(ide),tipo(ti),nombre(nom),posicion(lat,longi),continente(cont),iso_pais(ipais)
                       {
}
/**
 * @brief getId
 * @post devuelve el valor de id
 * @return id
 */
std::string Aeropuerto::getId() const {
    return id;
}
/**
 * @brief getIdent
 * @post devuelve el valor de ident
 * @return ident
 */
std::string Aeropuerto::getIdent() const {
    return ident;
}
/**
 * @brief getTipo
 * @post devuelve el valor de tipo
 * @return tipo
 */
std::string Aeropuerto::getTipo() const {
    return tipo;
}
/**
 * @brief getNombre
 * @post devuelve el valor de nombre
 * @return nombre
 */
std::string Aeropuerto::getNombre() const {
    return nombre;
}
/**
 * @brief getPosicion
 * @post devuelve el valor de posicion
 * @return posicion
 */
UTM Aeropuerto::getPosicion() const {
    return posicion;
}
/**
 * @brief getContinente
 * @post devuelve el valor de continente
 * @return continente
 */
std::string Aeropuerto::getContinente() const {
    return continente;
}
/**
 * @brief getIsopais
 * post devuelve el valor de iso_pais
 * @return iso_pais
 */
std::string Aeropuerto::getIsopais() const {
    return iso_pais;
}
/**
 * @brief setId
 * @param[in]_id
 * @post le asigna un valor a id
 * @return id
 */
Aeropuerto& Aeropuerto::setId(std::string _id) {
    id=_id;
    return *this;
}
/**
 * @brief operator<
 * @post compara si la id es menor
 * @param[in] a
 * @return true si la id es menor,false si no es menor
 */
bool Aeropuerto::operator<(const Aeropuerto &a) const {
    return stoi(id)<stoi(a.id);
}
/**
 * @brief operator==
 * @post compara si las id son iguales
 * @param[in] a
 * @return true si las id son iguales,false si no son iguales
 */
bool Aeropuerto::operator==(const Aeropuerto &a) const {
    return this->id==a.id;
}