//
// Created by Raúl on 28/09/2023.
//

#include "UTM.h"
/**
 * @brief constructor por defecto
 * @post crea un objeto incializando lat y longi a 0
 */
UTM::UTM():
    lat(0.0),longi(0.0)
{
}
/**
 * @brief constructor copia
 * @param[in] objorig
 * @post crea un objeto a parti de otro ya existente
 */
UTM::UTM(const UTM &objorig) {
    lat=objorig.lat;
    longi=objorig.longi;
}
/**
 * @brief constructor parametrizado
 * @post crea un objeto a partir de los parámetros dados
 * @param[in] la
 * @param[in] lo
 */
UTM::UTM(const float &la, const float &lo):
    lat(la),longi(lo)
{
}
/**
 * @brief getLat
 * @post devuelve el valor de lat
 * @return lat
 */
float UTM::getLat() const {
    return lat;
}
/**
 * @brief getLongi
 * @post devuelve el valor de longi
 * @return longi
 */
float UTM::getLongi() const {
    return longi;
}
/**
 * @brief setLat
 * @post asigna un valor a lat
 * @param[in] la
 */
UTM& UTM::setLat(float la) {
    lat=la;
}
/**
 * @brief setLongi
 * @post asigna un valor a longi
 * @param[in] lo
 */
UTM& UTM::setLongi(float lo) {
    longi=lo;
}