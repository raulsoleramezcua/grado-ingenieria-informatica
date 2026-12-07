//
// Created by admin on 24/10/2023.
//

#include "Aerolinea.h"
#include "Ruta.h"
/**
 * @brief constructor por defecto de la clase aerolinea
 */
Aerolinea::Aerolinea():id(0),icao(""),nombre(""),pais(""),activo(false),aerorutas() {

}
/**
 * @brief constructor copia de la clase aerolinea
 * @param[in] aeroli que es el objeto a partir del cual se crea el nuevo
 */
Aerolinea::Aerolinea(const Aerolinea &aeroli):id(aeroli.id),icao(aeroli.icao),nombre(aeroli.nombre),pais(aeroli.pais),
                    activo(aeroli.activo),aerorutas()
{

}
/**
 * @brief constructor parametrizado de la clase aerolinea
 * @param[in] id
 * @param[in] icao
 * @param[in] nombre
 * @param[in] pais
 * @param[in] activo
 */
Aerolinea::Aerolinea(unsigned int id, const std::string &icao, const std::string &nombre, const std::string &pais,
                     bool activo):id(id),icao(icao),nombre(nombre),pais(pais),activo(activo),aerorutas() {

}
/**
 * @brief getId
 * @post devuelve el valor del atributo id
 * @return id
 */
unsigned int Aerolinea::getId() const {
    return id;
}
/**
 * @brief setId
 * @post asigna un valor al atributo id
 * @param[in] _id que es el valor que se va a asignar a id
 */
void Aerolinea::setId(unsigned int &_id) {
    id=_id;
}
/**
 * @brief getNombre
 * @post devuelve el valor del atributo nombre
 * @return nombre
 */
std::string Aerolinea::getNombre() const {
    return nombre;
}
/**
 * @brief setNombre
 * @post asigna un valor al atributo nombre
 * @param[in] _nombre que es el valor que se va a asignar a nombre
 */
void Aerolinea::setNombre(const std::string &_nombre) {
    nombre=_nombre;
}
/**
 * @brief getPais
 * @post devuelve el valor del atributo pais
 * @return pais
 */
std::string Aerolinea::getPais() const {
    return pais;
}
/**
 * @brief setPais
 * @post asigna un valor al atributo pais
 * @param[in] _pais que es el valor que se va a asignar a pais
 */
void Aerolinea::setPais(const std::string &_pais) {
    pais=_pais;
}
/**
 * @brief getActivo
 * @post devuelve el valor del atributo activo
 * @return activo
 */
bool Aerolinea::getActivo() const {
    return activo;
}
/**
 * @brief setActivo
 * @post asigna un valor al atributo activo
 * @param[in] _activo
 */
void Aerolinea::setActivo(const bool &_activo) {
    activo=_activo;
}
/**
 * @brief getIcao
 * @post devuelve el valor del atributo icao
 * @return icao
 */
std::string Aerolinea::getIcao() const {
    return icao;
}
/**
 * setIcao
 * @post asigna un valor al atributo activo
 * @param[in] _icao
 */
void Aerolinea::setIcao(const std::string &_icao) {
    icao=_icao;
}
/**
 * @brief operator< de la clase aerolinea
 * @post compara cual de las dos aerolineas es menor según su icao
 * @param[in] aerolinea
 * @return true si aerolinea.icao es menor que icao o false en caso contrario
 */
bool Aerolinea::operator<(const Aerolinea &aerolinea) const {
    return icao<aerolinea.icao;
}
/**
 * @brief getAeropuertosOrig
 * @post devuelve un vector de punteros a aeropuerto de todos los aeropuertos de origen que funcionan en la aerolínea
 * @return vaero,que es un vector dinámico de punteros a aeropuerto
 */
VDinamico<Aeropuerto*>Aerolinea::getAeropuertosOrig() {

    VDinamico<Aeropuerto*> vaero;
    AVL<Aeropuerto*> av;
    ListaEnlazada<Ruta*>::Iterador ite=aerorutas.iterador();
    while(!ite.fin()){
        Aeropuerto *p=ite.dato()->getOrigen();
        if(!av.buscaRecur(p)){
            vaero.inserta(p);
        }
        av.inserta(p);
        ite.siguiente();
    }
    return vaero;

}

/**
 * @brief getRutasdeAeropuerto
 * @post devuelve un vector dinámico de punteros a rutas cuyo aeropuerto de origen o destino tengan el mismo iata que el que se pasa por cabecera
 * @param[in] _iata el iata a buscar
 * @return vruta que es un vector dinámico de punteros a ruta
 */
VDinamico<Ruta *> Aerolinea::getRutasdeAeropuerto(const std::string &_iata) {
    VDinamico<Ruta *> vruta;
    ListaEnlazada<Ruta *>::Iterador ite = aerorutas.iterador();
    while (!ite.fin()) {
        if (ite.dato()->getOrigen()->getIata() == _iata || ite.dato()->getDestino()->getIata() == _iata) {
            vruta.inserta(ite.dato());
        }
        ite.siguiente();
    }
    return vruta;
}
/**
 * @brief linkAerolRuta
 * @post enlaza la aerolinea con ruta
 * @param[in] r puntero a ruta
 */
void Aerolinea::linkAerolRuta(Ruta *r) {
    aerorutas.insertaFin(r);
}
/**
 * @brief getTam
 * @post devuelve el tamaño de la estructura aerorutas
 * @return aerorutas.tam que es el tamaño de la estructura aerorutas
 */
int Aerolinea::getTam() {
    return aerorutas.tam;
}
/**
 * @brief Destructor de la clase Aerolínea
 */
Aerolinea::~Aerolinea() {}
